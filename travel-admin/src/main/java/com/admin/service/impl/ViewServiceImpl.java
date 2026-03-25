package com.admin.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.admin.domain.po.View;
import com.admin.domain.vo.TopVO;
import com.admin.mapper.ViewMapper;
import com.admin.service.ViewService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.RedisConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
}




