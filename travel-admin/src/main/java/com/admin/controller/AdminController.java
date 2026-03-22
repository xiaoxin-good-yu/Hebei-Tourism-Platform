package com.admin.controller;

import com.admin.service.UserService;
import com.common.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "管理端接口")
@RestController
@RequestMapping("/travel/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/total/user")
    @ApiOperation("查询平台用户总量")
    public R<Long> queryTotalUser() {
        return R.ok(userService.queryTotalUser());
    }

}
