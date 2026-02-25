package com.order.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.domain.dto.DeductStockDTO;
import com.common.utils.CollUtils;
import com.common.utils.UserContext;
import com.order.client.ContentClient;
import com.order.domain.dto.OrderCreateDTO;
import com.order.domain.po.TbOrder;
import com.order.domain.po.TbOrderItem;
import com.order.domain.po.TbPayLog;
import com.order.mapper.TbOrderMapper;
import com.order.service.TbOrderItemService;
import com.order.service.TbOrderService;
import com.order.service.TbPayLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TbOrderServiceImpl extends ServiceImpl<TbOrderMapper, TbOrder> implements TbOrderService {

    @Autowired
    private ContentClient contentClient;

    @Autowired
    private TbOrderItemService orderItemService;

    @Autowired
    private TbPayLogService payLogService;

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

        // TODO: 发送延时消息到 MQ，10分钟未支付自动取消订单 (这里作为面试亮点可以提到)
        
        return orderId;
    }
}
