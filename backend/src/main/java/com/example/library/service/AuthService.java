package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.common.BusinessException;
import com.example.library.dto.LoginDTO;
import com.example.library.entity.SysUser;
import com.example.library.mapper.SysUserMapper;
import com.example.library.service.OperationLogService;
import com.example.library.util.TokenStore;
import com.example.library.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

/**
 * 登录业务：密码以 MD5 摘要比对，成功后签发 token，并记录登录日志。
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final TokenStore tokenStore;
    private final OperationLogService operationLogService;

    public LoginVO login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null) {
            operationLogService.record(dto.getUsername(), dto.getUsername(), "LOGIN", "账号不存在", "FAIL", "POST /auth/login");
            throw new BusinessException("账号不存在");
        }
        String md5 = DigestUtils.md5DigestAsHex(dto.getPassword().getBytes());
        if (!md5.equalsIgnoreCase(user.getPassword())) {
            operationLogService.record(user.getUsername(), user.getRealName(), "LOGIN", "密码错误", "FAIL", "POST /auth/login");
            throw new BusinessException("密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            operationLogService.record(user.getUsername(), user.getRealName(), "LOGIN", "账号已被禁用", "FAIL", "POST /auth/login");
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        LoginVO vo = new LoginVO();
        vo.setToken(tokenStore.create(user.getUsername(), user.getRealName(), user.getRole()));
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        operationLogService.record(user.getUsername(), user.getRealName(), "LOGIN", "登录成功", "SUCCESS", "POST /auth/login");
        return vo;
    }

    public void logout(String username, String realName, String token) {
        tokenStore.remove(token);
        operationLogService.record(username, realName, "LOGOUT", "退出登录", "SUCCESS", "POST /auth/logout");
    }
}
