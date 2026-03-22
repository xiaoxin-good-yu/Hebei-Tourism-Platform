package com.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.admin.domain.po.Hotel;
import com.admin.service.HotelService;
import com.admin.mapper.HotelMapper;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service实现
* @createDate 2026-03-22 21:04:08
*/
@Service
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel>
    implements HotelService{

}




