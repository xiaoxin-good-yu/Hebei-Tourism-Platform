package com.content.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.content.domain.po.HotelRoomInventory;

import java.time.LocalDate;

/**
* @author 86151
* @description 针对表【hotel_room_inventory】的数据库操作Service
* @createDate 2026-01-22 18:03:07
*/
import com.common.domain.dto.DeductStockDTO;
import java.util.List;

public interface HotelRoomInventoryService extends IService<HotelRoomInventory> {

    void deleteExpired(LocalDate date);

    void deductStock(List<DeductStockDTO> list);
}
