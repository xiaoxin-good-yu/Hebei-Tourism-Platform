package com.order.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    private Integer type; // 1-景点 2-酒店

    private String targetName;

    private String contactName;

    private String contactPhone;

    private LocalDateTime useStartTime;

    private LocalDateTime useEndTime;

    private Integer totalNum;

    private BigDecimal totalFee;

    private Integer status;

    private String targetId;

    private LocalDateTime createTime;

    private String imageUrl;

}
