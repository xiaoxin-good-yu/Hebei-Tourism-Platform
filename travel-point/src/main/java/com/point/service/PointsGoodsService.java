package com.point.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.point.domain.PointsGoods;
import com.point.domain.vo.GoodsRankVO;
import com.point.domain.vo.GoodsVO;

import java.util.List;

/**
* @author 86151
* @description 针对表【points_goods(积分商城商品表)】的数据库操作Service
* @createDate 2026-03-17 15:30:50
*/
public interface PointsGoodsService extends IService<PointsGoods> {

    List<GoodsVO> goodsQuery(Integer type);

    GoodsVO getGoodsDetail(Long id);

    void exchange(Long id, Integer points);

    List<GoodsRankVO> getGoodsExchangeRank();
}
