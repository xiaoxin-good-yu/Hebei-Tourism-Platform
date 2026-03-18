package com.point.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExchangeRecordVO {

    private Long id;

    private Long goodsId;

    private String name;

    private String image;

    private Integer points;

    private Integer status; // 0-待发货 1-已发货 2-已完成 3-已取消

    private LocalDateTime createTime;
}