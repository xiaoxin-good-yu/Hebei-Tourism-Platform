package com.admin.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.admin.domain.dto.ViewChangeDTO;
import com.admin.domain.dto.ViewDTO;
import com.admin.domain.po.CityCode;
import com.admin.domain.po.View;
import com.admin.domain.vo.TopVO;
import com.admin.domain.vo.ViewDetailVO;
import com.admin.domain.vo.ViewPageVO;
import com.admin.mapper.ViewMapper;
import com.admin.service.CityCodeService;
import com.admin.service.ViewService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ApiConstants;
import com.common.constants.RedisConstants;
import com.common.utils.CollUtils;
import com.common.utils.RandomUtils;
import com.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【view(游玩景点表)】的数据库操作Service实现
* @createDate 2026-03-24 22:09:34
*/
@Service
@RequiredArgsConstructor
public class ViewServiceImpl extends ServiceImpl<ViewMapper, View> implements ViewService{

    private final StringRedisTemplate redisTemplate;

    private final CityCodeService cityCodeService;

    @Override
    public List<Map<String, Long>> queryHotViewProportion() {
        LocalDate now = LocalDate.now();
        WeekFields weekFields = WeekFields.ISO; // 使用 ISO 标准，周一为一周的开始
        int currentWeekBasedYear  = now.getYear();
        int currentWeekNumber  = now.get(weekFields.weekOfWeekBasedYear());
        String currentWeekKey = RedisConstants.VIEW_COUNT_ATTRACTION_KEY + currentWeekBasedYear + "-" + currentWeekNumber;

        Map<Object, Object> entries = redisTemplate.opsForHash().entries(currentWeekKey);
        List<Map.Entry<Object, Object>> top5 = entries.entrySet()
                .stream()
                .filter(entry -> entry.getValue() != null) // 过滤 null 值
                .sorted(Map.Entry.comparingByValue(
                        (v1, v2) -> {
                            long l1 = Long.parseLong(v1.toString());
                            long l2 = Long.parseLong(v2.toString());
                            return Long.compare(l2, l1); // 降序：l2 - l1
                        }
                ))
                .limit(5)
                .toList();

        Set<String> viewIdSet = top5.stream().map(entry -> entry.getKey().toString()).collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(viewIdSet)) {
            return null;
        }
        List<View> list = this.lambdaQuery()
                .in(View::getViewId, viewIdSet)
                .select(View::getViewId, View::getName)
                .list();
        Map<String, String> viewNameMap = list.stream()
                .collect(Collectors.toMap(View::getViewId, View::getName));

