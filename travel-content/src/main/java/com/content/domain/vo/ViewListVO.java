package com.content.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ViewListVO {

    private String id;

    private String name;

    // 经纬度，如 "116.397728,39.90923"
    private String location;

    // 城市名称
    private String cityName;

    // 区县名称
    private String adName;

    // 今日营业时间
    private String openTimeToday;

    // 周营业时间
    private String openTimeWeek;

    // poi 评分，目前仅在餐饮、酒店、景点、影院类 POI 下返回
    private String rating;

    // poi 人均消费，目前仅在餐饮、酒店、景点、影院类 POI 下返回
    private String cost;

    // 图片标题
    private String title;

    // 图片URL
    private String url;

    // 距离
    private Long distance;

}
