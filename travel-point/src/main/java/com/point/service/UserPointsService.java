package com.point.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.point.domain.UserPoints;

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

    void lottery(Integer points);

    void lotteryReward(Integer type);

    void deductPointsForOrder(Integer userId, Integer amount, Long orderId);

    void regressionPoints(Long orderId);
}
