package com.admin.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class RemarkPageVO {

    private Long total;

    private List<RemarkVO> remarkVOList;
}
