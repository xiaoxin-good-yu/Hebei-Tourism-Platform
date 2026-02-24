package com.auth.controller;

import com.auth.domain.dto.LoginUserDTO;
import com.auth.domain.dto.UserPasswordDTO;
import com.auth.domain.dto.UserUpdateDTO;
import com.auth.domain.vo.UserBaseInfoVO;
import com.auth.service.UserService;
import com.common.domain.R;
import com.common.domain.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public R<Void> updateUserBaseInfo(@RequestBody UserUpdateDTO dto) {
        return R.ok(userService.updateUserBaseInfo(dto));
    }

    @ApiOperation("修改密码")
    @PostMapping("/changePassword")
    public R<Void> changePassword(@RequestBody UserPasswordDTO dto) {
        return R.ok(userService.changePassword(dto));
    }

    @GetMapping("/list")
    List<UserVO> getUserList(@RequestParam("userIdList") List<Integer> userIdList) {
        return userService.getUserList(userIdList);
    }
}
