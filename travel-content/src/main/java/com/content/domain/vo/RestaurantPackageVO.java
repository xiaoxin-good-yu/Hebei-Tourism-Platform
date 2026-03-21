package com.content.domain.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RestaurantPackageVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String description;
    private Integer salesCount;
}