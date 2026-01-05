package com.travel.auth.utils;

import com.pojo.vo.LoginUserVO;

public class UserUtils {

    private static final ThreadLocal<LoginUserVO> USER_INFO = new ThreadLocal<>();

    public static void setUserInfo(LoginUserVO userInfo) {
        USER_INFO.set(userInfo);
    }

    public static LoginUserVO getUserInfo() {
        return USER_INFO.get();
    }

    public static void removeUserInfo() {
        USER_INFO.remove();
    }
}
