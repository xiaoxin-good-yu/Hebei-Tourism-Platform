package com.auth.service;

import com.auth.domain.dto.LoginUserDTO;
import com.auth.domain.dto.UserPasswordDTO;
import com.auth.domain.dto.UserUpdateDTO;
import com.auth.domain.po.User;
import com.auth.domain.vo.AdminInfoVO;
import com.auth.domain.vo.UserBaseInfoVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.common.domain.vo.UserVO;

import java.util.List;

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

    Void updateUserBaseInfo(UserUpdateDTO dto);

    Void changePassword(UserPasswordDTO dto);

    List<UserVO> getUserList(List<Integer> userIdList);

    String adminLogin(LoginUserDTO loginUserDTO);

    AdminInfoVO getAdminInfo();
}
