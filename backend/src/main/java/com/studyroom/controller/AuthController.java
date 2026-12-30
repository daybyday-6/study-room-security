package com.studyroom.controller;

import com.studyroom.annotation.Audit;
import com.studyroom.common.Result;
import com.studyroom.dto.LoginRequest;
import com.studyroom.dto.RegisterRequest;
import com.studyroom.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 登录注册接口（不计入6大功能，但为系统入口）
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Audit(operation = "LOGIN", module = "认证", detail = "用户登录")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    @PostMapping("/register")
    @Audit(operation = "REGISTER", module = "认证", detail = "用户注册")
    public Result<Map<String, Object>> register(@RequestBody RegisterRequest req) {
        return Result.ok(authService.register(req));
    }
}
