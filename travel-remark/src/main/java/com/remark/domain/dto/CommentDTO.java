package com.remark.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CommentDTO {

    private Integer userId;

    private BigDecimal rating;

    private String content;

    private String imageUrl;
}
