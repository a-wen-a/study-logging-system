package com.ilzu.studyloggingsystem.vo;

import com.ilzu.studyloggingsystem.baen.DBUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Valid
@Data
public class UserVO {

    private int userId;
    @NotBlank(message = "Username cannot be blank")
    private String username;


    public DBUser transferToDBUser() {
        DBUser ret = new DBUser();
        ret.setUsername(this.username);
        ret.setUserId(this.userId);
        return ret;
    }
}
