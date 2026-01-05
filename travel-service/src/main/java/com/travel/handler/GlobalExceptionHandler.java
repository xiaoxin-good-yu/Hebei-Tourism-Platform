package com.travel.handler;


import com.common.domain.R;
import com.common.exceptions.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler{

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(BadRequestException e) {
        return R.error(e.getCode(), e.getMessage());
    }

}
