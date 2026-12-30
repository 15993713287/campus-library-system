package com.example.library.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.library.entity.BorrowRecord;
import com.example.library.vo.BorrowRecordVO;
import com.example.library.vo.HotBookVO;
import com.example.library.vo.TrendVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /** 借阅记录分页查询（三表关联：记录 + 图书 + 读者），SQL 见 resources/mapper/BorrowRecordMapper.xml */
    IPage<BorrowRecordVO> selectRecordPage(IPage<BorrowRecordVO> page, @Param("q") Map<String, Object> query);

    /** 借阅排行：借阅次数最多的图书 */
    List<HotBookVO> selectHotBooks(@Param("limit") int limit);

    /** 最近 N 天每天的借出数量（没有借出的日期由 Java 补 0） */
    List<TrendVO> selectBorrowTrend(@Param("days") int days);

    /** 某个读者当前在借数量 */
    int countBorrowingByReader(@Param("readerId") Long readerId);

    /** 某本图书当前在借数量 */
    int countBorrowingByBook(@Param("bookId") Long bookId);

    /** 该读者是否已借这本书且尚未归还（>0 表示不可再借） */
    @Select("SELECT COUNT(*) FROM borrow_record WHERE reader_id = #{readerId} AND book_id = #{bookId} AND status = 0")
    int countBorrowingByReaderAndBook(@Param("readerId") Long readerId, @Param("bookId") Long bookId);

    /** 借阅记录总数（用于“有记录不允许删除图书/读者”的判断） */
    @Select("SELECT COUNT(*) FROM borrow_record WHERE book_id = #{bookId}")
    int countByBook(@Param("bookId") Long bookId);

    @Select("SELECT COUNT(*) FROM borrow_record WHERE reader_id = #{readerId}")
    int countByReader(@Param("readerId") Long readerId);
}
