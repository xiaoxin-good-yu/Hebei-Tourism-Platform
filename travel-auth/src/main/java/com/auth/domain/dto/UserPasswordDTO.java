package com.auth.domain.dto;

import lombok.Data;

@Data
public class UserPasswordDTO {

    private String newPassword;

    private String oldPassword;
}
