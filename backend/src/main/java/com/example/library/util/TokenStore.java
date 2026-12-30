package com.example.library.util;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简易登录态存储（本项目仅单机演示，没有引入 Redis/JWT）
 * 登录成功后生成一个随机 token，放在内存 Map 里；前端每次请求把 token 放在请求头 Authorization 中。
 * 特点：实现简单、可读；缺点：服务重启后需要重新登录（答辩时如实说明即可）。
 */
@Component
public class TokenStore {

    /** 登录有效期：12 小时 */
    private static final long EXPIRE_MILLIS = 12L * 60 * 60 * 1000;

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public String create(String username, String realName, String role) {
        String token = UUID.randomUUID().toString().replace("-", "");
        sessions.put(token, new Session(username, realName, role, System.currentTimeMillis() + EXPIRE_MILLIS));
        return token;
    }

    /** 取不到或已过期都返回 null */
    public Session get(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        Session session = sessions.get(token);
        if (session == null) {
            return null;
        }
        if (session.expireAt() < System.currentTimeMillis()) {
            sessions.remove(token);
            return null;
        }
        return session;
    }

    public void remove(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    public record Session(String username, String realName, String role, long expireAt) {
    }
}
