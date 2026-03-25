package com.admin.domain.dto;

import lombok.Data;

@Data
public class GoodsChangeDTO {

    private Long id;

    private String name;

    private String image;

    private Integer points;

    private Integer type;

    private String tag;

    private Integer stock;

    private String description;
}
