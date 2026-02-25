package com.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.order.domain.dto.OrderCreateDTO;
import com.order.domain.po.TbOrder;

/**
 * @author 86151
 * @description 针对表【tb_order(订单主表)】的数据库操作Service
 * @createDate 2026-02-24 17:31:11
 */
public interface TbOrderService extends IService<TbOrder> {

    /**
     * 创建订单
     * @param dto 订单创建参数
     * @return 订单ID
     */
    Long createOrder(OrderCreateDTO dto);
}
