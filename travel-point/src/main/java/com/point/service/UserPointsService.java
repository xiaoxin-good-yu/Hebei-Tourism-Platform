package com.point.service;

import com.point.domain.UserPoints;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 86151
* @description 针对表【user_points(用户积分核心表)】的数据库操作Service
* @createDate 2026-03-03 14:50:58
*/
public interface UserPointsService extends IService<UserPoints> {

    void sign();

    Boolean isSign();

    Integer signDays();

    Integer getUserPoints(Integer userId);

    Boolean checkTask(Integer userId);

    Integer checkHotView();

    void claimHotViewReward();

    void claimSignReward();

    void claimUserInfoReward();

    Boolean checkSignReward();

    Boolean checkHotViewReward();

    Boolean checkUserInfoReward();
}
