package com.admin.domain.vo;

import lombok.Data;

@Data
public class GoodsVO {

    private Long id;

    private String name;

    private Integer type;

    private Integer points;

    private Integer stock;

    private Integer exchangeCount;

    private Integer status;
}
