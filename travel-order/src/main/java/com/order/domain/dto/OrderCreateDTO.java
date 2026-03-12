package com.order.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderCreateDTO {
    private Integer type; // 1-景点 2-酒店
    private String targetId;
    private String targetName;
    private String contactName;
    private String contactPhone;
    private Integer payType; // 1-微信 2-支付宝
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime useStartTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime useEndTime;
    
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        private String skuName;
        private BigDecimal price;
        private String visitorName;
        private String visitorIdCard;
    }
}
