package com.ilzu.studyloggingsystem.service;

import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.dto.UserDTO;
import com.ilzu.studyloggingsystem.exception.BusinessException;
import com.ilzu.studyloggingsystem.exception.BusinessExceptionEnum;
import com.ilzu.studyloggingsystem.mapper.UserMapper;
import com.ilzu.studyloggingsystem.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LogInService {

    @Autowired
    UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 不允许修改用户名，只能修改密码
    public R resetPassword(UserDTO userDTO) {
        // 现根据用户名查找用户
        DBUser user = userMapper.getUserByUserName(userDTO.getUsername());
        if(user == null) {
            throw new BusinessException(BusinessExceptionEnum.USER_NOT_EXIST);
        }
        // 加密密码
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        userMapper.resetPassword(user.getUserId(), user.getPassword());
        return R.ok("用户密码重置成功");
    }

    public R logIn(UserDTO userDTO) {
        DBUser user;

        // 查询数据库中是否有该用户
        if((user = userMapper.getUserByUserName(userDTO.getUsername())) == null) {
            throw new BusinessException(BusinessExceptionEnum.USER_NOT_EXIST);
        }

        // 检查密码是否匹配
        if(!passwordEncoder.matches(userDTO.getPassword(), user.getPassword())) {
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
