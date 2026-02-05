package com.authcommon.domain;

import lombok.Data;

@Data
public class LoginUserVO {

    private Integer userId;

    private Integer roleId;

    private Boolean rememberMe;
}
