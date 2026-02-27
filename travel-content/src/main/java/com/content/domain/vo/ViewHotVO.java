package com.content.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ViewHotVO {

    private String viewId;

    private String viewName;

    private BigDecimal cost;

    private String imageUrl;

}
