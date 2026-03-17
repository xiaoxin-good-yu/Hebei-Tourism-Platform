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

    interface PointsGoodsType {
        Integer POINTS_GOODS_TYPE_ALL = 0;                   // 所有
        Integer POINTS_GOODS_TYPE_COUPON = 1;                // 优惠券
        Integer POINTS_GOODS_TYPE_REAL_GOODS = 2;            // 实物
        Integer POINTS_GOODS_TYPE_VIRTUAL = 3;               // 虚拟
    }

    interface PointsExchangeStatus {
        public static final int PENDING_SHIPMENT = 0;       // 待发货
        public static final int SHIPPED = 1;                // 已发货
        public static final int COMPLETED = 2;              // 已兑换
        public static final int CANCELLED = 3;              // 已取消
    }

    interface LotteryPrizeConstants {
        public static final int PRIZE_TRAVEL_FUND = 1;      //"1000元旅行基金"
        public static final int PRIZE_VOUCHER_50 = 2;       //"50元无门槛代金券"
        public static final int PRIZE_POINTS_1000 = 3;      //"1000 积分"
        public static final int PRIZE_POINTS_200 = 4;       //"200 积分"
        public static final int PRIZE_POINTS_50 = 5;        //"50 积分"
        public static final int PRIZE_THANKS = 6;           //"谢谢参与"
    }
}