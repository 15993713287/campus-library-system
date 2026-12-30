package com.example.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.library.dto.BorrowDTO;
import com.example.library.vo.BorrowRecordVO;

import java.util.Map;

public interface BorrowService {

    /** 借书：校验读者、库存、上限后扣库存并生成在借记录 */
    void borrow(BorrowDTO dto, String username, String operator);

    /** 还书：记录置为已归还并回补库存（可重复点击也只生效一次） */
    void returnBook(Long recordId, String username, String operator);

    /** 借阅记录查询（分页 + 多条件） */
    IPage<BorrowRecordVO> page(int pageNo, int pageSize, Map<String, Object> query);
}
