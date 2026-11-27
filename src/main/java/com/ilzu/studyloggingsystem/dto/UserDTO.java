package com.ilzu.studyloggingsystem.dto;

import com.ilzu.studyloggingsystem.baen.DBUser;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {
    @NotBlank
    private String username;
    @NotBlank
    private String password;

    public DBUser transferToDBUser() {
        return new DBUser(null, username, password);
    }
}
