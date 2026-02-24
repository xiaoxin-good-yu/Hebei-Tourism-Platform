package com.remark.domain.dto;

import lombok.Data;

@Data
public class LikeDTO {

    private boolean liked;

    private Long commentId;
}
