package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志：记录登录、借书、还书、图书/读者的增删改等关键操作，便于追溯与审计。
 * 对应任务书“辅助功能模块：日志记录”。
 */
@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人账号（未登录时为匿名） */
    private String username;

    /** 操作人姓名 */
    private String operator;

    /** 操作类型：LOGIN / LOGOUT / BORROW / RETURN / BOOK_ADD / BOOK_UPDATE / BOOK_DELETE / READER_ADD / READER_UPDATE / READER_DELETE */
    private String operation;

    /** 操作内容描述 */
    private String detail;

    /** 操作结果：SUCCESS / FAIL */
    private String result;

    /** 请求方法与接口路径 */
    private String method;

    /** 操作时间 */
    private LocalDateTime createTime;
}
