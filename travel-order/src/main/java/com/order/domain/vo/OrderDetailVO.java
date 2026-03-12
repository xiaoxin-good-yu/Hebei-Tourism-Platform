package com.order.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDetailVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    private Integer type; // 1-景点 2-酒店

    private String targetId;

    private String targetName;

    private String contactName;

    private String contactPhone;

    private LocalDateTime useStartTime;

    private LocalDateTime useEndTime;

    private Integer totalNum;

    private BigDecimal totalFee;

    private Integer status;

    private LocalDateTime createTime;  //订单创建时间

    private Integer payType; //1-微信支付 2-支付宝支付

    private String tradeNo; //第三方支付流水号

    private LocalDateTime payTime; //支付时间

    private String imageUrl;

    private List<OrderItemVO> orderItemVOList;

    @Data
    public static class OrderItemVO {

        private Long orderItemId;

        private String skuName;

        private BigDecimal price;

        private String visitorName;

        private String visitorIdCard;
    }
}
