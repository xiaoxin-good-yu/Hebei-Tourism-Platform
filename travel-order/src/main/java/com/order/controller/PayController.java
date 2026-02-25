package com.order.controller;

import com.common.domain.R;
import com.order.domain.po.TbOrder;
import com.order.service.TbOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/travel/pay")
public class PayController {

    @Autowired
    private TbOrderService orderService;

    /**
     * 发起支付
     * @param orderId 订单ID
     * @param payType 支付方式：1-微信 2-支付宝
     * @return 支付跳转链接
     */
    @GetMapping("/{orderId}")
    public R<String> pay(@PathVariable String orderId, @RequestParam Integer payType) {
        TbOrder order = orderService.getById(Long.parseLong(orderId));
        if (order == null) {
            return R.error("订单不存在");
        }
        if (order.getStatus() != 1) { // 1-待支付
            return R.error("订单状态异常或已支付");
        }
        
        // 直接跳转到模拟支付页面
        // 实际开发中这里应该是生成支付宝/微信的支付参数
        // 但根据需求，目前统一使用模拟支付页面，并支持积分抵扣
        String frontendBaseUrl = "http://localhost:5173"; // 前端地址
        String mockPayUrl = frontendBaseUrl + "/api/travel/mock/pay/page?orderId=" + order.getId() + 
                           "&amount=" + order.getTotalFee() + 
                           "&payType=" + payType;
        
        // 无论是微信还是支付宝，都直接返回跳转链接
        // 实际开发中支付宝返回的是HTML表单，微信返回的是URL
        // 这里为了统一模拟逻辑，全部返回URL给前端直接跳转
        return R.ok(mockPayUrl);
    }
}
