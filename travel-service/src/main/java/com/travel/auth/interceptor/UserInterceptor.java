package com.travel.auth.interceptor;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.common.constants.ErrorInfo;
import com.common.domain.R;
import com.pojo.vo.LoginUserVO;
import com.travel.auth.utils.JwtUtils;
import com.travel.auth.utils.UserUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class UserInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    public UserInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //获取token
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        log.info("Request URI: {}", request.getRequestURI());
        log.info("Received Authorization header: {}", header);
        if (StrUtil.isEmpty(header) || !header.startsWith("Bearer ")) {
            writeErrMsg(response);
            return false;
        }
        String token = header.substring(7); // 移除 "Bearer " 前缀
        if (StrUtil.isEmpty(token)) {
            writeErrMsg(response);
            return false;
        }
        //校验token
        LoginUserVO loginUserVO = jwtUtils.parseAccessToken(token);
        //存入threadLocal中;
        UserUtils.setUserInfo(loginUserVO);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }

    private void writeErrMsg(HttpServletResponse response) {
        //设置状态码及响应头
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        //设置响应体内容
        try (PrintWriter writer = response.getWriter()) {
            R<Object> result = R.error(ErrorInfo.Msg.USER_NOT_EXISTS);
            writer.print(JSONUtil.toJsonStr(result));
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
