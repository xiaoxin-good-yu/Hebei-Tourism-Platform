package com.order.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.order.domain.dto.OrderCreateDTO;
import com.order.domain.vo.OrderDetailVO;
import com.order.domain.vo.OrderVO;
import com.order.service.TbOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/travel/order")
public class OrderController {

    @Autowired
    private TbOrderService orderService;

    @PostMapping("/create")
    public R<String> create(@RequestBody OrderCreateDTO dto) {
        return R.ok(String.valueOf(orderService.createOrder(dto)));
    }

    @GetMapping("/list")
    public R<PageDTO<OrderVO>> getOrderList(@RequestParam("pageNum") Integer pageNum,
                                            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                            @RequestParam("orderStatus") Integer orderStatus) {
        return R.ok(orderService.getOrderList(pageNum, pageSize, orderStatus));
    }

    @GetMapping("/detail/{orderId}")
    public R<OrderDetailVO> getOrderDetail(@PathVariable Long orderId) {
        return R.ok(orderService.getOrderDetail(orderId));
    }

    @DeleteMapping("/delete/{orderId}")
    public R<Void> delete(@PathVariable Long orderId) {
        return R.ok(orderService.deleteByOrderId(orderId));
    }

    @PostMapping("/cancel")
    public R<Void> cancel(@RequestParam("orderId") Long orderId) {
        return R.ok(orderService.cancel(orderId));
    }

    @PostMapping("/refund")
    public R<Void> refund(@RequestParam("orderId") Long orderId) {
        return R.ok(orderService.refund(orderId));
    }

}
