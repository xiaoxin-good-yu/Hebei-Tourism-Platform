package com.order.controller;

import com.common.domain.R;
import com.order.domain.dto.OrderCreateDTO;
import com.order.service.TbOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/travel/order")
public class OrderController {

    @Autowired
    private TbOrderService orderService;

    @PostMapping("/create")
    public R<String> create(@RequestBody OrderCreateDTO dto) {
        return R.ok(String.valueOf(orderService.createOrder(dto)));
    }
}
