package com.remark.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReplyVO {

    private Long commentId;

    private String nickName;

    private String avatar;

    private Integer userId;

    private String content;

    private LocalDateTime createTime;

    private Integer likeCount;

    private String replyUserName;

}
