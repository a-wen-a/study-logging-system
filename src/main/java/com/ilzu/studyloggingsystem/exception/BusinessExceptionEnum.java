package com.ilzu.studyloggingsystem.exception;

import lombok.Getter;

public enum BusinessExceptionEnum {

    // 1 开头：用户注册相关
    USER_REGISTERED(101, "该用户名已被使用"),

    // 3 开头：用户登录相关
    USER_NOT_EXIST(301, "该用户不存在"),
    PASSWORD_UNMATCH(302, "用户名或密码错误"),
    ENABLE_TO_RESET_USERNAME(303, "不允许修改用户名，只能修改密码");

    @Getter
    private int code;
    @Getter
    private String message;

    private BusinessExceptionEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
