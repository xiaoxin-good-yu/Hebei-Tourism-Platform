package com.content.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HotelDetailVO {

    private Long id;

    private String hotelName;

    private String location;

    private String address;

    private String rating;

    private String characteristic;

    private String imageUrl;

    private String description;

    private BigDecimal minPrice;

    private List<Room> roomList;

    private List<Comment> commentList;

    @Data
    public static class Room {
        private String roomName;

        private String area;

        private String bedType;

        private String isWindow;

        private Integer maxPeople;

        private String imageUrl;

        private BigDecimal price;

        private Integer stock;
    }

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
