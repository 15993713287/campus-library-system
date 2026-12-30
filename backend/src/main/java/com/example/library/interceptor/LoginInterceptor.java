package com.example.library.interceptor;

import com.example.library.common.Result;
import com.example.library.util.TokenStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 登录拦截器：除登录接口外，其余 /api/** 请求都必须带有效 token。
 * 同时把登录人、账号、角色放入 request，供业务层记录日志和做权限判断。
 */
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    public static final String LOGIN_USER = "loginUser";
    public static final String LOGIN_USERNAME = "loginUsername";
    public static final String LOGIN_ROLE = "loginRole";

    private final TokenStore tokenStore;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        TokenStore.Session session = tokenStore.get(token);
        if (session == null) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            Result<Void> result = Result.unauthorized("登录已失效，请重新登录");
            response.getWriter().write(objectMapper.writeValueAsString(result));
            return false;
        }

        // 把当前登录人信息放进 request，业务层记录“经办人”和做权限判断时使用
        request.setAttribute(LOGIN_USER, session.realName());
        request.setAttribute(LOGIN_USERNAME, session.username());
        request.setAttribute(LOGIN_ROLE, session.role());
        return true;
    }
}
