package com.example.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.entity.Reader;

import java.util.List;

public interface ReaderService {

    IPage<Reader> page(int pageNo, int pageSize, String keyword, Integer status);

    void save(Reader reader, String username, String operator);

    void update(Reader reader, String username, String operator);

    void delete(Long id, String username, String operator);

    /** 借书页下拉用：只返回状态正常的读者 */
    List<Reader> normalOptions();
}
