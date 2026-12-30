package com.example.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.library.entity.Book;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 图书 Mapper
 * 库存增减全部用“带条件的 update”，把判断和扣减合并成一条原子 SQL，
 * 由数据库行锁保证并发安全，而不是先 select 再 update（那样会有并发问题）。
 */
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 借书时扣减可借库存：只有 available_stock > 0 才会真正更新
     * @return 受影响行数，0 表示库存不足（并发时只会有一个人成功）
     */
    @Update("UPDATE book SET available_stock = available_stock - 1 " +
            "WHERE id = #{id} AND available_stock > 0 AND status = 1")
    int decreaseStock(@Param("id") Long id);

    /**
     * 还书时回补库存：不允许把可借数加到超过馆藏总数
     * @return 受影响行数，0 表示数据异常（可借数已达到上限）
     */
    @Update("UPDATE book SET available_stock = available_stock + 1 " +
            "WHERE id = #{id} AND available_stock < total_stock")
    int increaseStock(@Param("id") Long id);
}
