package com.example.library.vo;

import lombok.Data;

/** 首页统计概览 */
@Data
public class StatOverviewVO {

    /** 在架图书种类数 */
    private Long bookKinds;
    /** 馆藏总册数 */
    private Long bookCopies;
    /** 当前可借册数 */
    private Long availableCopies;
    /** 正常状态的读者数 */
    private Long readerCount;
    /** 当前在借（未归还且未逾期）记录数 */
    private Long borrowingCount;
    /** 当前逾期记录数 */
    private Long overdueCount;
    /** 今日借出册数 */
    private Long todayBorrowCount;
}
