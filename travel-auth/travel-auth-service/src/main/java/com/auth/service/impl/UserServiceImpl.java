package com.auth.service.impl;

import com.auth.client.PointClient;
import com.auth.domain.dto.LoginUserDTO;
import com.auth.domain.dto.UserPasswordDTO;
import com.auth.domain.dto.UserUpdateDTO;
import com.auth.domain.po.User;
import com.auth.domain.vo.AdminInfoVO;
import com.auth.domain.vo.UserBaseInfoVO;
import com.auth.mapper.UserMapper;
import com.auth.service.UserService;
import com.auth.utils.JwtUtils;
import com.authcommon.domain.LoginUserVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ErrorInfo;
import com.common.constants.RoleConstants;
import com.common.domain.vo.UserVO;
import com.common.exceptions.BadRequestException;
import com.common.exceptions.CommonException;
import com.common.utils.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
* @author 86151
* @description 针对表【user】的数据库操作Service实现
* @createDate 2025-11-21 14:41:46
*/
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;

    private final PointClient pointClient;

    @Override
    public String login(LoginUserDTO loginUserDTO) {
        if (StringUtils.isBlank(loginUserDTO.getUserMobile()) || StringUtils.isBlank(loginUserDTO.getPassword())) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_INFO_ERROR);
        }
        User user = lambdaQuery()
                .eq(User::getMobile, loginUserDTO.getUserMobile())
                .one();
        if (user == null) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }
        if (!user.getPassword().equals(loginUserDTO.getPassword())) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_PASSWORD_ERROR);
        }
        user.setLastLoginTime(DateUtils.of(new Date()));
        updateById(user);

        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setUserId(user.getId());
        loginUserVO.setRoleId(user.getRoleId());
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
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_EXISTS);
        }
        User newUser = new User();
        newUser.setNickName(RandomUtils.randomString(10));
        newUser.setMobile(loginUserDTO.getUserMobile());
        newUser.setCreateTime(DateUtils.of(new Date()));
        newUser.setUpdateTime(DateUtils.of(new Date()));
        newUser.setPassword(loginUserDTO.getPassword());
        newUser.setRoleId(RoleConstants.ROLE_USER);
        save(newUser);
    }

    @Override
    public void resetPassword(LoginUserDTO loginUserDTO) {
        if (StringUtils.isBlank(loginUserDTO.getUserMobile()) || StringUtils.isBlank(loginUserDTO.getPassword())) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_INFO_ERROR);
        }
        User user = lambdaQuery()
                .eq(User::getMobile, loginUserDTO.getUserMobile())
                .one();
        if (user == null) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }
        if (user.getPassword().equals(loginUserDTO.getPassword())) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.PASSWORD_NOT_CHANGED);
        }
        user.setPassword(loginUserDTO.getPassword());
        user.setUpdateTime(DateUtils.of(new Date()));
        updateById(user);
    }

    @Override
    public UserBaseInfoVO getUserBaseInfo() {
        UserBaseInfoVO userBaseInfoVO = new UserBaseInfoVO();

        Integer userId = UserContext.getUser();
        if (userId == null) {
            // 如果userId为null，说明token无效或未登录，抛出异常
            throw new CommonException(ErrorInfo.Code.UNAUTHORIZED, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        // 查询当前用户是否存在
        User user = lambdaQuery()
                .eq(User::getId, userId)
                .one();
        if (user == null) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        Integer points = null;
        try {
            points = pointClient.getUserPoints(userId);
        } catch (Exception e) {
            log.error("获取用户积分失败:{}", JsonUtils.toJson(user));
        }

        userBaseInfoVO.setNickName(user.getNickName());
        userBaseInfoVO.setAvatar(user.getAvatar());
        userBaseInfoVO.setUserName(user.getName());
        userBaseInfoVO.setUserMobile(user.getMobile());
        userBaseInfoVO.setPoints(points);
        return userBaseInfoVO;
    }

    @Override
    public Void updateUserBaseInfo(UserUpdateDTO dto) {
        if (dto == null) {
            return null;
        }

        Integer userId = UserContext.getUser();

        //判断更改手机号是否已经存在
        if (StringUtils.isNotBlank(dto.getUserMobile())) {
            boolean exists = lambdaQuery()
                    .eq(User::getMobile, dto.getUserMobile())
                    .ne(User::getId, userId)
                    .exists();
            if (exists) {
                throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.MOBILE_EXISTS);
            }
        }

        lambdaUpdate()
                .set(StringUtils.isNotBlank(dto.getNickName()), User::getNickName, dto.getNickName())
                .set(StringUtils.isNotBlank(dto.getUserMobile()), User::getMobile, dto.getUserMobile())
                .set(StringUtils.isNotBlank(dto.getAvatar()), User::getAvatar, dto.getAvatar())
                .eq(User::getId, userId)
                .update();
        return null;
    }

    @Override
    public Void changePassword(UserPasswordDTO dto) {
        if (dto == null) {
            return null;
        }

        Integer userId = UserContext.getUser();

        User user = lambdaQuery()
                .eq(User::getId, userId)
                .one();

        if (user == null) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        if (!user.getPassword().equals(dto.getOldPassword())) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.PASSWORD_ERROR);
        }

        user.setPassword(dto.getNewPassword());
        updateById(user);
        return null;
    }

    @Override
    public List<UserVO> getUserList(List<Integer> userIdList) {
        if (CollUtils.isEmpty(userIdList)) {
            return null;
        }

        List<User> list = this.lambdaQuery()
                .in(User::getId, userIdList)
                .list();

        return BeanUtils.copyList(list, UserVO.class);
    }

    @Override
    public String adminLogin(LoginUserDTO loginUserDTO) {
        if (StringUtils.isBlank(loginUserDTO.getUserMobile()) || StringUtils.isBlank(loginUserDTO.getPassword())) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_INFO_ERROR);
        }
        User user = lambdaQuery()
                .eq(User::getMobile, loginUserDTO.getUserMobile())
                .one();
        if (user == null) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }
        if (!user.getPassword().equals(loginUserDTO.getPassword())) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.LOGIN_PASSWORD_ERROR);
        }
        if (!Objects.equals(user.getRoleId(), RoleConstants.ROLE_ADMIN)) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_ADMIN);
        }
        user.setLastLoginTime(DateUtils.of(new Date()));
        updateById(user);

        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setUserId(user.getId());
        loginUserVO.setRoleId(user.getRoleId());
        loginUserVO.setRememberMe(loginUserDTO.getRememberMe());
        return jwtUtils.createToken(loginUserVO);
    }

    @Override
    public AdminInfoVO getAdminInfo() {
        Integer userId = UserContext.getUser();
        if (userId == null) {
            // 如果userId为null，说明token无效或未登录，抛出异常
            throw new CommonException(ErrorInfo.Code.UNAUTHORIZED, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        // 查询当前用户是否存在
        User user = lambdaQuery()
                .eq(User::getId, userId)
                .one();
        if (user == null) {
            throw new CommonException(ErrorInfo.Code.BAD_REQUEST, ErrorInfo.Msg.USER_NOT_EXISTS);
        }

        AdminInfoVO userBaseInfoVO = new AdminInfoVO();
        userBaseInfoVO.setNickName(user.getNickName());
        userBaseInfoVO.setAvatar(user.getAvatar());
        userBaseInfoVO.setUserMobile(user.getMobile());
        return userBaseInfoVO;
    }
}




