package com.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum ViewSortTypeEnum {

    COMPREHENSIVE_SORT(1, "综合排序"),
    HIGHEST_RATING(2,"评分最高"),
    LOWEST_PRICE(3,"价格最低"),
    NEAREST_DISTANCE(4,"距离最近");

    @EnumValue
    int value;
    String desc;

    ViewSortTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
