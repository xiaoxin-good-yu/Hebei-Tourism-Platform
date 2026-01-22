package com.travel.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pojo.domain.CityCode;
import com.travel.mapper.CityCodeMapper;
import com.travel.service.CityCodeService;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【city_code(河北省城市区县编码表)】的数据库操作Service实现
* @createDate 2026-01-22 11:00:34
*/
@Service
public class CityCodeServiceImpl extends ServiceImpl<CityCodeMapper, CityCode>
    implements CityCodeService{

}




