package com.example.library.vo;

import lombok.Data;

/** 借阅排行条目 */
@Data
public class HotBookVO {

    private Long bookId;
    private String title;
    private String author;
    private Long borrowCount;
}
