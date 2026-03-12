package com.common.constants;

public interface PointsRecordConstants {

    interface PointsRecordType {
        Integer POINTS_RECORD_TYPE_SIGN = 1;                 // 签到
        Integer POINTS_RECORD_TYPE_TASK = 2;                 // 签到任务
        Integer POINTS_RECORD_TYPE_LOTTERY_CONSUME = 3;      // 抽奖消耗
        Integer POINTS_RECORD_TYPE_LOTTERY_WIN = 4;          // 抽奖获得
        Integer POINTS_RECORD_TYPE_REDEEM_GOODS = 5;         // 兑换商品
        Integer POINTS_RECORD_TYPE_PAYMENT_DISCOUNT = 6;     // 支付抵扣
        Integer POINTS_RECORD_TYPE_BROWSE_ATTRACTIONS = 7;   // 浏览热门景点任务
        Integer POINTS_RECORD_TYPE_COMPLETE_PROFILE = 8;     // 完善个人信息任务
        Integer POINTS_RECORD_TYPE_SHARE_ACTIVITY = 9;       // 分享活动任务
    }
}