package com.ilzu.studyloggingsystem.vo;

import com.ilzu.studyloggingsystem.baen.DBUser;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserVO {

    private int userId;
    @NotBlank(message = "Username cannot be blank")
    private String username;
    @NotBlank(message = "Password cannot be blank")
    private String password;

    public DBUser transferToDBUser() {
        return new DBUser(this.userId, this.username, this.password);
    }
}
