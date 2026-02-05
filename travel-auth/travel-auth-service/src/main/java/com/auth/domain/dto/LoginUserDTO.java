package com.auth.domain.dto;

import lombok.Data;

@Data
public class LoginUserDTO {

    private String userMobile;

    private String password;

    private Boolean rememberMe;
}
