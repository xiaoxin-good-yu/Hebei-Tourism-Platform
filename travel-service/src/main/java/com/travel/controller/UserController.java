package com.travel.controller;

import com.common.domain.R;
import com.pojo.dto.LoginUserDTO;
import com.pojo.dto.UserPasswordDTO;
import com.pojo.dto.UserUpdateDTO;
import com.pojo.vo.UserBaseInfoVO;
import com.travel.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/travel/user")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public R<String> login(@RequestBody LoginUserDTO loginUserDTO) {
        return R.ok(userService.login(loginUserDTO));
    }

    @PostMapping("/register")
    public R<Void> register(@RequestBody LoginUserDTO loginUserDTO) {
        userService.register(loginUserDTO);
        return R.ok();
    }

    @PostMapping("/resetPassword")
    public R<Void> resetPassword(@RequestBody LoginUserDTO loginUserDTO) {
        userService.resetPassword(loginUserDTO);
        return R.ok();
    }

    @GetMapping("/info")
    public R<UserBaseInfoVO> getUserBaseInfo() {
        return R.ok(userService.getUserBaseInfo());
    }

    @PostMapping("/update")
    public R<String> updateUserBaseInfo(@RequestBody UserUpdateDTO dto) {
        return R.ok(userService.updateUserBaseInfo(dto));
    }

    @PostMapping("/changePassword")
    public R<Void> changePassword(@RequestBody UserPasswordDTO dto) {
        return R.ok(userService.changePassword(dto));
    }
}
