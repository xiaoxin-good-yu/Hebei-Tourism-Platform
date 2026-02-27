package com.content.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotelHotVO {

    private String hotelId;

    private String hotelName;

    private BigDecimal cost;

    private String imageUrl;
}
