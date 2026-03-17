package com.content.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RestaurantHotVO {

    private String restaurantId;

    private String restaurantName;

    private BigDecimal cost;

    private String imageUrl;
}
