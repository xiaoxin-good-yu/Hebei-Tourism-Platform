package com.admin.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class GoodsPageVO {

    private Long total;

    private List<GoodsVO> goodsVOList;
}
