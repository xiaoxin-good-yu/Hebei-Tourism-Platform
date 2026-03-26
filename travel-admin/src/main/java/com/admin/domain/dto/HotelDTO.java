package com.admin.domain.dto;

import lombok.Data;

@Data
public class HotelDTO {

    private Integer pageNo = 1;

    private Integer pageSize = 10;

    private String name;

    private Integer brand;

    private String adCode;
}