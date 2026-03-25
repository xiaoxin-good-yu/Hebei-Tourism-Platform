package com.admin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RemarkVO {

    private Long id;

    private String nickName;

    private String mobile;

    private String targetName;

    private String content;

    private LocalDateTime createTime;

    private Integer status;

    private BigDecimal rating;
}
