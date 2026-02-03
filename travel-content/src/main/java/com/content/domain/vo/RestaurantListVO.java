package com.content.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RestaurantListVO {

    private String restaurantId;

    private String name;

    private String cityName;

    private String adName;

    private String address;

    private String openTimeToday;

    private String openTimeWeek;

    private String tel;

    private String rating;

    private BigDecimal cost;

    private String imageUrl;

    private String tag;

    private Long distance;

}
