package com.content.handler;


import com.common.domain.R;
import com.common.exceptions.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler{

    @ExceptionHandler(CommonException.class)
    public R<Void> handleException(CommonException e) {
        return R.error(e.getCode(), e.getMessage());
    }

}
