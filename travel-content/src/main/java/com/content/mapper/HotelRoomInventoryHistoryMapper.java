package com.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.content.domain.po.HotelRoomInventoryHistory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 86151
* @description 针对表【hotel_room_inventory_history】的数据库操作Mapper
* @createDate 2026-01-23 15:45:06
* @Entity com.content.domain.po.HotelRoomInventoryHistory
*/
public interface HotelRoomInventoryHistoryMapper extends BaseMapper<HotelRoomInventoryHistory> {

    void archive(@Param("expiredList") List<HotelRoomInventoryHistory> expiredList);
}




