package com.example.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.entity.Book;

import java.util.List;

public interface BookService {

    /** 分页 + 条件查询（关键字匹配书名/作者/ISBN） */
    IPage<Book> page(int pageNo, int pageSize, String keyword, String category, Integer status);

    Book getById(Long id);

    void save(Book book, String username, String operator);

    void update(Book book, String username, String operator);

    void delete(Long id, String username, String operator);

    /** 借书页下拉用：只返回“已上架且还有可借”的图书 */
    List<Book> availableOptions();

    List<String> categories();
}
