package com.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.admin.domain.po.User;
import com.admin.service.UserService;
import com.admin.mapper.UserMapper;
import com.common.constants.RoleConstants;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【user】的数据库操作Service实现
* @createDate 2026-03-22 21:03:39
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService{

    @Override
    public Long queryTotalUser() {
        return this.lambdaQuery()
                .eq(User::getRoleId, RoleConstants.ROLE_USER)
                .count();
    }
}




