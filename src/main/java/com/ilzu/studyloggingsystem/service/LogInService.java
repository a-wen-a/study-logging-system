package com.ilzu.studyloggingsystem.service;

import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.exception.BusinessException;
import com.ilzu.studyloggingsystem.exception.BusinessExceptionEnum;
import com.ilzu.studyloggingsystem.mapper.UserMapper;
import com.ilzu.studyloggingsystem.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LogInService {

    @Autowired
    UserMapper userMapper;

    // 不允许修改用户名，只能修改密码
    public R resetPassword(int id, String password) {
        userMapper.resetPassword(id, password);
        return R.ok("用户信息更新成功");
    }

    public R logIn(String username, String password) {
        // 封装一个数据库用的用户对象
        DBUser user = new DBUser();
        user.setUsername(username);
        user.setPassword(password);

        // 查询数据库中是否有该用户
        if(userMapper.getUserByUserName(username) == null) {
            throw new BusinessException(BusinessExceptionEnum.USER_NOT_EXIST);
        }
        // 检查密码是否匹配
        if(!userMapper.getUserByUserName(username).getPassword().equals(password)) {
            throw new BusinessException(BusinessExceptionEnum.PASSWORD_UNMATCH);
        }

        return R.ok("登录成功");
    }

    public R<UserVO> getUser(int id) {
        DBUser user = userMapper.getUserById(id);
        if(user == null) {
            throw new BusinessException(BusinessExceptionEnum.USER_NOT_EXIST);
        }
        return R.ok("用户信息查询成功", user.transferToUserVO());
    }
}
