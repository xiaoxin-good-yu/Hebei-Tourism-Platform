package com.admin.domain.dto;

import lombok.Data;

@Data
public class RestaurantDTO {

    private Integer pageNo = 1;

    private Integer pageSize = 10;

    private String name;

    private Integer category;

    private String adCode;
}
