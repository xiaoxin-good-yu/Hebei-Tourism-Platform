package com.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.content.domain.po.HotelRoomInventory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
* @author 86151
* @description 针对表【hotel_room_inventory】的数据库操作Mapper
* @createDate 2026-01-22 18:03:07
* @Entity com.content.domain.po.HotelRoomInventory
*/
public interface HotelRoomInventoryMapper extends BaseMapper<HotelRoomInventory> {

    @Delete("DELETE FROM hotel_room_inventory WHERE date < #{date};")
    void deleteExpired(@Param("date") LocalDate date);
}




