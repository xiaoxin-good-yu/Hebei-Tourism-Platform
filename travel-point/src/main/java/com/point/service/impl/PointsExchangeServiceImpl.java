package com.point.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.CollUtils;
import com.common.utils.UserContext;
import com.point.domain.PointsExchange;
import com.point.domain.PointsGoods;
import com.point.domain.vo.ExchangeRecordVO;
import com.point.service.PointsExchangeService;
import com.point.service.PointsGoodsService;
import com.point.mapper.PointsExchangeMapper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【points_exchange(积分兑换记录表)】的数据库操作Service实现
* @createDate 2026-03-17 15:30:57
*/
@Service
public class PointsExchangeServiceImpl extends ServiceImpl<PointsExchangeMapper, PointsExchange> implements PointsExchangeService{

    @Autowired
    @Lazy
    private PointsGoodsService pointsGoodsService;

    @Override
    public List<ExchangeRecordVO> getExchangeRecords() {
        Integer userId = UserContext.getUser();
        if (userId == null) {
            return new ArrayList<>();
        }

        List<PointsExchange> exchangeList = this.lambdaQuery()
                .eq(PointsExchange::getUserId, userId)
                .orderByDesc(PointsExchange::getCreateTime)
                .list();

        if (CollUtils.isEmpty(exchangeList)) {
            return new ArrayList<>();
        }

        List<Long> goodsIds = exchangeList.stream()
                .map(PointsExchange::getGoodsId)
                .distinct()
                .collect(Collectors.toList());

        List<PointsGoods> goodsList = pointsGoodsService.listByIds(goodsIds);
        Map<Long, PointsGoods> goodsMap = goodsList.stream()
                .collect(Collectors.toMap(PointsGoods::getId, g -> g));

        List<ExchangeRecordVO> voList = new ArrayList<>();
        for (PointsExchange exchange : exchangeList) {
            ExchangeRecordVO vo = new ExchangeRecordVO();
            vo.setId(exchange.getId());
            vo.setGoodsId(exchange.getGoodsId());
            vo.setPoints(exchange.getPoints());
            vo.setStatus(exchange.getStatus());
            vo.setCreateTime(exchange.getCreateTime());

            PointsGoods goods = goodsMap.get(exchange.getGoodsId());
            if (goods != null) {
                vo.setName(goods.getName());
                vo.setImage(goods.getImage());
            }
            voList.add(vo);
        }

        return voList;
    }
}




