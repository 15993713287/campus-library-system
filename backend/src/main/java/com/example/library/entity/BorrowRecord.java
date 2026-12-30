package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 借阅记录（借书流水，不允许修改和删除，保证可追溯） */
@Data
@TableName("borrow_record")
public class BorrowRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bookId;

    private Long readerId;

    private LocalDate borrowDate;

    private LocalDate dueDate;

    /** 未归还时为 null */
    private LocalDate returnDate;

    /** 0 在借 1 已归还 */
    private Integer status;

    private String operator;

    private LocalDateTime createTime;
}
