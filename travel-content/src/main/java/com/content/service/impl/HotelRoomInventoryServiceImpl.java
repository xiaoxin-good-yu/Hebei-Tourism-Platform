package com.content.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.content.domain.po.HotelRoomInventory;
import com.content.mapper.HotelRoomInventoryMapper;
import com.content.service.HotelRoomInventoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
* @author 86151
* @description 针对表【hotel_room_inventory】的数据库操作Service实现
* @createDate 2026-01-22 18:03:07
*/
@Service
public class HotelRoomInventoryServiceImpl extends ServiceImpl<HotelRoomInventoryMapper, HotelRoomInventory>
    implements HotelRoomInventoryService{

    @Override
    public void deleteExpired(LocalDate date) {
        baseMapper.deleteExpired(date);
    }
}




