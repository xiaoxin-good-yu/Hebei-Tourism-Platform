package com.admin.service;

import com.admin.domain.po.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 86151
* @description 针对表【user】的数据库操作Service
* @createDate 2026-03-22 21:03:39
*/
public interface UserService extends IService<User> {

    Long queryTotalUser();
}
