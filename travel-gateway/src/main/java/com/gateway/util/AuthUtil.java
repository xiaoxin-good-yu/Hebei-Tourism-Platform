package com.gateway.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.json.JSONObject;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTValidator;
import com.authcommon.domain.LoginUserVO;
import com.common.constants.RoleConstants;
import com.common.domain.R;
import com.common.exceptions.ForbiddenException;
import com.common.exceptions.UnauthorizedException;
import com.common.utils.StringUtils;
import com.gateway.config.AuthConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;

import java.util.Set;

import static com.authcommon.constants.AuthErrorInfo.Code.EXPIRED_TOKEN_CODE;
import static com.authcommon.constants.AuthErrorInfo.Code.INVALID_TOKEN_CODE;
import static com.authcommon.constants.AuthErrorInfo.Msg.*;
import static com.authcommon.constants.JwtConstants.PAYLOAD_USER_KEY;

@Slf4j
public class AuthUtil {

    private final AuthConfig authConfig;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
    private final JwtSignerHolder jwtSignerHolder;

    public AuthUtil(JwtSignerHolder jwtSignerHolder, AuthConfig authConfig) {
        this.jwtSignerHolder = jwtSignerHolder;
        this.authConfig = authConfig;
    }

    public R<LoginUserVO> parseToken(String token) {
        // 1.校验token是否为空
        if(StringUtils.isBlank(token)){
            return R.error(INVALID_TOKEN_CODE, INVALID_TOKEN);
        }
        JWT jwt = null;
        try {
            jwt = JWT.of(token).setSigner(jwtSignerHolder.getJwtSigner());
        } catch (Exception e) {
            return R.error(INVALID_TOKEN_CODE, INVALID_TOKEN);
        }
        // 2.校验jwt是否有效
        if (!jwt.verify()) {
            // 验证失败，返回空
            return R.error(INVALID_TOKEN_CODE, INVALID_TOKEN);
        }
        // 3.校验是否过期
        try {
            JWTValidator.of(jwt).validateDate();
        } catch (ValidateException e) {
            return R.error(EXPIRED_TOKEN_CODE, EXPIRED_TOKEN);
        }
        // 4.数据格式校验
        Object userPayload = jwt.getPayload(PAYLOAD_USER_KEY);
        if (userPayload == null) {
            // 数据为空
            return R.error(INVALID_TOKEN_CODE, INVALID_TOKEN_PAYLOAD);
        }

        // 5.数据解析
        LoginUserVO userVO;
        try {
            userVO = ((JSONObject)userPayload).toBean(LoginUserVO.class);
        } catch (RuntimeException e) {
            // token格式有误
            return R.error(INVALID_TOKEN_CODE, INVALID_TOKEN_PAYLOAD);
        }

        // 6.返回
        return R.ok(userVO);
    }

    public void checkAuth(String antPath, R<LoginUserVO> r){
        // 1. Determine if the path requires Admin access
        if (requiresAdmin(antPath)) {
            if (!r.success()) {
                throw new UnauthorizedException(r.getCode(), r.getMsg());
            }
            // Check if user has ADMIN role
            if (!RoleConstants.ROLE_ADMIN.equals(r.getData().getRoleId())) {
                throw new ForbiddenException(FORBIDDEN);
            }
        }
        
        // 2. Determine if the path requires User access (optional, if you want to restrict some paths to logged-in users only)
        // For now, let's assume if it's not excluded and not admin, it might be public or require login.
        // If you want strict control, you can check userPaths too.
        
        // Example: If path is in userPaths, require login (any role usually OK, or specific USER role)
        if (requiresUser(antPath)) {
            if (!r.success()) {
                 throw new UnauthorizedException(r.getCode(), r.getMsg());
            }
            // Usually Admin can also access User paths, so we check if role is present
            if (r.getData().getRoleId() == null) {
                 throw new ForbiddenException(FORBIDDEN);
            }
        }
    }

    private boolean requiresAdmin(String path) {
        Set<String> adminPaths = authConfig.getAdminPaths();
        if (CollectionUtil.isEmpty(adminPaths)) {
            return false;
        }
        for (String pattern : adminPaths) {
            if (antPathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean requiresUser(String path) {
        Set<String> userPaths = authConfig.getUserPaths();
        if (CollectionUtil.isEmpty(userPaths)) {
            return false;
        }
        for (String pattern : userPaths) {
            if (antPathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }
}
