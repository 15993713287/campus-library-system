package com.example.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.common.PermissionUtil;
import com.example.library.common.Result;
import com.example.library.entity.OperationLog;
import com.example.library.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 操作日志查询模块（仅管理员可见） */
@RestController
@RequestMapping("/log")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    /** 分页查询：/api/log/page?pageNo=1&pageSize=10&operation=BORROW&result=SUCCESS&keyword=张三 */
    @GetMapping("/page")
    public Result<IPage<OperationLog>> page(@RequestParam(defaultValue = "1") int pageNo,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) String operation,
                                             @RequestParam(required = false) String result,
                                             @RequestParam(required = false) String keyword,
                                             HttpServletRequest request) {
        PermissionUtil.requireAdmin(request);
        return Result.ok(operationLogService.page(pageNo, pageSize, operation, result, keyword));
    }
}
