package com.common.constants;

public interface ErrorInfo {

    interface Msg {
        String OK = "OK";
        String INVALID_VERIFY_CODE = "验证码错误";


        String SERVER_INTER_ERROR = "服务器内部错误";

        String DB_SAVE_EXCEPTION = "数据新增失败";
        String DB_DELETE_EXCEPTION = "数据删除失败";
        String DB_BATCH_DELETE_EXCEPTION = "数据批量删除失败";
        String DB_UPDATE_EXCEPTION = "数据更新失败";
        String DB_SORT_FIELD_NOT_FOUND = "排序字段不存在";
        String OPERATE_FAILED = "操作失败";

        String REQUEST_PARAM_ILLEGAL = "请求参数不合法";
        String REQUEST_OPERATE_FREQUENTLY = "操作频繁,请稍后重试";
        String REQUEST_TIME_OUT = "请求超时";

        String USER_NOT_EXISTS = "用户信息不存在";
        String USER_EXISTS = "用户信息已存在";
        String INVALID_THEME_TYPE = "无效的主题类型";
        String INVALID_DISTANCE_TYPE = "无效的距离类型";

        //用户登录注册修改信息
        String LOGIN_INFO_ERROR = "登录信息输入不正确";
        String LOGIN_PASSWORD_ERROR = "登录密码输入不正确";
        String PASSWORD_NOT_CHANGED = "登录密码与原密码相同";
        String PASSWORD_ERROR = "旧密码输入不正确";
        String MOBILE_EXISTS = "更改的手机号已被他人使用";
        String USER_NOT_ADMIN = "用户没有权限登录";

        //解析url
        String URL_PARSE_ERROR = "三方URL解析错误";
        String API_ERROR = "API调用错误";

    }

    interface Code {
        int SUCCESS = 200;
        int FAILED = 0;
        int BAD_REQUEST = 400;
        int UNAUTHORIZED = 401;
    }
}
