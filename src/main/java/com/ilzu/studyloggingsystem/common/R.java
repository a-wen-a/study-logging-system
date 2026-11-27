package com.ilzu.studyloggingsystem.common;

import com.ilzu.studyloggingsystem.exception.BusinessException;
import com.ilzu.studyloggingsystem.exception.BusinessExceptionEnum;
import lombok.*;

import java.util.Map;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class R<T> {
    private int code;
    private String message;
    private T data;

    public R(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public R(BusinessException e) {
        this.code = e.getCode();
        this.message = e.getMessage();
    }

    public static R ok() {
        return new R(200, "success");
    }

    public static <T> R<T> ok(String message, T data) {
        return new R<>(200, message, data);
    }

    public static R ok(String message) {
        return new R(200, message);
    }
    public static R fail(BusinessException e) {
        return new R(e.getCode(), e.getMsg());
    }


    public static <T> R fail(int code, String message, T data) {
        return new R<>(code, message, data);
    }

    public static R fail(String message) {
        return R.fail(0, message, null);
    }
}
