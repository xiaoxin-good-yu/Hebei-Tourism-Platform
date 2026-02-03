package com.content.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.content.domain.po.HotelRoomInventory;
import com.content.domain.po.HotelRoomInventoryHistory;

import java.util.List;

/**
* @author 86151
* @description 针对表【hotel_room_inventory_history】的数据库操作Service
* @createDate 2026-01-23 15:45:06
*/
public interface HotelRoomInventoryHistoryService extends IService<HotelRoomInventoryHistory> {

    void archive(List<HotelRoomInventory> expiredList);
}
