package com.admin.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class HotelPageVO {

    private Long total;

    private List<HotelVO> list;

    @Data
    public static class HotelVO {

        private Integer id;

        private String name;

        private String cityName;

        private String adName;

        private BigDecimal minPrice;

        private Integer brand;
    }
}