package com.ilzu.studyloggingsystem.service;

import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.dto.UserDTO;
import com.ilzu.studyloggingsystem.exception.BusinessException;
import com.ilzu.studyloggingsystem.exception.BusinessExceptionEnum;
import com.ilzu.studyloggingsystem.mapper.UserMapper;
import com.ilzu.studyloggingsystem.util.JwtUtil;
import com.ilzu.studyloggingsystem.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class LogInService {

    @Autowired
    UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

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
        log.debug("用户密码重置成功: {}", userDTO.getUsername());
        return R.ok("用户密码重置成功");
    }

    public R logIn(UserDTO userDTO) {
        log.debug("logIn: {}", userDTO);
        DBUser user;

        // 查询数据库中是否有该用户
        log.debug("查询用户: {}", userDTO.getUsername());
        if((user = userMapper.getUserByUserName(userDTO.getUsername())) == null) {
            throw new BusinessException(BusinessExceptionEnum.USER_NOT_EXIST);
        }

        // 检查密码是否匹配
        if(!passwordEncoder.matches(userDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(BusinessExceptionEnum.PASSWORD_UNMATCH);
        }


        UserVO userVO = user.transferToUserVO();
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userVO.getUserId());
        claims.put("username", userVO.getUsername());
        String token = jwtUtil.generateToken(claims);
        log.debug("登录成功: {}", userVO.getUsername());
        return R.ok("登录成功", token);
    }

    public R<UserVO> getUser(int id) {
        log.debug("getUser: {}", id);
        DBUser user = userMapper.getUserById(id);
        if(user == null) {
            throw new BusinessException(BusinessExceptionEnum.USER_NOT_EXIST);
        }
        log.debug("查询用户成功: {}", user.getUsername());
        return R.ok("用户信息查询成功", user.transferToUserVO());
    }
}
