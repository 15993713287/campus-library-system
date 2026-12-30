package com.example.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.common.PermissionUtil;
import com.example.library.common.Result;
import com.example.library.entity.Reader;
import com.example.library.interceptor.LoginInterceptor;
import com.example.library.service.ReaderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 读者管理模块（增删改仅管理员，查询登录用户均可） */
@RestController
@RequestMapping("/reader")
@RequiredArgsConstructor
public class ReaderController {

    private final ReaderService readerService;

    @GetMapping("/page")
    public Result<IPage<Reader>> page(@RequestParam(defaultValue = "1") int pageNo,
                                      @RequestParam(defaultValue = "10") int pageSize,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status) {
        return Result.ok(readerService.page(pageNo, pageSize, keyword, status));
    }

    @PostMapping
    public Result<Void> add(@RequestBody @Valid Reader reader, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        readerService.save(reader, username, operator);
        return Result.ok("新增成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Valid Reader reader, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        readerService.update(reader, username, operator);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        readerService.delete(id, username, operator);
        return Result.ok("删除成功", null);
    }

    /** 借书页下拉：状态正常的读者 */
    @GetMapping("/options")
    public Result<List<Reader>> options() {
        return Result.ok(readerService.normalOptions());
    }
}
