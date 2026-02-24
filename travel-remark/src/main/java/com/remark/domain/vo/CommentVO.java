package com.remark.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {

    private String nickName;

    private String avatar;

    private Integer userId;

    private Long commentId;

    private String content;

    private List<String> images;

    private LocalDateTime createTime;

    private Integer likeCount;

    private Integer replyCount;

    private BigDecimal rating;
}
