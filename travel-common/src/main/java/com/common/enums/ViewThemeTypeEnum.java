package com.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ViewThemeTypeEnum {

    SCENIC_SPOT_PARK_SQUARE(1, "公园乐园"),
    ZOO_BOTANICAL_GARDEN(2,"动植物园"),
    SCENIC_SPOT(3,"风景名胜"),
    BEACH(4,"海滩"),
    SKI_RESORT(5,"滑雪场"),
    EXHIBITION_HALL(6,"展览馆");

    @EnumValue
    int value;
    String desc;

    ViewThemeTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
