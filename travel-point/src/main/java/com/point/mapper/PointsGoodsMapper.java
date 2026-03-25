package com.point.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.point.domain.PointsGoods;
import org.apache.ibatis.annotations.Update;

/**
* @author 86151
* @description 针对表【points_goods(积分商城商品表)】的数据库操作Mapper
* @createDate 2026-03-17 15:30:50
* @Entity com.point.domain.PointsGoods
*/
public interface PointsGoodsMapper extends BaseMapper<PointsGoods> {

    @Update("update points_goods set stock = stock - 1, exchange_count = exchange_count + 1 where id = #{id} and stock > 0")
    void updateStockAndExchangeCountById(Long id);
}




