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
import com.content.domain.vo.poi.WeatherResponse;
import com.content.mapper.ViewMapper;
import com.content.service.CityCodeService;
import com.content.service.ViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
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
    public PageDTO<ViewListVO> viewListQuery(String name, Integer pageNum, String currentLocation, Integer category, Integer distanceType, Integer sortType) {

        Double lon = null;
        Double lat = null;
        if (StringUtils.isNotBlank(currentLocation)) {
            String[] split = currentLocation.split(",");
            if (split.length == 2) {
                try {
                    lon = Double.parseDouble(split[0]);
                    lat = Double.parseDouble(split[1]);
                } catch (NumberFormatException e) {
                    log.error("Invalid currentLocation format: {}", currentLocation);
                }
            }
        }

        Long maxDistance = null;
        if (distanceType != null && !distanceType.equals(ViewDistanceTypeEnum.RADIUS_UNLIMITED.getValue())) {
            maxDistance = Long.parseLong(ViewDistanceTypeEnum.of(distanceType).getDesc());
        }

        Page<ViewListVO> page = new Page<>(pageNum, 9);
        Page<ViewListVO> resultPage = this.baseMapper.queryViewList(page,name, category, lon, lat, maxDistance, sortType);

        if (CollectionUtil.isNotEmpty(resultPage.getRecords())) {
            resultPage.getRecords().forEach(vo -> {
                if (StringUtils.isNotBlank(vo.getUrl())) {
                    vo.setUrl(vo.getUrl().split(",")[0]);
                }
            });
        }

        return PageDTO.of(resultPage);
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

        if (CollectionUtil.isNotEmpty(distinctViewList)) {
            this.baseMapper.saveOrUpdateByViewId(distinctViewList);
        }

    }

    @Override
    public ViewDetailVO viewDetailQuery(String viewId) {

        // 浏览量加1
        this.countVisitorTraffic(viewId);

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

    private void countVisitorTraffic(String viewId) {
        LocalDate now = LocalDate.now();
        WeekFields weekFields = WeekFields.ISO; // 使用 ISO 标准，周一为一周的开始
        int year = now.getYear();
        int weekNumber = now.get(weekFields.weekOfWeekBasedYear());
        String currentWeekKey = RedisConstants.VIEW_COUNT_ATTRACTION_KEY + year + "-" + weekNumber;

        redisTemplate.opsForHash().increment(currentWeekKey, viewId, 1);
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
            log.error("获取天气接口异常", e);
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

    @Override
    public List<View> getViewList(String keyword, String cityName) {
        return this.lambdaQuery()
                .like(StringUtils.isNotBlank(keyword), View::getName, keyword)
                .and(StringUtils.isNotBlank(cityName), wrapper -> wrapper
                        .like(View::getCityName, cityName)
                        .or()
                        .like(View::getAdName, cityName)
                )
                .list();
    }
}
