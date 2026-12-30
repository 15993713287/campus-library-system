package com.example.library.common;

import com.example.library.interceptor.LoginInterceptor;
import jakarta.servlet.http.HttpServletRequest;

/** 权限校验工具：根据当前登录角色判断是否允许访问管理类接口 */
public class PermissionUtil {

    /** 管理员角色 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 是否为管理员 */
    public static boolean isAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute(LoginInterceptor.LOGIN_ROLE);
        return ROLE_ADMIN.equals(role);
    }

    /** 非管理员访问管理接口时抛异常 */
    public static void requireAdmin(HttpServletRequest request) {
        if (!isAdmin(request)) {
            throw new BusinessException("当前角色无操作权限，请使用管理员账号");
        }
    }
}
