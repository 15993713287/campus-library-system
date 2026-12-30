package com.example.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.entity.OperationLog;

/** 操作日志服务：记录关键操作，并提供分页查询 */
public interface OperationLogService {

    /** 记录一条操作日志（失败也记录，便于排查） */
    void record(String username, String operator, String operation, String detail, String result, String method);

    /** 分页查询操作日志（可按操作类型、结果、关键字过滤） */
    IPage<OperationLog> page(int pageNo, int pageSize, String operation, String result, String keyword);
}
