package com.content.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.content.domain.po.HotelRoomInventory;
import com.content.domain.po.HotelRoomInventoryHistory;
import com.content.mapper.HotelRoomInventoryHistoryMapper;
import com.content.service.HotelRoomInventoryHistoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author 86151
* @description 针对表【hotel_room_inventory_history】的数据库操作Service实现
* @createDate 2026-01-23 15:45:06
*/
@Service
public class HotelRoomInventoryHistoryServiceImpl extends ServiceImpl<HotelRoomInventoryHistoryMapper, HotelRoomInventoryHistory>
    implements HotelRoomInventoryHistoryService{

    @Override
    public void archive(List<HotelRoomInventory> expiredList) {

        List<HotelRoomInventoryHistory> historyList = new ArrayList<>();
        for (HotelRoomInventory hotelRoomInventory : expiredList) {
            HotelRoomInventoryHistory history = new HotelRoomInventoryHistory();
            history.setHotelId(hotelRoomInventory.getHotelId());
            history.setRoomTypeId(hotelRoomInventory.getRoomTypeId());
            history.setDate(hotelRoomInventory.getDate());
            history.setPrice(hotelRoomInventory.getPrice());
            history.setStock(hotelRoomInventory.getStock());
            history.setStatus(hotelRoomInventory.getStatus());
            historyList.add(history);

            if (historyList.size() >= 1000) {
                this.baseMapper.archive(historyList);
                historyList.clear();
            }
        }

        if (!historyList.isEmpty()) {
            this.baseMapper.archive(historyList);
        }

    }
}




