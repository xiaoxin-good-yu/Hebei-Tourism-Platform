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
import com.common.domain.dto.DeductStockDTO;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class HotelRoomInventoryServiceImpl extends ServiceImpl<HotelRoomInventoryMapper, HotelRoomInventory>
    implements HotelRoomInventoryService{

    @Override
    public void deleteExpired(LocalDate date) {
        baseMapper.deleteExpired(date);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(List<DeductStockDTO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (DeductStockDTO dto : list) {
            // 使用SQL更新保证原子性: UPDATE hotel_room_inventory SET stock = stock - ? WHERE room_type_id = ? AND date = ? AND stock >= ?
            // 这里使用 Mybatis-Plus 的 updateWrapper
            boolean success = this.lambdaUpdate()
                    .eq(HotelRoomInventory::getRoomTypeId, dto.getRoomTypeId())
                    .eq(HotelRoomInventory::getDate, dto.getDate())
                    .ge(HotelRoomInventory::getStock, dto.getCount())
                    .setSql("stock = stock - " + dto.getCount())
                    .update();
            if (!success) {
                throw new RuntimeException("库存不足或日期无效: RoomTypeId=" + dto.getRoomTypeId() + ", Date=" + dto.getDate());
            }
        }
    }
}




