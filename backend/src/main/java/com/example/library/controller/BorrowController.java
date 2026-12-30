package com.example.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.common.PermissionUtil;
import com.example.library.common.Result;
import com.example.library.dto.BorrowDTO;
import com.example.library.interceptor.LoginInterceptor;
import com.example.library.service.BorrowService;
import com.example.library.vo.BorrowRecordVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/** 借还书 + 借阅记录查询（借还操作仅管理员） */
@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    /** 借书 */
    @PostMapping
    public Result<Void> borrow(@RequestBody @Valid BorrowDTO dto, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        borrowService.borrow(dto, username, operator);
        return Result.ok("借阅成功", null);
    }

    /** 还书：把记录 id 传过来即可 */
    @PostMapping("/return/{id}")
    public Result<Void> returnBook(@PathVariable Long id, HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        String username = (String) request.getAttribute(LoginInterceptor.LOGIN_USERNAME);
        String operator = (String) request.getAttribute(LoginInterceptor.LOGIN_USER);
        borrowService.returnBook(id, username, operator);
        return Result.ok("归还成功", null);
    }

    /**
     * 借阅记录查询：keyword（书名/ISBN/读者名/证号）、state（borrowing/overdue/returned）、
     * bookId、readerId、startDate、endDate
     */
    @GetMapping("/page")
    public Result<IPage<BorrowRecordVO>> page(@RequestParam(defaultValue = "1") int pageNo,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String state,
                                              @RequestParam(required = false) Long bookId,
                                              @RequestParam(required = false) Long readerId,
                                              @RequestParam(required = false) String startDate,
                                              @RequestParam(required = false) String endDate) {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword);
        query.put("state", state);
        query.put("bookId", bookId);
        query.put("readerId", readerId);
        query.put("startDate", startDate);
        query.put("endDate", endDate);
        return Result.ok(borrowService.page(pageNo, pageSize, query));
    }
}
