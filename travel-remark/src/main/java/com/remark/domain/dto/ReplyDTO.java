package com.remark.domain.dto;

import lombok.Data;

@Data
public class ReplyDTO {

    private String targetId;

    private String content;

    private Integer replyToUserId;

    private Long pid;

    private Long rootId;
}
