package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.entity.OperationLog;
import com.example.library.mapper.OperationLogMapper;
import com.example.library.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    /**
     * 日志统一用独立事务写入（REQUIRES_NEW）：
     * 业务失败时外层的借书/新增等事务会回滚，如果日志加入同一个事务，
     * catch 里写入的 FAIL 日志也会被一起回滚，导致“失败操作查不到日志”。
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void record(String username, String operator, String operation, String detail, String result, String method) {
        OperationLog log = new OperationLog();
        log.setUsername(username);
        log.setOperator(operator);
        log.setOperation(operation);
        log.setDetail(detail);
        log.setResult(result);
        log.setMethod(method);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }

    @Override
    public IPage<OperationLog> page(int pageNo, int pageSize, String operation, String result, String keyword) {
        Page<OperationLog> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(operation), OperationLog::getOperation, operation)
                .eq(StringUtils.hasText(result), OperationLog::getResult, result)
                .and(StringUtils.hasText(keyword), q -> q.like(OperationLog::getOperator, keyword)
                        .or().like(OperationLog::getDetail, keyword)
                        .or().like(OperationLog::getUsername, keyword))
                .orderByDesc(OperationLog::getId);
        return operationLogMapper.selectPage(page, wrapper);
    }
}
