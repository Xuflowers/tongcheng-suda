package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.dto.LoginDTO;
import com.tongcheng.suda.dto.RegisterDTO;
import com.tongcheng.suda.dto.RiderRegisterDTO;
import com.tongcheng.suda.service.AuthService;
import com.tongcheng.suda.vo.LoginVO;
import com.tongcheng.suda.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号认证接口：注册、登录、查询当前用户。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public Result<Long> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(authService.register(dto));
    }

    @PostMapping("/register/rider")
    public Result<Long> registerRider(@Valid @RequestBody RiderRegisterDTO dto) {
        return Result.success(authService.registerRider(dto));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(authService.currentUser());
    }
}
