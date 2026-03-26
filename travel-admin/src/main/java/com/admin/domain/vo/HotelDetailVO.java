package com.admin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotelDetailVO {

    private Integer id;

    private String name;

    private String location;

    private String cityName;

    private String adName;

    private String address;

    private Integer brand;

    private String characteristic;

    private String opentimeWeek;

    private String imageUrl;

    private String description;

    private BigDecimal minPrice;
}