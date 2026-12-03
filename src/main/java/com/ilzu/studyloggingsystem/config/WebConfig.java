package com.ilzu.studyloggingsystem.config;

import com.ilzu.studyloggingsystem.interception.LogInInterceptor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LogInInterceptor logInInterceptor;

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        List<String> excludePathPatterns = List.of("/login", "/register",
                "/error", "/", "/index.html", "/login.html", "/register.html",
                "/css/**", "/js/**", "/favicon.ico");
        registry.addInterceptor(logInInterceptor).addPathPatterns("/**").
                excludePathPatterns(excludePathPatterns);
    }




}
