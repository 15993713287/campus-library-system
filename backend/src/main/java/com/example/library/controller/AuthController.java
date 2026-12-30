package com.example.library.controller;

import com.example.library.common.Result;
import com.example.library.dto.LoginDTO;
import com.example.library.interceptor.LoginInterceptor;
import com.example.library.service.AuthService;
import com.example.library.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 登录：/api/auth/login */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return Result.ok("登录成功", authService.login(dto));
    }

    /** 退出登录：把 token 从内存里删掉 */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String realName = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        authService.logout(username, realName, token);
        return Result.ok();
    }
}
