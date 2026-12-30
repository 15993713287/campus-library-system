package com.example.library.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private String username;
    private String realName;
    /** 角色：ADMIN 管理员 / READER 普通用户 */
    private String role;
}
