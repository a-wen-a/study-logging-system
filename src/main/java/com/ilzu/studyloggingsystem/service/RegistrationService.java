package com.ilzu.studyloggingsystem.service;

import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.exception.BusinessException;
import com.ilzu.studyloggingsystem.exception.BusinessExceptionEnum;
import com.ilzu.studyloggingsystem.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    @Autowired
    private UserMapper userMapper;

    // 注册
    public R register( String username, String password) {
        DBUser registeredUser = new DBUser();
        registeredUser.setUsername(username);
        registeredUser.setPassword(password);

        // 查看数据库中是否有同名用户，如果有，报错提示用户已存在
        if (userMapper.getUserByUserName(username) != null) {
            throw new BusinessException(BusinessExceptionEnum.USER_REGISTERED);
        }


        userMapper.insertUser(registeredUser);
        return R.ok("注册成功");
    }
}
