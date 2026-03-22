package com.auth.controller;

import com.auth.domain.dto.LoginUserDTO;
import com.auth.domain.vo.AdminInfoVO;
import com.auth.service.UserService;
import com.common.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理端接口")
@RestController
@RequestMapping("/travel/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @ApiOperation("管理员登录")
    @PostMapping("/login")
    public R<String> adminLogin(@RequestBody LoginUserDTO loginUserDTO) {
        return R.ok(userService.adminLogin(loginUserDTO));
    }

    @ApiOperation("获取管理员信息")
    @GetMapping("/info")
    public R<AdminInfoVO> getAdminInfo() {
        return R.ok(userService.getAdminInfo());
    }

}
