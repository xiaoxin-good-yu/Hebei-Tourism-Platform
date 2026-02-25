package com.common.domain.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class DeductStockDTO {

    private Long roomTypeId;

    private LocalDate date;

    private Integer count;
}
