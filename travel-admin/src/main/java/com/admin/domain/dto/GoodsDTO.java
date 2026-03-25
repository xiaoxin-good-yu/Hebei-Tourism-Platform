package com.admin.domain.dto;

import lombok.Data;

@Data
public class GoodsDTO {

    private Integer pageNo;

    private Integer pageSize;

    private String name;

    private Integer type;

    private Integer status;
}
