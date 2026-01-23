package com.travel.service;

import com.common.domain.dto.PageDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pojo.domain.Hotel;
import com.pojo.vo.HotelDetailVO;
import com.pojo.vo.HotelListVO;

import java.util.List;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service
* @createDate 2026-01-21 12:11:21
*/
public interface HotelService extends IService<Hotel> {

    void saveOrUpdateByHotelId(List<Hotel> list);

    PageDTO<HotelListVO> hotelListQuery(String adCode, Integer pageNum, String currentLocation, String startHousingTime, String endHousingTime, Integer peopleNum, String name, Integer minPrice, Integer maxPrice, Integer characteristic, String typeCode, Integer brand, Integer sortType);

    HotelDetailVO hotelDetailQuery(String hotelId);
}
