package com.example.library.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：把异常翻译成统一的 Result，前端只需要判断 code
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务规则不满足 */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常：{}", e.getMessage());
        return Result.fail(e.getMessage());
    }

    /** 参数校验失败（@Valid 触发），回显第一条提示 */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<Void> handleValid(BindException e) {
        FieldError first = e.getBindingResult().getFieldError();
        String msg = first == null ? "参数不合法" : first.getDefaultMessage();
        return Result.fail(msg);
    }

    /**
     * 唯一索引冲突（数据库层的最后一道防线）
     * 应用层已经先查一次，只有并发极端情况才会走到这里。
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicate(DuplicateKeyException e) {
        log.warn("唯一约束冲突：{}", e.getMessage());
        if (e.getMessage() != null && e.getMessage().contains("uk_isbn")) {
            return Result.fail("该 ISBN 已登记过，同一本书不能重复登记");
        }
        if (e.getMessage() != null && e.getMessage().contains("uk_reader_no")) {
            return Result.fail("该借书证号已存在");
        }
        if (e.getMessage() != null && e.getMessage().contains("uk_active_borrow")) {
            return Result.fail("该读者已经借了这本书，归还后才能再借");
        }
        return Result.fail("数据重复，请检查编号/账号是否已被占用");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("系统异常", e);
        return Result.fail("系统异常：" + e.getMessage());
    }
}
