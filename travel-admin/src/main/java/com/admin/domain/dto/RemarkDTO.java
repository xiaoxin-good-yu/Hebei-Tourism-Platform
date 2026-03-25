package com.admin.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RemarkDTO {

    private String mobile;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer pageNo;

    private Integer pageSize;

    private Integer status;
}
