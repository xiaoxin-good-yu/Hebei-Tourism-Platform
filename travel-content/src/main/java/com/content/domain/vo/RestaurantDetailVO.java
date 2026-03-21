package com.content.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class RestaurantDetailVO {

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
    private List<String> images;
    private String typeCode;
    private String type;
    private String tag;
    private String location;
    
    // 团购套餐支持
    private Boolean hasPackage;
    private List<RestaurantPackageVO> packages;
}
