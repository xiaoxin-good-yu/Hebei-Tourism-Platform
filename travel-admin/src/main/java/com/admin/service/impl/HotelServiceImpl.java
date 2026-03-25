package com.admin.service.impl;

import com.admin.domain.po.Hotel;
import com.admin.domain.vo.TopVO;
import com.admin.mapper.HotelMapper;
import com.admin.service.HotelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.RedisConstants;
import com.common.utils.CollUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service实现
* @createDate 2026-03-22 21:04:08
*/
@Service
@RequiredArgsConstructor
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService{

    private final StringRedisTemplate redisTemplate;

    @Override
    public List<TopVO> queryHotHotelTop() {
        Set<ZSetOperations.TypedTuple<String>> typedTuples = redisTemplate.opsForZSet()
                .reverseRangeWithScores(RedisConstants.ENJOY_COUNT_HOTEL_KEY, 0, 9);
        if (CollUtils.isEmpty(typedTuples)) {
            return null;
        }
        Set<String> hotelIdSet = typedTuples.stream()
                .map(ZSetOperations.TypedTuple::getValue).collect(Collectors.toSet());

        List<Hotel> list = this.lambdaQuery()
                .in(Hotel::getHotelId, hotelIdSet)
                .select(Hotel::getHotelId, Hotel::getName)
                .list();
        Map<String, String> hotelNameMap = list.stream()
                .collect(Collectors.toMap(Hotel::getHotelId, Hotel::getName));

        return typedTuples.stream()
                .map(tuple -> {
                    TopVO topVO = new TopVO();
                    topVO.setName(hotelNameMap.get(tuple.getValue()));
                    topVO.setValue(Objects.requireNonNull(tuple.getScore()).longValue());
                    return topVO;
                })
                .collect(Collectors.toList());
    }
}




