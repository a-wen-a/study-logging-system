package com.ilzu.studyloggingsystem.exception;

import lombok.Getter;

public class BusinessException extends RuntimeException {
    @Getter
    private int code;
    @Getter
    private String msg;

    public BusinessException(BusinessExceptionEnum exceptionEnum) {
      this.code = exceptionEnum.getCode();
      this.msg = exceptionEnum.getMessage();
    }



}
