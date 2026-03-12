package com.auth.domain.vo;

import lombok.Data;

@Data
public class UserBaseInfoVO {

    private String userName;

    private String nickName;

    private String userMobile;

    private String avatar;

    private Integer points;
}
