package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.BusinessException;
import com.example.library.dto.BorrowDTO;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.Reader;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.ReaderMapper;
import com.example.library.service.BorrowService;
import com.example.library.service.OperationLogService;
import com.example.library.vo.BorrowRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {

    /** 借期 30 天 */
    private static final int BORROW_DAYS = 30;

    private final BookMapper bookMapper;
    private final ReaderMapper readerMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final OperationLogService operationLogService;

    /**
     * 借书，整体一个事务：
     * 任何一步失败（库存不足、读者超限等）都抛 BusinessException，前面执行过的 update 全部回滚。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void borrow(BorrowDTO dto, String username, String operator) {
        String detail;
        try {
            // 1. 读者校验
            Reader reader = readerMapper.selectById(dto.getReaderId());
            if (reader == null) {
                throw new BusinessException("读者不存在");
            }
            if (reader.getStatus() == null || reader.getStatus() != 1) {
                throw new BusinessException("该读者已停用，不能借书");
            }

            // 2. 图书校验
            Book book = bookMapper.selectById(dto.getBookId());
            if (book == null) {
                throw new BusinessException("图书不存在");
            }
            if (book.getStatus() == null || book.getStatus() != 1) {
                throw new BusinessException("该图书已下架，不能借出");
            }

            // 3. 已在借的书不能重复借（同一读者 + 同一本书 + 未归还）
            if (borrowRecordMapper.countBorrowingByReaderAndBook(dto.getReaderId(), dto.getBookId()) > 0) {
                throw new BusinessException("该读者已借《" + book.getTitle() + "》且尚未归还，同一本书不能重复借阅");
            }

            // 4. 借阅上限
            int borrowing = borrowRecordMapper.countBorrowingByReader(dto.getReaderId());
            if (borrowing >= reader.getMaxBorrow()) {
                throw new BusinessException("该读者当前在借 " + borrowing + " 册，已达到上限 " + reader.getMaxBorrow() + " 册");
            }

            // 5. 原子扣减库存：update ... where available_stock > 0，返回 0 行说明被借光了
            int affected = bookMapper.decreaseStock(dto.getBookId());
            if (affected == 0) {
                throw new BusinessException("《" + book.getTitle() + "》可借册数为 0，已全部借出");
            }

            // 6. 生成在借记录
            LocalDate today = LocalDate.now();
            BorrowRecord record = new BorrowRecord();
            record.setBookId(dto.getBookId());
            record.setReaderId(dto.getReaderId());
            record.setBorrowDate(today);
            record.setDueDate(today.plusDays(BORROW_DAYS));
            record.setStatus(0);
            record.setOperator(operator);
            borrowRecordMapper.insert(record);

            detail = "读者「" + reader.getName() + "」借阅《" + book.getTitle() + "》";
            operationLogService.record(username, operator, "BORROW", detail, "SUCCESS", "POST /borrow");
        } catch (BusinessException e) {
            operationLogService.record(username, operator, "BORROW", "借书失败：" + e.getMessage(), "FAIL", "POST /borrow");
            throw e;
        }
    }

    /**
     * 还书，同样一个事务：
     * 先按 status = 0 的条件更新记录（影响行数为 0 说明已经被还过 / 并发重复提交），再回补库存。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long recordId, String username, String operator) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            operationLogService.record(username, operator, "RETURN", "还书失败：借阅记录不存在", "FAIL", "POST /borrow/return");
            throw new BusinessException("借阅记录不存在");
        }
        if (record.getStatus() != null && record.getStatus() == 1) {
            operationLogService.record(username, operator, "RETURN", "还书失败：记录已归还，请勿重复操作", "FAIL", "POST /borrow/return");
            throw new BusinessException("该记录已归还，请勿重复操作");
        }

        int affected = borrowRecordMapper.update(null, new LambdaUpdateWrapper<BorrowRecord>()
                .eq(BorrowRecord::getId, recordId)
                .eq(BorrowRecord::getStatus, 0)
                .set(BorrowRecord::getStatus, 1)
                .set(BorrowRecord::getReturnDate, LocalDate.now()));
        if (affected == 0) {
            operationLogService.record(username, operator, "RETURN", "还书失败：记录已归还，请勿重复操作", "FAIL", "POST /borrow/return");
            throw new BusinessException("该记录已归还，请勿重复操作");
        }

        // 回补库存，最多回到馆藏总数（防止数据被刷成超卖）
        int back = bookMapper.increaseStock(record.getBookId());
        if (back == 0) {
            operationLogService.record(username, operator, "RETURN", "还书失败：库存回补异常", "FAIL", "POST /borrow/return");
            throw new BusinessException("库存回补失败：可借册数已达馆藏上限，请检查图书数据");
        }
        operationLogService.record(username, operator, "RETURN", "归还记录号 #" + recordId + "，库存已回补", "SUCCESS", "POST /borrow/return");
    }

    @Override
    public IPage<BorrowRecordVO> page(int pageNo, int pageSize, Map<String, Object> query) {
        Page<BorrowRecordVO> page = new Page<>(pageNo, pageSize);
        return borrowRecordMapper.selectRecordPage(page, query);
    }
}
