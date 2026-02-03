package com.auth.service.impl;

import com.auth.mapper.UserMapper;
import com.auth.service.UserService;
import com.auth.utils.JwtUtils;
import com.auth.utils.UserUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ErrorInfo;
import com.common.exceptions.BadRequestException;
import com.common.utils.DateUtils;
import com.common.utils.RandomUtils;
import com.common.utils.StringUtils;
import com.auth.domain.po.User;
import com.auth.domain.dto.LoginUserDTO;
import com.auth.domain.dto.UserPasswordDTO;
import com.auth.domain.dto.UserUpdateDTO;
import com.auth.domain.vo.LoginUserVO;
import com.auth.domain.vo.UserBaseInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
* @author 86151
* @description 针对表【user】的数据库操作Service实现
* @createDate 2025-11-21 14:41:46
*/
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;

    @Override
    public String login(LoginUserDTO loginUserDTO) {
        if (StringUtils.isBlank(loginUserDTO.getUserMobile()) || StringUtils.isBlank(loginUserDTO.getPassword())) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_INFO_ERROR);
        }
        User user = lambdaQuery()
                .eq(User::getMobile, loginUserDTO.getUserMobile())
                .one();
        if (user == null) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }
        if (!user.getPassword().equals(loginUserDTO.getPassword())) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_PASSWORD_ERROR);
        }
        user.setLastLoginTime(DateUtils.of(new Date()));
        updateById(user);

        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setUserId(user.getId());
        loginUserVO.setUserMobile(loginUserDTO.getUserMobile());
        loginUserVO.setRememberMe(loginUserDTO.getRememberMe());
        return jwtUtils.createToken(loginUserVO);
    }

    @Override
    public void register(LoginUserDTO loginUserDTO) {
        if (StringUtils.isBlank(loginUserDTO.getUserMobile()) || StringUtils.isBlank(loginUserDTO.getPassword())) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_INFO_ERROR);
        }
        User user = lambdaQuery()
                .eq(User::getMobile, loginUserDTO.getUserMobile())
                .one();
        if (user != null) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_EXISTS);
        }
        User newUser = new User();
        newUser.setNickName(RandomUtils.randomString(10));
        newUser.setMobile(loginUserDTO.getUserMobile());
        newUser.setCreateTime(DateUtils.of(new Date()));
        newUser.setUpdateTime(DateUtils.of(new Date()));
        newUser.setPassword(loginUserDTO.getPassword());
        save(newUser);
    }

    @Override
    public void resetPassword(LoginUserDTO loginUserDTO) {
        if (StringUtils.isBlank(loginUserDTO.getUserMobile()) || StringUtils.isBlank(loginUserDTO.getPassword())) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_INFO_ERROR);
        }
        User user = lambdaQuery()
                .eq(User::getMobile, loginUserDTO.getUserMobile())
                .one();
        if (user == null) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }
        if (user.getPassword().equals(loginUserDTO.getPassword())) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.PASSWORD_NOT_CHANGED);
        }
        user.setPassword(loginUserDTO.getPassword());
        user.setUpdateTime(DateUtils.of(new Date()));
        updateById(user);
    }

    @Override
    public UserBaseInfoVO getUserBaseInfo() {
        UserBaseInfoVO userBaseInfoVO = new UserBaseInfoVO();

        LoginUserVO userInfo = UserUtils.getUserInfo();
        if (userInfo == null) {
            // 如果userInfo为null，说明token无效或未登录，抛出异常
            throw new BadRequestException(ErrorInfo.Code.UNAUTHORIZED, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        // 查询当前用户是否存在
        String userMobile = userInfo.getUserMobile();
        User user = lambdaQuery()
                .eq(User::getMobile, userMobile)
                .one();
        if (user == null) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        userBaseInfoVO.setNickName(user.getNickName());
        userBaseInfoVO.setAvatar(user.getAvatar());
        userBaseInfoVO.setUserName(user.getName());
        userBaseInfoVO.setUserMobile(user.getMobile());
        return userBaseInfoVO;
    }

    @Override
    public String updateUserBaseInfo(UserUpdateDTO dto) {
        if (dto == null) {
            return null;
        }

        LoginUserVO userInfo = UserUtils.getUserInfo();
        Integer userId = userInfo.getUserId();

        //判断更改手机号是否已经存在
        if (StringUtils.isNotBlank(dto.getUserMobile())) {
            boolean exists = lambdaQuery()
                    .eq(User::getMobile, dto.getUserMobile())
                    .ne(User::getId, userId)
                    .exists();
            if (exists) {
                throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.MOBILE_EXISTS);
            }
        }

        lambdaUpdate()
                .set(StringUtils.isNotBlank(dto.getNickName()), User::getNickName, dto.getNickName())
                .set(StringUtils.isNotBlank(dto.getUserMobile()), User::getMobile, dto.getUserMobile())
                .set(StringUtils.isNotBlank(dto.getAvatar()), User::getAvatar, dto.getAvatar())
                .eq(User::getId, userId)
                .update();

        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setUserId(userId);
        loginUserVO.setUserMobile(dto.getUserMobile());
        return jwtUtils.createToken(loginUserVO);
    }

    @Override
    public Void changePassword(UserPasswordDTO dto) {
        if (dto == null) {
            return null;
        }

        LoginUserVO userInfo = UserUtils.getUserInfo();
        String userMobile = userInfo.getUserMobile();

        User user = lambdaQuery()
                .eq(User::getMobile, userMobile)
                .one();

        if (user == null) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        if (!user.getPassword().equals(dto.getOldPassword())) {
            throw new BadRequestException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.PASSWORD_ERROR);
        }

        user.setPassword(dto.getNewPassword());
        updateById(user);
        return null;
    }
}




