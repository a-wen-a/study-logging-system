package com.ilzu.studyloggingsystem.controller;

import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.common.R;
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

    @RequestMapping("/register")
    public R register(@RequestParam("username") String username, @RequestParam("password") String password) {
        return registrationService.register(username, password);
    }

    @RequestMapping("/login")
    public R logIn(@RequestParam("username") String username, @RequestParam("password") String password) {
        return logInService.logIn(username, password);
    }

    @RequestMapping("/resetPassword")
    public R resetPassword(@RequestBody @Valid UserVO userVo) {
        return logInService.resetPassword(userVo.transferToDBUser().getUserId(), userVo.transferToDBUser().getPassword());
    }

    @GetMapping("/user/{id}")
    public R<UserVO> getUser(@PathVariable("id") int id) {
        return logInService.getUser(id);
    }


}
