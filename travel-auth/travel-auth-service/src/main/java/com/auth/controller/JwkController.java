package com.auth.controller;

import cn.hutool.core.codec.Base64;
import com.auth.properties.AuthProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@RequestMapping("/jwks")
@ApiIgnore
public class JwkController {

    @Autowired
    private AuthProperties authProperties;

    @GetMapping
    public String getJwk(){
        // TODO 可以加入clientId和clientSecret校验
        // 获取公钥并转码
        return Base64.encode(authProperties.getUserSecret());
    }
}
