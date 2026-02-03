package com.auth.domain.vo;

import lombok.Data;

@Data
public class LoginUserVO {

    private Integer userId;

    private String userMobile;

    private Boolean rememberMe;
}
