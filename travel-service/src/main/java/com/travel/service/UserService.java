package com.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pojo.domain.User;
import com.pojo.dto.LoginUserDTO;
import com.pojo.dto.UserPasswordDTO;
import com.pojo.dto.UserUpdateDTO;
import com.pojo.vo.UserBaseInfoVO;

/**
* @author 86151
* @description 针对表【user】的数据库操作Service
* @createDate 2025-11-21 14:41:46
*/
public interface UserService extends IService<User> {

    String login(LoginUserDTO loginUserDTO);

    void register(LoginUserDTO loginUserDTO);

    void resetPassword(LoginUserDTO loginUserDTO);

    UserBaseInfoVO getUserBaseInfo();

    String updateUserBaseInfo(UserUpdateDTO dto);

    Void changePassword(UserPasswordDTO dto);
}
