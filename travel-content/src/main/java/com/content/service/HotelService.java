package com.content.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.domain.dto.PageDTO;
import com.content.domain.po.Hotel;
import com.content.domain.vo.HotelDetailVO;
import com.content.domain.vo.HotelListVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service
* @createDate 2026-01-26 11:44:00
*/
public interface HotelService extends IService<Hotel> {

    void saveOrUpdateByHotelId(List<Hotel> list);

    PageDTO<HotelListVO> hotelListQuery(String adCode, Integer pageNum, String currentLocation, LocalDate startHousingTime, LocalDate endHousingTime, Integer peopleNum, String name, Integer minPrice, Integer maxPrice, List<String> typeCodeList, List<Integer> brandList, Integer sortType);

    HotelDetailVO hotelDetailQuery(String hotelId);

    Map<String, Long> getRoomTypeMapping(String id);
}
