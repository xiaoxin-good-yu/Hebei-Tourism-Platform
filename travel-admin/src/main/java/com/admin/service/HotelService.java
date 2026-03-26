package com.admin.service;

import com.admin.domain.dto.HotelChangeDTO;
import com.admin.domain.dto.HotelDTO;
import com.admin.domain.po.Hotel;
import com.admin.domain.vo.HotelDetailVO;
import com.admin.domain.vo.HotelPageVO;
import com.admin.domain.vo.TopVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service
* @createDate 2026-03-22 21:04:08
*/
public interface HotelService extends IService<Hotel> {

    List<TopVO> queryHotHotelTop();

    HotelPageVO queryHotelList(HotelDTO dto);

    HotelDetailVO queryHotelDetail(Integer id);

    void updateHotel(HotelChangeDTO dto);

    void addHotel(HotelChangeDTO dto);

    void deleteHotel(Integer id);
}
