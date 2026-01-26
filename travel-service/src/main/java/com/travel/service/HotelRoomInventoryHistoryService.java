package com.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pojo.domain.HotelRoomInventory;
import com.pojo.domain.HotelRoomInventoryHistory;

import java.util.List;

/**
* @author 86151
* @description 针对表【hotel_room_inventory_history】的数据库操作Service
* @createDate 2026-01-23 15:45:06
*/
public interface HotelRoomInventoryHistoryService extends IService<HotelRoomInventoryHistory> {

    void archive(List<HotelRoomInventory> expiredList);
}
