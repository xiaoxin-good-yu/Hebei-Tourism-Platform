package com.content.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotelVO {

    private Integer id;

    private String hotelId;

    private String hotelName;

    private String location;

    private String cityName;

    private String adName;

    private String address;

    private Integer brand;

    private String rating;

    private String typeCode;

    private BigDecimal minPrice;

    private String imageUrl;

    private String characteristic;

    private Long distance;
}
