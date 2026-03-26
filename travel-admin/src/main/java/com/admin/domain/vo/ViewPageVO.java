package com.admin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ViewPageVO {

    private Long total;

    private List<ViewVO> list;

    @Data
    public static class ViewVO {

        private Integer id;

        private String name;

        private String cityName;

        private String adName;

        private BigDecimal cost;

        private Integer category;
    }
}
