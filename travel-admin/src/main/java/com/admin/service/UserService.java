package com.admin.service;

import com.admin.domain.po.User;
import com.admin.domain.vo.TotalUserVO;
import com.admin.domain.vo.TotalVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;
import java.util.Map;

/**
* @author 86151
* @description 针对表【user】的数据库操作Service
* @createDate 2026-03-22 21:03:39
*/
public interface UserService extends IService<User> {

    TotalUserVO queryTotalUser();

    TotalVO queryTotalViewCount();

    TotalVO queryTotalHotelCount();

    Map<LocalDate, Long> queryUserGrowthTrend();
}
