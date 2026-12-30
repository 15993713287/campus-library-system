package com.example.library.common;

/**
 * 业务异常：由业务规则主动抛出（如“该书已全部借出”“同一 ISBN 不可重复登记”）。
 * 因为继承 RuntimeException，且在 @Transactional 方法内抛出，会触发事务回滚。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
