package com.common.enums;

import lombok.Getter;

@Getter
public enum PointsRecordTypeEnum {
    SIGN(1, "签到"),
    TASK(2, "签到任务"),
    LOTTERY_CONSUME(3, "抽奖消耗"),
    LOTTERY_WIN(4, "抽奖获得"),
    REDEEM_GOODS(5, "兑换商品"),
    PAYMENT_DISCOUNT(6, "支付抵扣"),
    BROWSE_ATTRACTIONS(7, "浏览热门景点任务"),
    COMPLETE_PROFILE(8, "完善个人信息任务"),
    SHARE_ACTIVITY(9, "分享活动任务");

    private final int code;
    private final String description;

    PointsRecordTypeEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    // 可选：根据 code 获取对应的 enum（用于反序列化或数据库映射）
    public static PointsRecordTypeEnum fromCode(int code) {
        for (PointsRecordTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid PointsRecordType code: " + code);
    }
}