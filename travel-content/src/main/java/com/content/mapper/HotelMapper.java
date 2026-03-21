package com.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.content.domain.po.Hotel;
import com.content.domain.vo.HotelVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Mapper
* @createDate 2026-01-26 11:44:00
* @Entity com.content.domain.po.Hotel
*/
public interface HotelMapper extends BaseMapper<Hotel> {

    List<HotelVO> getHotelListWithCityName(@Param("cityName") String cityName, @Param("startHousingTime") LocalDate startHousingTime, @Param("endHousingTime") LocalDate endHousingTime,
                                           @Param("name") String name, @Param("minPrice") Integer minPrice, @Param("maxPrice") Integer maxPrice, @Param("peopleNum") Integer peopleNum,
                                           @Param("typeCodeList") List<String> typeCodeList, @Param("brandList") List<Integer> brandList,
                                           @Param("offset") Integer offset, @Param("pageSize") Integer pageSize,
                                           @Param("userLng") Double userLng, @Param("userLat") Double userLat, @Param("sortType") Integer sortType);

    List<HotelVO> getHotelListWithAdName(@Param("adName") String adName, @Param("startHousingTime") LocalDate startHousingTime, @Param("endHousingTime") LocalDate endHousingTime,
                               @Param("name") String name, @Param("minPrice") Integer minPrice, @Param("maxPrice") Integer maxPrice, @Param("peopleNum") Integer peopleNum,
                               @Param("typeCodeList") List<String> typeCodeList, @Param("brandList") List<Integer> brandList,
                               @Param("offset") Integer offset, @Param("pageSize") Integer pageSize,
                               @Param("userLng") Double userLng, @Param("userLat") Double userLat, @Param("sortType") Integer sortType);

    int getHotelListCountWithAdName(@Param("adName") String adName, @Param("startHousingTime") LocalDate startHousingTime, @Param("endHousingTime") LocalDate endHousingTime,
                                    @Param("name") String name, @Param("minPrice") Integer minPrice, @Param("maxPrice") Integer maxPrice, @Param("peopleNum") Integer peopleNum,
                                    @Param("typeCodeList") List<String> typeCodeList, @Param("brandList") List<Integer> brandList);

    int getHotelListCountWithCityName(@Param("cityName") String cityName, @Param("startHousingTime") LocalDate startHousingTime, @Param("endHousingTime") LocalDate endHousingTime,
                                      @Param("name") String name, @Param("minPrice") Integer minPrice, @Param("maxPrice") Integer maxPrice, @Param("peopleNum") Integer peopleNum,
                                      @Param("typeCodeList") List<String> typeCodeList, @Param("brandList") List<Integer> brandList);

    void saveOrUpdateByHotelId(@Param("list") List<Hotel> list);
}




