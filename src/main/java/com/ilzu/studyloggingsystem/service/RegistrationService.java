package com.ilzu.studyloggingsystem.service;

import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.dto.UserDTO;
import com.ilzu.studyloggingsystem.exception.BusinessException;
import com.ilzu.studyloggingsystem.exception.BusinessExceptionEnum;
import com.ilzu.studyloggingsystem.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RegistrationService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 注册
    public R register(UserDTO userDTO) {
        // 密码加密
        log.debug("注册开始");
        log.debug("密码加密开始");
        String password = userDTO.getPassword();
        password = passwordEncoder.encode(password);
        userDTO.setPassword(password);

        DBUser registeredUser = userDTO.transferToDBUser();

        // 查看数据库中是否有同名用户，如果有，报错提示用户已存在
        if (userMapper.getUserByUserName(userDTO.getUsername()) != null) {
            throw new BusinessException(BusinessExceptionEnum.USER_REGISTERED);
        }


        userMapper.insertUser(registeredUser);
        log.debug("注册成功");
        return R.ok("注册成功");
    }
}
