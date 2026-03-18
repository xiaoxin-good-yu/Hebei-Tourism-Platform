package com.content.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ApiConstants;
import com.common.constants.ErrorInfo;
import com.common.constants.RedisConstants;
import com.common.domain.dto.PageDTO;
import com.common.enums.ViewDistanceTypeEnum;
import com.common.enums.ViewSortTypeEnum;
import com.common.enums.ViewThemeWithTypeEnum;
import com.common.exceptions.BadRequestException;
import com.common.exceptions.CommonException;
import com.common.utils.*;
import com.content.client.PointClient;
import com.content.domain.dto.ViewCollectDTO;
import com.content.domain.dto.ViewLikeDTO;
import com.content.domain.po.CityCode;
import com.content.domain.po.View;
import com.content.domain.vo.ViewDetailVO;
import com.content.domain.vo.ViewHotVO;
import com.content.domain.vo.ViewListVO;
import com.content.domain.vo.poi.DriveRouteResponse;
import com.content.domain.vo.poi.WeatherResponse;
import com.content.mapper.ViewMapper;
import com.content.service.CityCodeService;
import com.content.service.ViewService;
import com.esotericsoftware.minlog.Log;
import lombok.RequiredArgsConstructor;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ViewServiceImpl extends ServiceImpl<ViewMapper, View> implements ViewService {

    private static final DefaultRedisScript<Long> TOGGLE_INTERACTION_SCRIPT;

    static {
        TOGGLE_INTERACTION_SCRIPT = new DefaultRedisScript<>();
        TOGGLE_INTERACTION_SCRIPT.setLocation(new ClassPathResource("scripts/toggle_interaction.lua"));
        TOGGLE_INTERACTION_SCRIPT.setResultType(Long.class);
    }

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final CityCodeService cityCodeService;

    private final StringRedisTemplate redisTemplate;

    private final PointClient pointClient;

    @Override
    public PageDTO<ViewListVO> viewListQuery(String name, Integer pageNum, String currentLocation, Integer type, Integer distanceType, Integer sortType) {

        LambdaQueryWrapper<View> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            queryWrapper
                    .like(View::getName, name)
                    .or()
                    .like(View::getCityName, name)
                    .or()
                    .like(View::getAdName, name);
        }

        if (type != null) {
            ViewThemeWithTypeEnum viewThemeWithTypeEnum = ViewThemeWithTypeEnum.of(type);
            String desc = viewThemeWithTypeEnum.getDesc();
            List<String> typeCodeList = Arrays.stream(desc.split(",")).toList();
            if (CollectionUtil.isNotEmpty(typeCodeList)) {
                queryWrapper.and(wrapper -> {
                    for (String typeCode : typeCodeList) {
                        wrapper.or().like(View::getTypeCode, typeCode);
                    }
                });
            }
        }

        if (sortType != null && sortType.equals(ViewSortTypeEnum.HIGHEST_RATING.getValue())) {
            queryWrapper.orderByDesc(View::getRating);
        } else if (sortType != null && sortType.equals(ViewSortTypeEnum.LOWEST_PRICE.getValue())) {
            queryWrapper.orderByAsc(View::getCost);
        }

        // 1. 如果需要按距离排序或筛选，或者需要全量计算距离，目前只能内存处理
        // 但如果只是按评分或价格排序，且没有距离筛选，可以使用数据库分页优化
        boolean needDistanceFilter = distanceType != null && !distanceType.equals(ViewDistanceTypeEnum.RADIUS_UNLIMITED.getValue());
        boolean needDistanceSort = sortType != null && sortType.equals(ViewSortTypeEnum.NEAREST_DISTANCE.getValue());

        if (!needDistanceFilter && !needDistanceSort) {
            // 优化：数据库分页查询
            Page<View> page = new Page<>(pageNum, 9);
            this.page(page, queryWrapper);
            
            List<ViewListVO> viewListVOList = page.getRecords().stream().map(view -> {
                Long distance = DistanceUtils.getDistance(currentLocation, view.getLocation());
                if (distance == null) distance = -1L;
                return ViewListVO.builder()
                        .id(view.getViewId())
                        .name(view.getName())
                        .location(view.getLocation())
                        .cityName(view.getCityName())
                        .adName(view.getAdName())
                        .openTimeToday(view.getOpenTimeToday())
                        .openTimeWeek(view.getOpenTimeWeek())
                        .rating(view.getRating())
                        .cost(view.getCost() != null ? String.valueOf(view.getCost()) : null)
                        .distance(distance)
                        .url(view.getImageUrl() != null ? Arrays.stream(view.getImageUrl().split( ",")).toList().get(0) :  null)
                        .build();
            }).collect(Collectors.toList());
            
            return PageDTO.of(page, viewListVOList);
        }

        // 2. 如果涉及距离逻辑，只能全量查出后内存处理 (现有逻辑)
        List<View> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return PageDTO.empty(new Page<>(pageNum, 9));
        }

        // 优化：先计算距离并保留View对象，而不是先转成VO，减少对象创建开销
        // 使用包装类暂存距离信息
        class ViewWithDistance {
            final View view;
            final Long distance;
            ViewWithDistance(View v, Long d) { this.view = v; this.distance = d; }
        }

        List<ViewWithDistance> viewWithDistances = new ArrayList<>(list.size());
        for (View view : list) {
             Long distance = DistanceUtils.getDistance(currentLocation, view.getLocation());
             if (distance == null) {
                 distance = -1L;
             }

             // 提前过滤：如果在循环中发现距离不满足，直接丢弃，不进行后续处理
             if (needDistanceFilter) {
                 long maxDistance = Long.parseLong(ViewDistanceTypeEnum.of(distanceType).getDesc());
                 if (distance == -1L || distance > maxDistance) {
                     continue;
                 }
             }
             viewWithDistances.add(new ViewWithDistance(view, distance));
        }

        // 内存排序
        if (sortType != null) {
            if (sortType.equals(ViewSortTypeEnum.NEAREST_DISTANCE.getValue())) {
                viewWithDistances.sort(Comparator.comparing(o -> o.distance));
            } else if (sortType.equals(ViewSortTypeEnum.HIGHEST_RATING.getValue())) {
                viewWithDistances.sort((o1, o2) -> {
                    String r1 = o1.view.getRating();
                    String r2 = o2.view.getRating();
                    if (r1 == null && r2 == null) return 0;
                    if (r1 == null) return 1;
                    if (r2 == null) return -1;
                    return r2.compareTo(r1); // 降序
                });
            } else if (sortType.equals(ViewSortTypeEnum.LOWEST_PRICE.getValue())) {
                viewWithDistances.sort((o1, o2) -> {
                    java.math.BigDecimal p1 = parsePrice(String.valueOf(o1.view.getCost()));
                    java.math.BigDecimal p2 = parsePrice(String.valueOf(o2.view.getCost()));
                    return p1.compareTo(p2);
                });
            }
        }

        // 内存分页
        int pageSize = 9;
        int total = viewWithDistances.size();
        int fromIndex = (pageNum - 1) * pageSize;
        
        List<ViewListVO> pageList = new ArrayList<>();
        if (fromIndex < total) {
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<ViewWithDistance> subList = viewWithDistances.subList(fromIndex, toIndex);
            
            // 只转换当前页的数据
            pageList = subList.stream().map(vd -> ViewListVO.builder()
                    .id(vd.view.getViewId())
                    .name(vd.view.getName())
                    .location(vd.view.getLocation())
                    .cityName(vd.view.getCityName())
                    .adName(vd.view.getAdName())
                    .openTimeToday(vd.view.getOpenTimeToday())
                    .openTimeWeek(vd.view.getOpenTimeWeek())
                    .rating(vd.view.getRating())
                    .cost(vd.view.getCost() != null ? String.valueOf(vd.view.getCost()) : null)
                    .distance(vd.distance)
                    .url(vd.view.getImageUrl() != null ? Arrays.stream(vd.view.getImageUrl().split( ",")).toList().get(0) : null)
                    .build()).collect(Collectors.toList());
        }

        PageDTO<ViewListVO> pageDTO = new PageDTO<>();
        pageDTO.setTotal((long) total);
        pageDTO.setPages((long) ((total + pageSize - 1) / pageSize));
        pageDTO.setList(pageList);
        
        return pageDTO;
    }
    
    private BigDecimal parsePrice(String priceStr) {
        if (priceStr == null || priceStr.isEmpty()) {
            return new BigDecimal("999999"); // 价格未知排最后
        }
        try {
            return new BigDecimal(priceStr);
        } catch (Exception e) {
            return new BigDecimal("999999");
        }
    }

    @Override
    @Transactional
    public void saveOrUpdateByViewId(List<View> viewList) {
        if (CollectionUtil.isEmpty(viewList)) {
            return;
        }

        // 1. 去重：确保输入的viewList中没有重复的viewId
        Map<String, View> uniqueViewMap = viewList.stream()
                .collect(Collectors.toMap(View::getViewId, view -> view, (oldVal, newVal) -> newVal));
        
        List<View> distinctViewList = new ArrayList<>(uniqueViewMap.values());

        // 2. 查询数据库中已存在的所有数据
        List<String> viewIds = distinctViewList.stream().map(View::getViewId).collect(Collectors.toList());
        List<View> queryViewList = this.lambdaQuery().in(View::getViewId, viewIds).list();
        if (CollectionUtil.isEmpty(queryViewList)) {
            this.saveBatch(distinctViewList);
            return;
        }
        Map<String, View> dbViewMap = queryViewList.stream()
                .collect(Collectors.toMap(View::getViewId, view -> view));

        List<View> insertViewList = new ArrayList<>();
        List<View> updateViewList = new ArrayList<>();

        // 3. 分类：新增或更新
        for (View view : distinctViewList) {
            View queryView = dbViewMap.get(view.getViewId());
            if (queryView == null) {
                // 只有当传入的关键数据不为空时才新增
                if (view.getName() != null && !view.getName().trim().isEmpty()) {
                    view.setCreateTime(LocalDateTime.now());
                    view.setUpdateTime(LocalDateTime.now());
                    insertViewList.add(view);
                }
            } else {
                boolean needUpdate = false;
                View updateView = new View();
                updateView.setId(queryView.getId());
                
                // 逐个字段比对，只更新有变化且不为空的字段
                if (view.getName() != null && !Objects.equals(queryView.getName(), view.getName())) {
                    updateView.setName(view.getName());
                    needUpdate = true;
                }
                if (view.getLocation() != null && !Objects.equals(queryView.getLocation(), view.getLocation())) {
                    updateView.setLocation(view.getLocation());
                    needUpdate = true;
                }
                if (view.getNaviPoiid() != null && !Objects.equals(queryView.getNaviPoiid(), view.getNaviPoiid())) {
                    updateView.setNaviPoiid(view.getNaviPoiid());
                    needUpdate = true;
                }
                if (view.getCityName() != null && !Objects.equals(queryView.getCityName(), view.getCityName())) {
                    updateView.setCityName(view.getCityName());
                    needUpdate = true;
                }
                if (view.getAdName() != null && !Objects.equals(queryView.getAdName(), view.getAdName())) {
                    updateView.setAdName(view.getAdName());
                    needUpdate = true;
                }
                if (view.getAddress() != null && !Objects.equals(queryView.getAddress(), view.getAddress())) {
                    updateView.setAddress(view.getAddress());
                    needUpdate = true;
                }
                if (view.getTel() != null && !Objects.equals(queryView.getTel(), view.getTel())) {
                    updateView.setTel(view.getTel());
                    needUpdate = true;
                }
                if (view.getOpenTimeToday() != null && !Objects.equals(queryView.getOpenTimeToday(), view.getOpenTimeToday())) {
                    updateView.setOpenTimeToday(view.getOpenTimeToday());
                    needUpdate = true;
                }
                if (view.getOpenTimeWeek() != null && !Objects.equals(queryView.getOpenTimeWeek(), view.getOpenTimeWeek())) {
                    updateView.setOpenTimeWeek(view.getOpenTimeWeek());
                    needUpdate = true;
                }
                if (view.getRating() != null && !Objects.equals(queryView.getRating(), view.getRating())) {
                    updateView.setRating(view.getRating());
                    needUpdate = true;
                }
                if (view.getCost() != null && !Objects.equals(queryView.getCost(), view.getCost())) {
                    updateView.setCost(view.getCost());
                    needUpdate = true;
                }
                if (view.getImageUrl() != null && !Objects.equals(queryView.getImageUrl(), view.getImageUrl())) {
                    updateView.setImageUrl(view.getImageUrl());
                    needUpdate = true;
                }
                if (view.getTypeCode() != null && !Objects.equals(queryView.getTypeCode(), view.getTypeCode())) {
                    updateView.setTypeCode(view.getTypeCode());
                    needUpdate = true;
                }
                if (view.getType() != null && !Objects.equals(queryView.getType(), view.getType())) {
                    updateView.setType(view.getType());
                    needUpdate = true;
                }
                
                if (needUpdate) {
                    updateView.setUpdateTime(LocalDateTime.now());
                    updateViewList.add(updateView);
                }
            }
        }

        // 4. 执行批量操作
        if (CollectionUtil.isNotEmpty(insertViewList)) {
            this.saveBatch(insertViewList);
        }
        if (CollectionUtil.isNotEmpty(updateViewList)) {
            this.updateBatchById(updateViewList);
        }
    }

    private Long getDistance(OkHttpClient client, String remoteLocation, String type, String id, String currentLocation) {
        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_DRIVE_URL);
        if (httpUrl == null) {
            throw new IllegalArgumentException(ErrorInfo.Msg.URL_PARSE_ERROR);
        }

        HttpUrl url = httpUrl.newBuilder()
                .addQueryParameter("key", webApiKey)
                .addQueryParameter("origin", currentLocation)
                .addQueryParameter("destination", remoteLocation)
                .addQueryParameter("destination_type", type)
                .addQueryParameter("destination_id", id)
                .addQueryParameter("strategy", "2")
                .build();

        Request newRequest = new Request.Builder()
                .url(url)
                .get()
                .build();

        try {
            try (Response response = client.newCall(newRequest).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    // 接口调用失败，降级为直线距离
                    return DistanceUtils.getDistance(currentLocation, remoteLocation);
                }
                String result = response.body().string();
                DriveRouteResponse driveRouteResponse = JsonUtils.fromJson(result, DriveRouteResponse.class);
                if (driveRouteResponse == null) {
                    // 解析失败，降级
                    return DistanceUtils.getDistance(currentLocation, remoteLocation);
                }
                DriveRouteResponse.Route route = driveRouteResponse.getRoute();
                if (route == null) {
                    // 无路由信息，降级
                    return DistanceUtils.getDistance(currentLocation, remoteLocation);
                }
                List<DriveRouteResponse.Path> paths = route.getPaths();
                if (CollectionUtil.isEmpty(paths)) {
                    // 无路径信息，降级
                    return DistanceUtils.getDistance(currentLocation, remoteLocation);
                }
                DriveRouteResponse.Path path = paths.get(0);
                return Long.valueOf(path.getDistance());
            }
        } catch (IOException e) {
            // 发生异常，降级
            Log.error("获取驾车距离异常，降级为直线距离", e);
            return DistanceUtils.getDistance(currentLocation, remoteLocation);
        }
    }

    @Override
    public ViewDetailVO viewDetailQuery(String viewId) {

        if (StringUtils.isBlank(viewId)) {
            throw new BadRequestException("详情内容为空");
        }

        LambdaQueryWrapper<View> ViewQueryWrapper = new LambdaQueryWrapper<>();
        ViewQueryWrapper.eq(View::getViewId, viewId);
        View view = this.getOne(ViewQueryWrapper);
        if (view == null) {
            throw new BadRequestException("该景点内容暂时不进行开放浏览");
        }

        ViewDetailVO viewDetailVO = new ViewDetailVO();
        viewDetailVO.setId(view.getViewId());
        viewDetailVO.setName(view.getName());
        viewDetailVO.setLocation(view.getLocation());
        viewDetailVO.setAddress(view.getAddress());
        viewDetailVO.setPhone(view.getTel());
        viewDetailVO.setCost(view.getCost());
        viewDetailVO.setOpenTimeWeek(view.getOpenTimeWeek());
        viewDetailVO.setUrl(view.getImageUrl());
        viewDetailVO.setDescription(view.getDescription());

        String adName = view.getAdName();
        List<CityCode> cityCodeList = cityCodeService.lambdaQuery()
                .eq(CityCode::getName, adName).list();
        if (CollectionUtil.isEmpty(cityCodeList)) {
            throw new BadRequestException("该景点内容暂时不进行开放浏览");
        }
        CityCode cityCode = cityCodeList.get(0);
        String adCode = cityCode.getAdCode();

        if (cityCodeList.size() > 1) {
            //处理石家庄和张家口存在相同区名称的问题
            String cityName = view.getCityName();
            if (cityName != null && cityName.equals("石家庄市")) {
                adCode = "130104";
            }
            if (cityName != null && cityName.equals("张家口市")) {
                adCode = "130703";
            }
        }

        WeatherResponse weatherResponse = this.getWeather(adCode);
        if (weatherResponse != null) {
            List<WeatherResponse.LiveWeather> lives = weatherResponse.getLives();
            if (CollectionUtil.isNotEmpty(lives)) {
                WeatherResponse.LiveWeather liveWeather = lives.get(0);
                viewDetailVO.setWeather(liveWeather.getWeather());
                viewDetailVO.setTemperature(liveWeather.getTemperature());
                viewDetailVO.setWindPower(liveWeather.getWindpower());
                viewDetailVO.setHumidity(liveWeather.getHumidity());
            }
        }

        return viewDetailVO;
    }

    private WeatherResponse getWeather(String adCode) {

        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_WEATHER_URL);
        if (httpUrl == null) {
            throw new IllegalArgumentException(ErrorInfo.Msg.URL_PARSE_ERROR);
        }

        HttpUrl url = httpUrl.newBuilder()
                .addQueryParameter("key", webApiKey)
                .addQueryParameter("city", adCode)
                .addQueryParameter("extensions", "base")  //返回实况天气
                .build();

        Request newRequest = new Request.Builder()
                .url(url)
                .get()
                .build();

        OkHttpClient client = new OkHttpClient();
        try {
            try (Response response = client.newCall(newRequest).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.error("获取天气异常");
                    return null;
                }
                String result = response.body().string();
                WeatherResponse weatherResponse = JsonUtils.fromJson(result, WeatherResponse.class);
                if (weatherResponse != null) {
                    return weatherResponse;
                }
            }
        } catch (IOException e) {
            Log.error("获取天气接口异常", e);
            return null;
        }
        return null;
    }

    @Override
    public Void collectView(ViewCollectDTO dto) {
        if (StringUtils.isBlank(dto.getViewId()) || dto.getIsCollect() == null) {
            throw new BadRequestException("收藏内容不能为空");
        }

        String key = RedisConstants.COLLECTION_VIEW_KEY + UserContext.getUser();
        String countKey = RedisConstants.COLLECTION_COUNT_VIEW_KEY;
        String itemId = dto.getViewId();
        String operation = dto.getIsCollect() ? "1" : "0";

        redisTemplate.execute(TOGGLE_INTERACTION_SCRIPT, Arrays.asList(key, countKey), itemId, operation);
        return null;
    }

    @Override
    public Set<String> checkCollection(List<String> viewIdList) {
        if (CollectionUtil.isEmpty(viewIdList)) {
            return null;
        }

        String key = RedisConstants.COLLECTION_VIEW_KEY + UserContext.getUser();
        Set<String> memberSet = redisTemplate.opsForSet().members(key);
        if (CollectionUtil.isEmpty(memberSet)) {
            return null;
        }

        Set<String> resultSet = new HashSet<>();
        for (String viewId : memberSet) {
            if (viewIdList.contains(viewId)) {
                resultSet.add(viewId);
            }
        }
        return resultSet;
    }

    @Override
    public List<ViewHotVO> viewHotListQuery() {
        List<ViewHotVO> viewHotVOList = new ArrayList<>();

        Set<String> viewSet = redisTemplate.opsForZSet()
                .reverseRange(RedisConstants.ENJOY_COUNT_VIEW_KEY, 0, 7);

        if (CollUtils.isEmpty(viewSet)) {
            Page<View> page = this.lambdaQuery()
                    .page(new Page<>(1, 8));

            List<View> viewList = page.getRecords();
            if (CollUtils.isNotEmpty(viewList)) {
                for (View view : viewList) {
                    ViewHotVO viewHotVO = new ViewHotVO();
                    viewHotVO.setViewId(view.getViewId());
                    viewHotVO.setViewName(view.getName());
                    String imageUrl = view.getImageUrl();
                    if (StringUtils.isNotBlank(imageUrl)) {
                        viewHotVO.setImageUrl(imageUrl.split(",")[0]);
                    }
                    viewHotVO.setCost(view.getCost());
                    viewHotVOList.add(viewHotVO);
                }
            }
            return viewHotVOList;
        }

        if (CollUtils.isNotEmpty(viewSet) && viewSet.size() < 8) {
            List<View> list = this.lambdaQuery().in(View::getViewId, viewSet)
                    .list();
            if (CollUtils.isNotEmpty(list)) {
                for (View view : list) {
                    ViewHotVO viewHotVO = new ViewHotVO();
                    viewHotVO.setViewId(view.getViewId());
                    viewHotVO.setViewName(view.getName());
                    String imageUrl = view.getImageUrl();
                    if (StringUtils.isNotBlank(imageUrl)) {
                        viewHotVO.setImageUrl(imageUrl.split(",")[0]);
                    }
                    viewHotVO.setCost(view.getCost());
                    viewHotVOList.add(viewHotVO);
                }
            }

            int pageSize = 8 - viewSet.size();
            Page<View> page = this.lambdaQuery()
                    .notIn(View::getViewId, viewSet)
                    .page(new Page<>(1, pageSize));

            List<View> viewList = page.getRecords();
            if (CollUtils.isNotEmpty(viewList)) {
                for (View view : viewList) {
                    ViewHotVO viewHotVO = new ViewHotVO();
                    viewHotVO.setViewId(view.getViewId());
                    viewHotVO.setViewName(view.getName());
                    String imageUrl = view.getImageUrl();
                    if (StringUtils.isNotBlank(imageUrl)) {
                        viewHotVO.setImageUrl(imageUrl.split(",")[0]);
                    }
                    viewHotVO.setCost(view.getCost());
                    viewHotVOList.add(viewHotVO);
                }
            }
            return viewHotVOList;
        }

        List<View> list = this.lambdaQuery().in(View::getViewId, viewSet)
                .list();
        if (CollUtils.isNotEmpty(list)) {
            for (View view : list) {
                ViewHotVO viewHotVO = new ViewHotVO();
                viewHotVO.setViewId(view.getViewId());
                viewHotVO.setViewName(view.getName());
                String imageUrl = view.getImageUrl();
                if (StringUtils.isNotBlank(imageUrl)) {
                    viewHotVO.setImageUrl(imageUrl.split(",")[0]);
                }
                viewHotVO.setCost(view.getCost());
                viewHotVOList.add(viewHotVO);
            }
        }
        return viewHotVOList;
    }

    @Override
    public Void likeView(ViewLikeDTO dto) {
        if (StringUtils.isBlank(dto.getViewId()) || dto.getIsLike() == null) {
            throw new BadRequestException("点赞内容不能为空");
        }

        String key = RedisConstants.ENJOY_VIEW_KEY + UserContext.getUser();
        String countKey = RedisConstants.ENJOY_COUNT_VIEW_KEY;
        String itemId = dto.getViewId();
        String operation = dto.getIsLike() ? "1" : "0";

        redisTemplate.execute(TOGGLE_INTERACTION_SCRIPT, Arrays.asList(key, countKey), itemId, operation);
        return null;
    }

    @Override
    public Boolean checkLike(String viewId) {
        String key = RedisConstants.ENJOY_VIEW_KEY + UserContext.getUser();
        return redisTemplate.opsForSet().isMember(key, viewId);
    }

    @Override
    public Map<String, String> getImageByViewIdSet(Set<String> targetIdSet) {
        if (CollUtils.isEmpty(targetIdSet)) {
            return null;
        }

        List<View> list = this.lambdaQuery().in(View::getViewId, targetIdSet)
                .list();
        if (CollUtils.isEmpty(list)) {
            return null;
        }

        Map<String, String> imageMap = new HashMap<>();
        for (View view : list) {
            String imageUrl = view.getImageUrl();
            if (StringUtils.isNotBlank(imageUrl)) {
                imageMap.put(view.getViewId(), imageUrl.split(",")[0]);
            }
        }
        return imageMap;
    }

    @Override
    public PageDTO<ViewListVO> queryCollectedViews(Integer pageNum) {
        Integer userId = UserContext.getUser();
        String key = RedisConstants.COLLECTION_VIEW_KEY + userId;
        Set<String> viewIdSet = redisTemplate.opsForSet().members(key);

        if (CollectionUtil.isEmpty(viewIdSet)) {
            return PageDTO.empty(new Page<>(pageNum, 10));
        }

        int total = viewIdSet.size();
        int pageSize = 10;
        int fromIndex = (pageNum - 1) * pageSize;

        if (fromIndex >= total) {
            return PageDTO.empty(new Page<>(pageNum, pageSize));
        }

        List<String> viewIdList = new ArrayList<>(viewIdSet);
        // 为了分页稳定，可以排个序，但这取决于Set取出顺序，最好按加入时间排（ZSet），但这用的Set，就简单排序ID吧
        Collections.sort(viewIdList);
        
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<String> subList = viewIdList.subList(fromIndex, toIndex);

        List<View> viewList = this.lambdaQuery().in(View::getViewId, subList).list();
        
        // 保持ID顺序
        Map<String, View> viewMap = viewList.stream().collect(Collectors.toMap(View::getViewId, v -> v));
        List<ViewListVO> voList = new ArrayList<>();
        
        for (String id : subList) {
            View view = viewMap.get(id);
            if (view != null) {
                 voList.add(ViewListVO.builder()
                        .id(view.getViewId())
                        .name(view.getName())
                        .location(view.getLocation())
                        .cityName(view.getCityName())
                        .adName(view.getAdName())
                        .openTimeToday(view.getOpenTimeToday())
                        .openTimeWeek(view.getOpenTimeWeek())
                        .rating(view.getRating())
                        .cost(view.getCost() != null ? String.valueOf(view.getCost()) : null)
                        .url(view.getImageUrl() != null ? view.getImageUrl().split(",")[0] : null)
                        .build());
            }
        }

        PageDTO<ViewListVO> pageDTO = new PageDTO<>();
        pageDTO.setTotal((long) total);
        pageDTO.setPages((long) ((total + pageSize - 1) / pageSize));
        pageDTO.setList(voList);

        return pageDTO;
    }

    @Override
    public Void reportView(String viewId) {
        // 生成今天的redis·key
        Integer userId = UserContext.getUser();
        String today = DateUtils.format(new Date(), "yyyyMMdd");
        String key = "task:view:scenic:" + userId + ":" + today;

        // 判断今天是否已经完成了任务
        try {
            Boolean isFinished = pointClient.checkTask(userId);
            if (isFinished) {
                return null;
            }
        } catch (Exception e) {
            throw new CommonException("获取任务状态异常");
        }

        redisTemplate.opsForSet().add(key, viewId);
        // 设置过期时间 (确保第二天重置)
        redisTemplate.expire(key, 1, TimeUnit.DAYS);

        Long count = redisTemplate.opsForSet().size(key);
        if (count != null && count >= 3) {
            return null;
        }
        return null;
    }
}
