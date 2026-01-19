package com.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.common.constants.ErrorInfo;
import com.common.exceptions.BadRequestException;
import lombok.Getter;

@Getter
public enum ViewDistanceTypeEnum {

    RADIUS_UNLIMITED(1, "不限"),
    RADIUS_5KM(2,"5000"),
    RADIUS_10KM(3,"10000"),
    RADIUS_20KM(4,"20000"),
    RADIUS_50KM(5,"50000"),
    RADIUS_100KM(6,"100000"),
    RADIUS_200KM(7,"200000"),
    RADIUS_500KM(8,"500000");

    @EnumValue
    int value;
    String desc;

    ViewDistanceTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ViewDistanceTypeEnum of(int value) {
        for (ViewDistanceTypeEnum type : ViewDistanceTypeEnum.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new BadRequestException(ErrorInfo.Msg.INVALID_DISTANCE_TYPE);
    }
}
