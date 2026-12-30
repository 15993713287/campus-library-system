package com.example.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.common.PermissionUtil;
import com.example.library.common.Result;
import com.example.library.entity.Book;
import com.example.library.interceptor.LoginInterceptor;
import com.example.library.service.BookService;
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

/** 图书管理模块（增删改仅管理员，查询登录用户均可） */
@RestController
@RequestMapping("/book")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /** 分页查询：/api/book/page?pageNo=1&pageSize=10&keyword=java&category=计算机&status=1 */
    @GetMapping("/page")
    public Result<IPage<Book>> page(@RequestParam(defaultValue = "1") int pageNo,
                                    @RequestParam(defaultValue = "10") int pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String category,
                                    @RequestParam(required = false) Integer status) {
        return Result.ok(bookService.page(pageNo, pageSize, keyword, category, status));
    }

    @GetMapping("/{id}")
    public Result<Book> detail(@PathVariable Long id) {
        return Result.ok(bookService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody @Valid Book book, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        bookService.save(book, username, operator);
        return Result.ok("新增成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Valid Book book, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        bookService.update(book, username, operator);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        bookService.delete(id, username, operator);
        return Result.ok("删除成功", null);
    }

    /** 借书页下拉：可借的图书 */
    @GetMapping("/options")
    public Result<List<Book>> options() {
        return Result.ok(bookService.availableOptions());
    }

    @GetMapping("/categories")
    public Result<List<String>> categories() {
        return Result.ok(bookService.categories());
    }
}
