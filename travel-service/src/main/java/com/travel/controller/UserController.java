package com.travel.controller;

import com.common.domain.R;
import com.pojo.dto.LoginUserDTO;
import com.pojo.dto.UserPasswordDTO;
import com.pojo.dto.UserUpdateDTO;
import com.pojo.vo.UserBaseInfoVO;
import com.travel.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/travel/user")
@Slf4j
@RequiredArgsConstructor
@Api(tags = "用户接口")
public class UserController {

    private final UserService userService;

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public R<String> login(@RequestBody LoginUserDTO loginUserDTO) {
        return R.ok(userService.login(loginUserDTO));
    }

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public R<Void> register(@RequestBody LoginUserDTO loginUserDTO) {
        userService.register(loginUserDTO);
        return R.ok();
    }

    @ApiOperation("重置密码")
    @PostMapping("/resetPassword")
    public R<Void> resetPassword(@RequestBody LoginUserDTO loginUserDTO) {
        userService.resetPassword(loginUserDTO);
        return R.ok();
    }

    @ApiOperation("获取用户信息")
    @GetMapping("/info")
    public R<UserBaseInfoVO> getUserBaseInfo() {
        return R.ok(userService.getUserBaseInfo());
    }

    @ApiOperation("更新用户信息")
    @PostMapping("/update")
    public R<String> updateUserBaseInfo(@RequestBody UserUpdateDTO dto) {
        return R.ok(userService.updateUserBaseInfo(dto));
    }

    @ApiOperation("修改密码")
    @PostMapping("/changePassword")
    public R<Void> changePassword(@RequestBody UserPasswordDTO dto) {
        return R.ok(userService.changePassword(dto));
    }
}
