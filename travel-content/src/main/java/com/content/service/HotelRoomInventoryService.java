package com.content.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.domain.dto.DeductStockDTO;
import com.content.domain.po.HotelRoomInventory;

import java.time.LocalDate;
import java.util.List;

public interface HotelRoomInventoryService extends IService<HotelRoomInventory> {

    void deleteExpired(LocalDate date);

    void deductStock(List<DeductStockDTO> list);
}
