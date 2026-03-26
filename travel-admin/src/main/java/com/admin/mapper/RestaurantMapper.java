package com.admin.mapper;

import com.admin.domain.po.Restaurant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/**
* @author 86151
* @description 针对表【restaurant(饭店表)】的数据库操作Mapper
* @createDate 2026-03-26 17:58:21
* @Entity com.admin.domain.po.Restaurant
*/
public interface RestaurantMapper extends BaseMapper<Restaurant> {

    @Insert("insert into restaurant(restaurant_id, name, location, city_name, ad_name, address, open_time_week, tel, cost, image_url, type_code, category, tag, create_time, update_time, location_point) " +
            "values (#{restaurant.restaurantId}, #{restaurant.name}, #{restaurant.location}, #{restaurant.cityName}, #{restaurant.adName}, #{restaurant.address}, #{restaurant.openTimeWeek}, #{restaurant.tel}," +
            "#{restaurant.cost}, #{restaurant.imageUrl}, #{restaurant.typeCode}, #{restaurant.category}, #{restaurant.tag}, #{restaurant.createTime}, #{restaurant.updateTime}, ST_PointFromText(#{pointStr}))")
    void insertWithPoint(@Param("restaurant") Restaurant restaurant, @Param("pointStr") String pointStr);
}




