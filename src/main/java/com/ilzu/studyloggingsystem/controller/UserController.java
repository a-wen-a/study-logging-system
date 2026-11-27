package com.ilzu.studyloggingsystem.controller;

import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.dto.UserDTO;
import com.ilzu.studyloggingsystem.service.LogInService;
import com.ilzu.studyloggingsystem.service.RegistrationService;
import com.ilzu.studyloggingsystem.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    @Autowired
    LogInService logInService;

    @Autowired
    RegistrationService registrationService;

    @PostMapping("/register")
    public R register(@RequestBody UserDTO userDTO) {
        return registrationService.register(userDTO);
    }

    @PostMapping("/login")
    public R logIn(@RequestBody UserDTO userDTO) {
        return logInService.logIn(userDTO);
    }

    @PostMapping("/resetPassword")
    public R resetPassword(@RequestBody @Valid UserDTO userDTO) {
        return logInService.resetPassword(userDTO);
    }

    @GetMapping("/user/{id}")
    public R<UserVO> getUser(@PathVariable("id") int id) {
        return logInService.getUser(id);
    }


}
