package com.content.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ViewDetailVO {

    private String id;

    private String name;

    private String location;

    private String address;

    private String phone;

    private BigDecimal cost;

    private String openTimeWeek;

    private String url;

    private String description;

    private String weather;

    private String temperature;

    private String windPower;

    private String humidity;

    private List<Comment> commentList;

    @Data
    public static class Comment {

        private String nickName;

        private String avatar;

        private String imageUrl;

        private String content;

        private Integer commentTime;

        private Integer likeCount;

    }
}
