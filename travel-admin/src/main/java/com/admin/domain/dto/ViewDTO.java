package com.admin.domain.dto;

import lombok.Data;

@Data
public class ViewDTO {

    private Integer pageNo;

    private Integer pageSize;

    private String name;

    private String adCode;

    private Integer category;
}
