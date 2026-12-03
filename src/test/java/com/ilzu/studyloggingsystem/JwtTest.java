package com.ilzu.studyloggingsystem;

import com.ilzu.studyloggingsystem.util.JwtUtil;
import com.ilzu.studyloggingsystem.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest
public class JwtTest {
    @Autowired
    JwtUtil jwtUtil;


    @Test
    public void test01() {
        UserVO userVO = new UserVO();
        userVO.setUserId(1);
        userVO.setUsername("zhangsan");
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userVO.getUserId());
        claims.put("username", userVO.getUsername());
        String s = jwtUtil.generateToken(claims);
        System.out.println(s);
        System.out.println("====================");
        System.out.println(jwtUtil.parseToken(s));


    }
}
