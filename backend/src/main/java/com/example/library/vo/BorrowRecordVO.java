package com.example.library.vo;

import lombok.Data;

import java.time.LocalDate;

/** 借阅记录列表展示对象（需要图书名、读者名，所以用关联查询而不是直接返回实体） */
@Data
public class BorrowRecordVO {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private String isbn;
    private Long readerId;
    private String readerName;
    private String readerNo;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    /** 0 在借 1 已归还 */
    private Integer status;
    /** 展示用状态：在借 / 已逾期 / 已归还（SQL 中计算） */
    private String stateText;
    /** 逾期天数，未逾期为 0 */
    private Integer overdueDays;
}
