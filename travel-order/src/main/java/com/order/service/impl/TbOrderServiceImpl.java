package com.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.MqConstants;
import com.common.constants.OrderConstants;
import com.common.domain.dto.DeductStockDTO;
import com.common.domain.dto.PageDTO;
import com.common.exceptions.BadRequestException;
import com.common.utils.CollUtils;
import com.common.utils.UserContext;
import com.order.client.ContentClient;
import com.order.client.PointClient;
import com.order.domain.dto.OrderCreateDTO;
import com.order.domain.po.TbOrder;
import com.order.domain.po.TbOrderItem;
import com.order.domain.po.TbPayLog;
import com.order.domain.vo.OrderDetailVO;
import com.order.domain.vo.OrderVO;
import com.order.mapper.TbOrderMapper;
import com.order.service.TbOrderItemService;
import com.order.service.TbOrderService;
import com.order.service.TbPayLogService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TbOrderServiceImpl extends ServiceImpl<TbOrderMapper, TbOrder> implements TbOrderService {

    @Autowired
    private ContentClient contentClient;

    @Autowired
    private TbOrderItemService orderItemService;

    @Autowired
    private TbPayLogService payLogService;

    @Autowired
    private PointClient pointClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(OrderCreateDTO dto) {
        // 1. 生成订单ID
        long orderId = IdWorker.getId();

        // 2. 扣减库存 (数据库)
        // 策略：如果是酒店(type=2)，则需要扣减库存；如果是景点(type=1)，不需要扣减
        Map<String, Long> roomTypeMapping = new HashMap<>();
        if (dto.getType() == 2) {
            // 酒店库存扣减逻辑
            // 每一个 Item 是一个房间
            // 每一个房间都需要扣减 [入住日期, 离店日期) 这段时间内的每一天的库存
            List<DeductStockDTO> deductList = new ArrayList<>();
            
            long days = ChronoUnit.DAYS.between(dto.getUseStartTime().toLocalDate(), dto.getUseEndTime().toLocalDate());
            if (days <= 0) {
                throw new RuntimeException("入住时间不能大于或等于离店时间");
            }

            try {
                roomTypeMapping = contentClient.getRoomTypeMapping(dto.getTargetId());
            } catch (Exception e) {
                throw new RuntimeException("酒店暂无房型信息");
            }

            for (OrderCreateDTO.OrderItemDTO item : dto.getItems()) {
                // 对于每一间房，都需要扣减每一天的库存
                for (int i = 0; i < days; i++) {
                    DeductStockDTO deduct = new DeductStockDTO();
                    if (CollUtils.isNotEmpty(roomTypeMapping) && roomTypeMapping.containsKey(item.getSkuName())) {
                        deduct.setRoomTypeId(roomTypeMapping.get(item.getSkuName()));
                    }
                    deduct.setDate(dto.getUseStartTime().toLocalDate().plusDays(i));
                    deduct.setCount(1); // 每次扣1间
                    deductList.add(deduct);
                }
            }
            
            // 远程调用扣减库存接口
            try {
                // 使用 OpenFeign 调用
                contentClient.deductStock(deductList);
            } catch (Exception e) {
                log.error("库存扣减失败", e);
                throw new RuntimeException("库存扣减失败: " + e.getMessage());
            }
        }
        // 景点不需要扣减库存，直接跳过

        // 3. 保存订单主表
        TbOrder order = new TbOrder();
        order.setId(orderId);
        order.setUserId(UserContext.getUser());
        order.setType(dto.getType());
        order.setTargetId(dto.getTargetId());
        order.setTargetName(dto.getTargetName());
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setUseStartTime(dto.getUseStartTime());
        order.setUseEndTime(dto.getUseEndTime());
        order.setTotalNum(dto.getItems().size());
        order.setPayType(dto.getPayType());
        
        // 计算总价
        BigDecimal totalFee = dto.getItems().stream()
                .map(OrderCreateDTO.OrderItemDTO::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalFee(totalFee);
        
        order.setStatus(1); // 待支付
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        this.save(order);

        // 4. 保存订单明细表
        Map<String, Long> finalRoomTypeMapping = roomTypeMapping;
        List<TbOrderItem> items = dto.getItems().stream().map(item -> {
            TbOrderItem tbItem = new TbOrderItem();
            tbItem.setOrderId(orderId);
            if (CollUtils.isNotEmpty(finalRoomTypeMapping) && finalRoomTypeMapping.containsKey(item.getSkuName())) {
                tbItem.setSkuId(finalRoomTypeMapping.get(item.getSkuName()));
            }
            tbItem.setSkuName(item.getSkuName());
            tbItem.setPrice(item.getPrice());
            tbItem.setVisitorName(item.getVisitorName());
            tbItem.setVisitorIdCard(item.getVisitorIdCard());
            return tbItem;
        }).collect(Collectors.toList());
        orderItemService.saveBatch(items);

        // 5. 创建支付日志 (初始状态)
        TbPayLog payLog = new TbPayLog();
        payLog.setOrderId(orderId);
        payLog.setPayAmount(totalFee);
        payLog.setTradeState(0); // 未支付
        payLog.setPayTime(LocalDateTime.now());
        payLogService.save(payLog);

        // 发送延时消息到 MQ，10分钟后如果未支付，自动取消订单
        // 消息内容为 orderId，必须转换为 String 类型发送，避免反序列化时 Long 精度丢失或类型推断错误
        rabbitTemplate.convertAndSend(
                MqConstants.Exchange.ORDER_DELAY_EXCHANGE,
                MqConstants.Key.ORDER_CANCEL_KEY,
                String.valueOf(orderId),
                message -> {
                    // 设置消息延迟时间，单位：毫秒。10分钟 = 10 * 60 * 1000 = 600000 毫秒
                    message.getMessageProperties().setDelay(600000);
                    return message;
                }
        );

        return orderId;
    }

    @Override
    public PageDTO<OrderVO> getOrderList(Integer pageNum, Integer pageSize, Integer orderStatus) {
        if (pageNum == null || orderStatus == null) {
            throw new BadRequestException("参数不能为空");
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }

        // 构建查询条件
        LambdaQueryWrapper<TbOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TbOrder::getUserId, UserContext.getUser())
                    .orderByDesc(TbOrder::getCreateTime); // 通常按创建时间倒序

        // 根据状态筛选
        if (Objects.equals(orderStatus, OrderConstants.ParamOrderStatus.ORDER_STATUS_PENDING_PAYMENT)) {
            queryWrapper.eq(TbOrder::getStatus, OrderConstants.OrderStatus.ORDER_STATUS_PENDING_PAYMENT);
        } else if (Objects.equals(orderStatus, OrderConstants.ParamOrderStatus.ORDER_STATUS_PENDING_USE)) {
            queryWrapper.eq(TbOrder::getStatus, OrderConstants.OrderStatus.ORDER_STATUS_PAID);
        } else if (Objects.equals(orderStatus, OrderConstants.ParamOrderStatus.ORDER_STATUS_COMPLETED)) {
            queryWrapper.eq(TbOrder::getStatus, OrderConstants.OrderStatus.ORDER_STATUS_COMPLETED);
        } else if (Objects.equals(orderStatus, OrderConstants.ParamOrderStatus.ORDER_STATUS_CANCELED)) {
            queryWrapper.in(TbOrder::getStatus, OrderConstants.OrderStatus.ORDER_STATUS_CANCELED, OrderConstants.OrderStatus.ORDER_STATUS_REFUNDED);
        }
        // 如果是 ORDER_STATUS_ALL，则不需要额外添加 status 条件

        // 分页查询
        Page<TbOrder> page = this.page(new Page<>(pageNum, pageSize), queryWrapper);
        List<TbOrder> orderList = page.getRecords();

        if (CollUtils.isEmpty(orderList)) {
            return PageDTO.empty(new Page<>());
        }

        // 批量获取图片信息
        Set<String> targetIdSet = orderList.stream()
                .map(TbOrder::getTargetId)
                .collect(Collectors.toSet());

        Map<String, String> viewImageUrlMap = new HashMap<>();
        Map<String, String> hotelImageUrlMap = new HashMap<>();

        try {
            if (CollUtils.isNotEmpty(targetIdSet)) {
                // 这里的异常不应阻断主流程，记录日志即可
                try {
                    viewImageUrlMap = contentClient.getImageByViewIdSet(targetIdSet);
                } catch (Exception e) {
                    log.error("远程获取景点图片失败: {}", e);
                }
                
                try {
                    hotelImageUrlMap = contentClient.getImageByHotelIdSet(targetIdSet);
                } catch (Exception e) {
                    log.error("远程获取酒店图片失败: {}", e);
                }
            }
        } catch (Exception e) {
            log.error("构建图片映射失败", e);
        }

        List<OrderVO> orderVOList = new ArrayList<>();
        for (TbOrder tbOrder : orderList) {
            OrderVO orderVO = new OrderVO();
            orderVO.setOrderId(tbOrder.getId());
            orderVO.setType(tbOrder.getType());
            orderVO.setTargetName(tbOrder.getTargetName());
            orderVO.setContactName(tbOrder.getContactName());
            orderVO.setContactPhone(tbOrder.getContactPhone());
            orderVO.setUseStartTime(tbOrder.getUseStartTime());
            orderVO.setUseEndTime(tbOrder.getUseEndTime());
            orderVO.setTotalNum(tbOrder.getTotalNum());
            orderVO.setTotalFee(tbOrder.getTotalFee());
            orderVO.setStatus(tbOrder.getStatus());
            orderVO.setTargetId(tbOrder.getTargetId());
            orderVO.setCreateTime(tbOrder.getCreateTime());

            // 填充图片
            String imageUrl = null;
            if (CollUtils.isNotEmpty(viewImageUrlMap) && viewImageUrlMap.containsKey(tbOrder.getTargetId())) {
                imageUrl = viewImageUrlMap.get(tbOrder.getTargetId());
            } else if (CollUtils.isNotEmpty(hotelImageUrlMap) && hotelImageUrlMap.containsKey(tbOrder.getTargetId())) {
                imageUrl = hotelImageUrlMap.get(tbOrder.getTargetId());
            }
            
            // 处理多张图片的情况，取第一张
            if (imageUrl != null && imageUrl.contains(",")) {
                imageUrl = imageUrl.split(",")[0];
            }
            orderVO.setImageUrl(imageUrl);
            
            orderVOList.add(orderVO);
        }
        return PageDTO.of(page, orderVOList);
    }

    @Override
    public OrderDetailVO getOrderDetail(Long orderId) {
        if (orderId == null) {
            throw new BadRequestException("订单不存在");
        }

        TbOrder order = this.lambdaQuery()
                .eq(TbOrder::getId, orderId)
                .one();
        if (order == null) {
            throw new BadRequestException("订单不存在");
        }

        List<TbOrderItem> orderItemList = orderItemService.lambdaQuery()
                .eq(TbOrderItem::getOrderId, orderId)
                .list();
        if (CollUtils.isEmpty(orderItemList)) {
            throw new BadRequestException("订单不存在");
        }

        String targetId = order.getTargetId();
        Set<String> targetIdSet = new HashSet<>();
        targetIdSet.add(targetId);

        Map<String, String> viewImageUrlMap;
        try {
            viewImageUrlMap = contentClient.getImageByViewIdSet(targetIdSet);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<String, String> hotelImageUrlMap;
        try {
            hotelImageUrlMap = contentClient.getImageByHotelIdSet(targetIdSet);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        OrderDetailVO orderDetailVO = new OrderDetailVO();
        orderDetailVO.setOrderId(order.getId());
        orderDetailVO.setType(order.getType());
        orderDetailVO.setTargetId(targetId);
        orderDetailVO.setTargetName(order.getTargetName());
        orderDetailVO.setContactName(order.getContactName());
        orderDetailVO.setContactPhone(order.getContactPhone());
        orderDetailVO.setUseStartTime(order.getUseStartTime());
        orderDetailVO.setUseEndTime(order.getUseEndTime());
        orderDetailVO.setTotalNum(order.getTotalNum());
        orderDetailVO.setTotalFee(order.getTotalFee());
        orderDetailVO.setStatus(order.getStatus());
        orderDetailVO.setCreateTime(order.getCreateTime());
        orderDetailVO.setPayType(order.getPayType());
        orderDetailVO.setTradeNo(order.getTradeNo());
        orderDetailVO.setPayTime(order.getPayTime());

        if (CollUtils.isNotEmpty(viewImageUrlMap) && viewImageUrlMap.containsKey(targetId)) {
            orderDetailVO.setImageUrl(viewImageUrlMap.get(targetId));
        }
        if (CollUtils.isNotEmpty(hotelImageUrlMap) && hotelImageUrlMap.containsKey(targetId)) {
            orderDetailVO.setImageUrl(hotelImageUrlMap.get(targetId));
        }

        List<OrderDetailVO.OrderItemVO> orderItemVOList = new ArrayList<>();
        for (TbOrderItem tbOrderItem : orderItemList) {
            OrderDetailVO.OrderItemVO orderItemVO = new OrderDetailVO.OrderItemVO();
            orderItemVO.setOrderItemId(tbOrderItem.getId());
            orderItemVO.setSkuName(tbOrderItem.getSkuName());
            orderItemVO.setPrice(tbOrderItem.getPrice());
            orderItemVO.setVisitorName(tbOrderItem.getVisitorName());
            orderItemVO.setVisitorIdCard(tbOrderItem.getVisitorIdCard());
            orderItemVOList.add(orderItemVO);
        }
        orderDetailVO.setOrderItemVOList(orderItemVOList);
        return orderDetailVO;
    }

    @Override
    @Transactional
    public Void deleteByOrderId(Long orderId) {
        this.removeById(orderId);

        orderItemService.remove(new QueryWrapper<TbOrderItem>().eq("order_id", orderId));
        return null;
    }

    @Override
    public Void cancel(Long orderId) {
        // 恢复库存
        restoreInventory(orderId);

        // 更新订单状态
        this.lambdaUpdate()
                .eq(TbOrder::getId, orderId)
                .set(TbOrder::getStatus, OrderConstants.OrderStatus.ORDER_STATUS_CANCELED)
                .update();
        return null;
    }

    private void restoreInventory(Long orderId) {
        TbOrder order = this.lambdaQuery()
                .eq(TbOrder::getId, orderId)
                .one();
        if (order != null && Objects.equals(order.getType(), 2)) {
            String targetId = order.getTargetId();

            Map<String, Long> roomTypeMapping = new HashMap<>();
            try {
                roomTypeMapping = contentClient.getRoomTypeMapping(targetId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            LocalDateTime useStartTime = order.getUseStartTime();
            LocalDateTime useEndTime = order.getUseEndTime();
            long days = ChronoUnit.DAYS.between(useStartTime.toLocalDate(), useEndTime.toLocalDate());

            List<TbOrderItem> orderItemList = orderItemService.lambdaQuery()
                    .eq(TbOrderItem::getOrderId, orderId)
                    .list();

            List<DeductStockDTO> list = new ArrayList<>();
            for (TbOrderItem orderItem : orderItemList) {
                for (long day = 0; day < days; day++) {
                    DeductStockDTO deductStockDTO = new DeductStockDTO();
                    if (CollUtils.isNotEmpty(roomTypeMapping) && roomTypeMapping.containsKey(orderItem.getSkuName())) {
                        deductStockDTO.setRoomTypeId(roomTypeMapping.get(orderItem.getSkuName()));
                    }
                    deductStockDTO.setDate(useStartTime.toLocalDate().plusDays(day));
                    deductStockDTO.setCount(-1); // 每次恢复1间
                    list.add(deductStockDTO);
                }
            }

            if (CollUtils.isNotEmpty(list)) {
                try {
                    contentClient.deductStock(list);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    @Override
    public Void refund(Long orderId) {
        TbOrder order = this.lambdaQuery()
                .eq(TbOrder::getId, orderId)
                .one();
        if (order == null || !Objects.equals(order.getStatus(), OrderConstants.OrderStatus.ORDER_STATUS_PAID)) {
            throw new BadRequestException("订单不存在");
        }

        // 退款逻辑,由于模拟支付,暂不实现
        try {
            pointClient.regressionPoints(orderId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 恢复库存
        restoreInventory(orderId);
        // 更新订单状态
        this.lambdaUpdate()
                .eq(TbOrder::getId, orderId)
                .set(TbOrder::getStatus, OrderConstants.OrderStatus.ORDER_STATUS_REFUNDED)
                .update();
        return null;
    }
}