        return top5.stream()
                .map(entry -> {
                    Map<String, Long> map = new HashMap<>();
                    map.put(viewNameMap.get(entry.getKey().toString()), Long.parseLong(entry.getValue().toString()));
                    return map;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<TopVO> queryHotViewTop() {
        Set<String> viewIdSet = redisTemplate.opsForZSet()
                .reverseRange(RedisConstants.ENJOY_COUNT_VIEW_KEY, 0, 7);

        if (CollectionUtil.isEmpty(viewIdSet)) {
            return null;
        }

        List<View> list = this.lambdaQuery().in(View::getViewId, viewIdSet)
                .list();

        if (CollectionUtil.isEmpty(list)) {
            return null;
        }

        Map<String, String> viewMap = list.stream().collect(Collectors.toMap(View::getViewId, View::getName));

        List<TopVO> topVOList = new ArrayList<>();
        for (String viewId : viewIdSet) {
            TopVO topVO = new TopVO();
            topVO.setName(viewMap.get(viewId));
            Double score = redisTemplate.opsForZSet().score(RedisConstants.ENJOY_COUNT_VIEW_KEY, viewId);
            topVO.setValue(score != null ? score.longValue() : 0L);
            topVOList.add(topVO);
        }

        return topVOList;
    }

    @Override
    public ViewPageVO queryViewList(ViewDTO dto) {

        QueryWrapper<View> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(dto.getName())) {
            queryWrapper.lambda()
                    .like(View::getName, dto.getName());
        }
        if (dto.getCategory() != null) {
            queryWrapper.lambda()
                    .eq(View::getCategory, dto.getCategory());
        }
        if (StringUtils.isNotBlank(dto.getAdCode())) {
            CityCode cityCode = cityCodeService.lambdaQuery()
                    .eq(CityCode::getAdCode, dto.getAdCode())
                    .one();
            String name = cityCode.getName();

            if (name.equals(ApiConstants.SHIJIAZHUANG) || name.equals(ApiConstants.TANGSHAN)
                    || name.equals(ApiConstants.QINHUANGDAO) || name.equals(ApiConstants.HANDAN)
                    || name.equals(ApiConstants.XINGTAI) || name.equals(ApiConstants.BAODING)
                    || name.equals(ApiConstants.ZHANGJIAKOU) || name.equals(ApiConstants.CHENGDE)
                    || name.equals(ApiConstants.CANGZHOU) || name.equals(ApiConstants.LANGFANG)
                    || name.equals(ApiConstants.HENGSHUI)) {
                queryWrapper.lambda()
                        .eq(View::getCityName, name);
            } else {
                String cityName = null;
                if (dto.getAdCode().equals("130104")) {
                    cityName = "石家庄市";
                }
                if (dto.getAdCode().equals("130703")) {
                    cityName = "张家口市";
                }
                queryWrapper.lambda()
                        .eq(cityName != null, View::getCityName, cityName)
                        .eq(View::getAdName, name);
            }

        }

        Page<View> page = this.page(new Page<>(dto.getPageNo(), dto.getPageSize()), queryWrapper);

        ViewPageVO viewPageVO = new ViewPageVO();
        viewPageVO.setTotal(page.getTotal());
        List<View> records = page.getRecords();
        if (CollUtils.isNotEmpty(records)) {
            List<ViewPageVO.ViewVO> list = records.stream()
                    .map(record -> {
                        ViewPageVO.ViewVO viewVO = new ViewPageVO.ViewVO();
                        viewVO.setId(record.getId());
                        viewVO.setName(record.getName());
                        viewVO.setCityName(record.getCityName());
                        viewVO.setAdName(record.getAdName());
                        viewVO.setCost(record.getCost());
                        viewVO.setCategory(record.getCategory());
                        return viewVO;
                    }).toList();
            viewPageVO.setList(list);
        }
        return viewPageVO;
    }

    @Override
    public ViewDetailVO queryViewDetail(Integer id) {
        View view = this.getById(id);
        if (view == null) {
            return null;
        }
        ViewDetailVO viewDetailVO = new ViewDetailVO();
        viewDetailVO.setName(view.getName());
        viewDetailVO.setLocation(view.getLocation());
        viewDetailVO.setCityName(view.getCityName());
        viewDetailVO.setAdName(view.getAdName());
        viewDetailVO.setAddress(view.getAddress());
        viewDetailVO.setOpenTimeWeek(view.getOpenTimeWeek());
        viewDetailVO.setTel(view.getTel());
        viewDetailVO.setCost(view.getCost());
        viewDetailVO.setImageUrl(view.getImageUrl());
        viewDetailVO.setCategory(view.getCategory());
        viewDetailVO.setDescription(view.getDescription());
        return viewDetailVO;
    }

    @Override
    public void updateView(ViewChangeDTO dto) {
        View view = new View();
        view.setId(dto.getId());
        view.setName(dto.getName());
        view.setLocation(dto.getLocation());
        view.setCityName(dto.getCityName());
        view.setAdName(dto.getAdName());
        view.setAddress(dto.getAddress());
        view.setOpenTimeWeek(dto.getOpenTimeWeek());
        view.setTel(dto.getTel());
        view.setCost(dto.getCost());
        view.setImageUrl(dto.getImageUrl());
        view.setCategory(dto.getCategory());
        view.setDescription(dto.getDescription());
        view.setUpdateTime(LocalDateTime.now());
        
        // 设置空间字段
        if (StringUtils.isNotBlank(dto.getLocation())) {
            String[] split = dto.getLocation().split(",");
            if (split.length == 2) {
                // 使用 ST_PointFromText 并处理经纬度
                String pointSql = String.format("ST_PointFromText('POINT(%s %s)')", split[0], split[1]);
                this.lambdaUpdate()
                        .eq(View::getId, view.getId())
                        .set(View::getName, view.getName())
                        .set(View::getLocation, view.getLocation())
                        .set(View::getCityName, view.getCityName())
                        .set(View::getAdName, view.getAdName())
                        .set(View::getAddress, view.getAddress())
                        .set(View::getOpenTimeWeek, view.getOpenTimeWeek())
                        .set(View::getTel, view.getTel())
                        .set(View::getCost, view.getCost())
                        .set(View::getImageUrl, view.getImageUrl())
                        .set(View::getCategory, view.getCategory())
                        .set(View::getDescription, view.getDescription())
                        .set(View::getUpdateTime, view.getUpdateTime())
                        .setSql("location_point = " + pointSql)
                        .update();
                return;
            }
        }
        
        this.updateById(view);
    }

    @Override
    public void addView(ViewChangeDTO dto) {
        View view = new View();
        view.setViewId(RandomUtils.randomNumbers(7));
        view.setName(dto.getName());
        view.setLocation(dto.getLocation());
        view.setCityName(dto.getCityName());
        view.setAdName(dto.getAdName());
        view.setAddress(dto.getAddress());
        view.setOpenTimeWeek(dto.getOpenTimeWeek());
        view.setTel(dto.getTel());
        view.setCost(dto.getCost());
        view.setImageUrl(dto.getImageUrl());
        view.setCategory(dto.getCategory());
        view.setDescription(dto.getDescription());
        view.setTypeCode(RandomUtils.randomNumbers(7));
        view.setCreateTime(LocalDateTime.now());
        view.setUpdateTime(LocalDateTime.now());
        
        // 由于 location_point 是 Geometry 类型，MyBatis Plus 默认的 save() 无法直接处理，且该字段在数据库中没有默认值
        // 所以我们通过 ViewMapper 中自定义的 insertWithPoint 方法，在插入时利用 ST_PointFromText 函数直接写入经纬度
        String pointStr = "POINT(116.404 39.915)"; // 默认值
        if (StringUtils.isNotBlank(dto.getLocation())) {
            String[] split = dto.getLocation().split(",");
            if (split.length == 2) {
                pointStr = String.format("POINT(%s %s)", split[0], split[1]);
            }
        }
        
        this.getBaseMapper().insertWithPoint(view, pointStr);
    }

    @Override
    public void deleteView(Integer id) {
        this.removeById(id);
    }
}




