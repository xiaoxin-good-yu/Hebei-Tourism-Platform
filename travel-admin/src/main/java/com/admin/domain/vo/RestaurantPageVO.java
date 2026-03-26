package com.admin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RestaurantPageVO {

    private Long total;

    private List<RestaurantVO> list;

    @Data
    public static class RestaurantVO {

        private Integer id;

        private String name;

        private String cityName;

        private String adName;

        private BigDecimal cost;

        private Integer category;
    }

}
