package com.ilzu.studyloggingsystem.advice;

import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.exception.BusinessException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandle {

    public GlobalExceptionHandle() {
        System.out.println("GlobalExceptionHandle");
    }

    @ExceptionHandler(Throwable.class)
    public R exception(Throwable e) {
        return R.fail(e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public R exception(BusinessException e) {
        return R.fail(e);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R exception(MethodArgumentNotValidException e) {
        List<FieldError> fieldErrors = e.getFieldErrors();
        Map<String, String> errors = new HashMap<>();
        fieldErrors.forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
        });

        return R.fail(400, "参数错误", errors);
    }


}
