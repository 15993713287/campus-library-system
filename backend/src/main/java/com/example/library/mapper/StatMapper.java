package com.example.library.mapper;

import com.example.library.vo.StatOverviewVO;
import org.apache.ibatis.annotations.Select;

/**
 * 统计查询 Mapper：全部是一条 SQL 里的子查询，避免多次往返数据库
 */
public interface StatMapper {

    @Select("""
            SELECT (SELECT COUNT(*) FROM book WHERE status = 1)                                  AS bookKinds,
                   (SELECT IFNULL(SUM(total_stock), 0) FROM book)                                AS bookCopies,
                   (SELECT IFNULL(SUM(available_stock), 0) FROM book)                            AS availableCopies,
                   (SELECT COUNT(*) FROM reader WHERE status = 1)                                AS readerCount,
                   (SELECT COUNT(*) FROM borrow_record WHERE status = 0 AND due_date >= CURDATE()) AS borrowingCount,
                   (SELECT COUNT(*) FROM borrow_record WHERE status = 0 AND due_date < CURDATE())  AS overdueCount,
                   (SELECT COUNT(*) FROM borrow_record WHERE borrow_date = CURDATE())             AS todayBorrowCount
            """)
    StatOverviewVO selectOverview();
}
