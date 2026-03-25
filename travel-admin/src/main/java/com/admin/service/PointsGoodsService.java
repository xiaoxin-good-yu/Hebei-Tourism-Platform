package com.admin.service;

import com.admin.domain.dto.GoodsChangeDTO;
import com.admin.domain.dto.GoodsDTO;
import com.admin.domain.po.PointsGoods;
import com.admin.domain.vo.GoodsPageVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 86151
* @description 针对表【points_goods(积分商城商品表)】的数据库操作Service
* @createDate 2026-03-22 21:04:56
*/
public interface PointsGoodsService extends IService<PointsGoods> {

    GoodsPageVO queryGoods(GoodsDTO dto);

    void updateGoods(GoodsChangeDTO dto);

    void addGoods(GoodsChangeDTO dto);

    GoodsChangeDTO GoodsDetailQuery(Long id);

    void removeGoods(Long id);
}
