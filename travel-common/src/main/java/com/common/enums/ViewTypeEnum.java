package com.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum ViewTypeEnum{

    PARK_SQUARE("110100", "公园广场"),
    PARK("110101","公园"),
    ZOO("110102","动物园"),
    BOTANICAL_GARDEN("110103","植物园"),
    AQUARIUM("110104","水族馆"),
    CITY_SQUARE("110105","城市广场"),
    WORLD_HERITAGE("110201","世界遗产"),
    NATIONAL_SCENIC_SPOT("110202","国家级景点"),
    PROVINCIAL_SCENIC_SPOT("110203","省级景点"),
    MEMORIAL_HALL("110204","纪念馆"),
    TEMPLE_TAOIST_TEMPLE("110205","寺庙道观"),
    CHURCH("110206","教堂"),
    MOSQUE("110207","回教寺"),
    BEACH("110208","海滩"),
    VIEWPOINT("110209","观景点"),
    RED_SCENIC_AREA("110210","红色景区"),
    AMUSEMENT_PARK("080501","游乐场");

    @EnumValue
    String value;
    String desc;

    ViewTypeEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
