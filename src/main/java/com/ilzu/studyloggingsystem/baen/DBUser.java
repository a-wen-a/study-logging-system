package com.ilzu.studyloggingsystem.baen;

import com.ilzu.studyloggingsystem.vo.UserVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DBUser {
    private Integer userId;
    private String username;
    private String password;

    public UserVO transferToUserVO() {
        UserVO ret = new UserVO();
        ret.setUserId(this.userId);
        ret.setUsername(this.username);
        ret.setPassword(this.password);
        return ret;
    }
}
