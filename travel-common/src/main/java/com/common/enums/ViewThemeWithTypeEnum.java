package com.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.common.constants.ErrorInfo;
import com.common.exceptions.BadRequestException;
import lombok.Getter;

@Getter
public enum ViewThemeWithTypeEnum{

    SCENIC_SPOT_PARK_SQUARE(1, "110100,110101,110105,080501,110104"),
    ZOO_BOTANICAL_GARDEN(2,"110102,110103"),
    SCENIC_SPOT(3,"110201,110202,110204,110205,110206,110207,110209,110210,110000,110200,110203"),
    BEACH(4,"110208"),
    SKI_RESORT(5,"080106"),
    EXHIBITION_HALL(6,"140100,140200,140400,140600");

    @EnumValue
    int value;
    String desc;

    ViewThemeWithTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ViewThemeWithTypeEnum of(int value) {
        for (ViewThemeWithTypeEnum type : ViewThemeWithTypeEnum.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new BadRequestException(ErrorInfo.Msg.INVALID_THEME_TYPE);
    }
}
