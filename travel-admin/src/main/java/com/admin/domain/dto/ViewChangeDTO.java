package com.admin.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ViewChangeDTO {

    private Integer id;

    private String name;

    private String location;

    private String cityName;

    private String adName;

    private String address;

    private String openTimeWeek;

    private String tel;

    private BigDecimal cost;

    private String imageUrl;

    private Integer category;

    private String description;
}
