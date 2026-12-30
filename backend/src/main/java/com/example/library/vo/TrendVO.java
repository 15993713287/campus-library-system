package com.example.library.vo;

import lombok.Data;

/** 借阅趋势的一天 */
@Data
public class TrendVO {

    /** 形如 12-29 */
    private String day;
    /** 当天借出册数 */
    private Integer num;
}
