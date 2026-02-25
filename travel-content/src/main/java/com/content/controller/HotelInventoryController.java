package com.content.controller;

import com.common.domain.R;
import com.common.domain.dto.DeductStockDTO;
import com.content.service.HotelRoomInventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/travel/hotel/inventory")
@RequiredArgsConstructor
public class HotelInventoryController {

    private final HotelRoomInventoryService inventoryService;

    @PostMapping("/deduct")
    public R<Void> deductStock(@RequestBody List<DeductStockDTO> list) {
        inventoryService.deductStock(list);
        return R.ok();
    }
}
