package com.point.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.PointsRecordConstants;
import com.common.exceptions.CommonException;
import com.common.utils.CollUtils;
import com.common.utils.UserContext;
import com.point.domain.PointsExchange;
import com.point.domain.PointsGoods;
import com.point.domain.PointsRecord;
import com.point.domain.UserPoints;
import com.point.domain.vo.GoodsRankVO;
import com.point.domain.vo.GoodsVO;
import com.point.mapper.PointsGoodsMapper;
import com.point.service.PointsExchangeService;
import com.point.service.PointsGoodsService;
import com.point.service.PointsRecordService;
import com.point.service.UserPointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
* @author 86151
* @description 针对表【points_goods(积分商城商品表)】的数据库操作Service实现
* @createDate 2026-03-17 15:30:50
*/
@Service
@Slf4j
@RequiredArgsConstructor
public class PointsGoodsServiceImpl extends ServiceImpl<PointsGoodsMapper, PointsGoods> implements PointsGoodsService{

    private final PointsExchangeService pointsExchangeService;

    private final UserPointsService userPointsService;

    private final PointsRecordService pointsRecordService;

    @Override
    public List<GoodsVO> goodsQuery(Integer type) {
        if (type == null) {
            return null;
        }
        QueryWrapper<PointsGoods> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(PointsGoods::getStatus, 1)
                .eq(PointsGoods::getIsDeleted, 0);

        if (Objects.equals(type, PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_COUPON)) {
            queryWrapper.lambda()
                    .eq(PointsGoods::getType, PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_COUPON);
        } else if (Objects.equals(type, PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_REAL_GOODS)) {
            queryWrapper.lambda()
                    .eq(PointsGoods::getType, PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_REAL_GOODS);
        } else if (Objects.equals(type, PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_VIRTUAL)) {
            queryWrapper.lambda()
                    .eq(PointsGoods::getType, PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_VIRTUAL);
        }

        List<PointsGoods> list = this.list(queryWrapper);
        if (CollUtils.isEmpty(list)) {
            return null;
        }

        List<GoodsVO> goodsVOList = new ArrayList<>();
        for (PointsGoods pointsGoods : list) {
            GoodsVO goodsVO = new GoodsVO();
            goodsVO.setId(pointsGoods.getId());
            goodsVO.setName(pointsGoods.getName());
            goodsVO.setImage(pointsGoods.getImage());
            goodsVO.setPoints(pointsGoods.getPoints());
            goodsVO.setTag(pointsGoods.getTag());
            goodsVO.setStock(pointsGoods.getStock());
            goodsVO.setExchangeCount(pointsGoods.getExchangeCount());
            goodsVO.setDescription(pointsGoods.getDescription());
            goodsVO.setType(pointsGoods.getType());
            goodsVOList.add(goodsVO);
        }
        return goodsVOList;
    }

    @Override
    public GoodsVO getGoodsDetail(Long id) {
        if (id == null) {
            return null;
        }
        PointsGoods pointsGoods = this.getById(id);
        if (pointsGoods == null || pointsGoods.getStatus() == 0 || pointsGoods.getIsDeleted() == 1) {
            return null;
        }
        GoodsVO goodsVO = new GoodsVO();
        goodsVO.setId(pointsGoods.getId());
        goodsVO.setName(pointsGoods.getName());
        goodsVO.setImage(pointsGoods.getImage());
        goodsVO.setPoints(pointsGoods.getPoints());
        goodsVO.setTag(pointsGoods.getTag());
        goodsVO.setStock(pointsGoods.getStock());
        goodsVO.setExchangeCount(pointsGoods.getExchangeCount());
        goodsVO.setDescription(pointsGoods.getDescription());
        goodsVO.setType(pointsGoods.getType());
        return goodsVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchange(Long id, Integer points) {
        if (id == null) {
            throw new CommonException("商品ID不能为空");
        }

        PointsGoods pointsGoods = this.getById(id);
        if (pointsGoods == null || pointsGoods.getStatus() == 0 || pointsGoods.getIsDeleted() == 1) {
            throw new CommonException("商品不存在");
        }
        if (pointsGoods.getStock() <= 0) {
            throw new CommonException("商品已售罄");
        }

        if (!Objects.equals(pointsGoods.getType(), PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_VIRTUAL)) {
            this.baseMapper.updateStockAndExchangeCountById(id);
        } else {
            this.lambdaUpdate()
                    .eq(PointsGoods::getId, id)
                    .set(PointsGoods::getExchangeCount, pointsGoods.getExchangeCount() + 1)
                    .update();
        }

        PointsExchange pointsExchange = new PointsExchange();
        pointsExchange.setUserId(UserContext.getUser());
        pointsExchange.setGoodsId(id);
        pointsExchange.setPoints(points);
        if (Objects.equals(pointsGoods.getType(), PointsRecordConstants.PointsGoodsType.POINTS_GOODS_TYPE_REAL_GOODS)) {
            pointsExchange.setStatus(PointsRecordConstants.PointsExchangeStatus.PENDING_SHIPMENT);
        } else {
            pointsExchange.setStatus(PointsRecordConstants.PointsExchangeStatus.COMPLETED);
        }
        pointsExchange.setCreateTime(LocalDateTime.now());
        pointsExchange.setUpdateTime(LocalDateTime.now());
        pointsExchangeService.save(pointsExchange);

        userPointsService.lambdaUpdate()
                .setSql("points = points - " + points)
                .eq(UserPoints::getUserId, UserContext.getUser())
                .ge(UserPoints::getPoints, points)
                .update();

        PointsRecord pointsRecord = new PointsRecord();
        pointsRecord.setUserId(UserContext.getUser());
        pointsRecord.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_REDEEM_GOODS);
        pointsRecord.setAmount(-points);
        pointsRecord.setDescription("兑换商品：" + pointsGoods.getName());
        pointsRecord.setCreateTime(LocalDateTime.now());
        pointsRecordService.save(pointsRecord);
    }

    @Override
    public List<GoodsRankVO> getGoodsExchangeRank() {
        List<PointsGoods> list = this.lambdaQuery()
                .orderByDesc(PointsGoods::getExchangeCount)
                .last("limit 10")
                .list();
        if (CollUtils.isEmpty(list)) {
            return null;
        }

        List<GoodsRankVO> goodsRankVOList = new ArrayList<>();
        for (PointsGoods pointsGoods : list) {
            GoodsRankVO goodsRankVO = new GoodsRankVO();
            goodsRankVO.setName(pointsGoods.getName());
            goodsRankVO.setImage(pointsGoods.getImage());
            goodsRankVO.setExchangeCount(pointsGoods.getExchangeCount());
            goodsRankVOList.add(goodsRankVO);
        }
        return goodsRankVOList;
    }
}




