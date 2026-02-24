package com.remark.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CommentDTO {

    private String targetId;

    private BigDecimal rating;

    private String content;

    private List<String> imageUrl;
}
