package com.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.content.domain.po.Restaurant;
import com.content.domain.vo.RestaurantVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 86151
* @description 针对表【restaurant(饭店表)】的数据库操作Mapper
* @createDate 2026-02-02 17:40:20
* @Entity com.content.domain.po.Restaurant
*/
public interface RestaurantMapper extends BaseMapper<Restaurant> {

    void insertOrUpdateBatch(@Param("list") List<Restaurant> list);

    int getRestaurantCountWithCityName(@Param("name") String name, @Param("cityName") String cityName, @Param("type") Integer type, @Param("typeList") List<String> typeList);

    List<RestaurantVO> getRestaurantListWithCityName(@Param("name") String name, @Param("cityName") String cityName, @Param("fromIndex") int fromIndex,
                                                     @Param("pageSize") int pageSize, @Param("userLat") Double userLat, @Param("userLng") Double userLng, @Param("type") Integer type, @Param("typeList") List<String> typeList);

    int getRestaurantCountWithAdName(@Param("name") String name, @Param("adName") String adName, @Param("type") Integer type, @Param("typeList") List<String> typeList);

    List<RestaurantVO> getRestaurantListWithAdName(@Param("name") String name, @Param("adName") String adName, @Param("fromIndex") int fromIndex,
                                                   @Param("pageSize") int pageSize, @Param("userLat") Double userLat, @Param("userLng") Double userLng, @Param("type") Integer type, @Param("typeList") List<String> typeList);

}




