package com.admin.mapper;

import com.admin.domain.po.Hotel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Mapper
* @createDate 2026-03-22 21:04:08
* @Entity com.admin.domain.po.Hotel
*/
public interface HotelMapper extends BaseMapper<Hotel> {

    @Insert("INSERT INTO hotel (hotel_id, name, location, city_name, ad_name, address, brand, characteristic, opentime_week, typeCode, image_url, description, min_price, create_time, update_time, location_point) " +
            "VALUES (#{hotel.hotelId}, #{hotel.name}, #{hotel.location}, #{hotel.cityName}, #{hotel.adName}, #{hotel.address}, #{hotel.brand}, #{hotel.characteristic}, #{hotel.opentimeWeek}, #{hotel.typecode}, #{hotel.imageUrl}, #{hotel.description}, #{hotel.minPrice}, #{hotel.createTime}, #{hotel.updateTime}, ST_PointFromText(#{pointStr}))")
    void insertWithPoint(@Param("hotel") Hotel hotel, @Param("pointStr") String pointStr);
}




