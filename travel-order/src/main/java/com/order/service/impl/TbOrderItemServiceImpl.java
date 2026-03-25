package com.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.order.domain.po.TbOrderItem;
import com.order.mapper.TbOrderItemMapper;
import com.order.service.TbOrderItemService;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【tb_order_item(订单明细表)】的数据库操作Service实现
* @createDate 2026-02-24 17:31:27
*/
@Service
public class TbOrderItemServiceImpl extends ServiceImpl<TbOrderItemMapper, TbOrderItem>
    implements TbOrderItemService{

}




