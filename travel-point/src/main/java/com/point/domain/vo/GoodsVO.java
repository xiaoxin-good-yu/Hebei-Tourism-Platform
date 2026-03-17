package com.point.domain.vo;

import lombok.Data;

@Data
public class GoodsVO {

    private Long id;

    private String name;

    private String image;

    private Integer points;

    private Integer type;

    private String tag;

    private Integer stock;

    private Integer exchangeCount;

    private String description;
}
