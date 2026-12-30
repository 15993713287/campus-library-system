package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.BusinessException;
import com.example.library.entity.Book;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.service.BookService;
import com.example.library.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final OperationLogService operationLogService;

    @Override
    public IPage<Book> page(int pageNo, int pageSize, String keyword, String category, Integer status) {
        Page<Book> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, Book::getStatus, status)
                .eq(StringUtils.hasText(category), Book::getCategory, category)
                // 关键字三选一命中即可，and(...) 保证外层条件不会被 or 打乱
                .and(StringUtils.hasText(keyword), q -> q.like(Book::getTitle, keyword)
                        .or().like(Book::getAuthor, keyword)
                        .or().like(Book::getIsbn, keyword))
                .orderByDesc(Book::getId);
        return bookMapper.selectPage(page, wrapper);
    }

    @Override
    public Book getById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        return book;
    }

    /**
     * 新增图书
     * 业务规则：同一 ISBN 不可重复登记（应用层先查一次，数据库 uk_isbn 再兜底）
     * 新增时可借数 = 馆藏总数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Book book, String username, String operator) {
        try {
            Long same = bookMapper.selectCount(new LambdaQueryWrapper<Book>().eq(Book::getIsbn, book.getIsbn()));
            if (same != null && same > 0) {
                throw new BusinessException("ISBN「" + book.getIsbn() + "」已登记过，同一本书不能重复登记");
            }
            book.setId(null);
            book.setAvailableStock(book.getTotalStock());
            if (book.getStatus() == null) {
                book.setStatus(1);
            }
            bookMapper.insert(book);
            operationLogService.record(username, operator, "BOOK_ADD", "新增图书《" + book.getTitle() + "》（ISBN " + book.getIsbn() + "）", "SUCCESS", "POST /book");
        } catch (BusinessException e) {
            operationLogService.record(username, operator, "BOOK_ADD", "新增图书失败：" + e.getMessage(), "FAIL", "POST /book");
            throw e;
        }
    }

    /**
     * 修改图书
     * 不允许前端直接改 available_stock：可借数 = 新馆藏总数 - 当前在借数，由后端算。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Book book, String username, String operator) {
        try {
            Book old = bookMapper.selectById(book.getId());
            if (old == null) {
                throw new BusinessException("图书不存在");
            }
            Long same = bookMapper.selectCount(new LambdaQueryWrapper<Book>()
                    .eq(Book::getIsbn, book.getIsbn())
                    .ne(Book::getId, book.getId()));
            if (same != null && same > 0) {
                throw new BusinessException("ISBN「" + book.getIsbn() + "」已被其他图书占用");
            }
            int borrowing = old.getTotalStock() - old.getAvailableStock();
            if (book.getTotalStock() < borrowing) {
                throw new BusinessException("馆藏总数不能小于当前在借册数（在借 " + borrowing + " 册）");
            }
            book.setAvailableStock(book.getTotalStock() - borrowing);
            bookMapper.updateById(book);
            operationLogService.record(username, operator, "BOOK_UPDATE", "修改图书《" + book.getTitle() + "》", "SUCCESS", "PUT /book");
        } catch (BusinessException e) {
            operationLogService.record(username, operator, "BOOK_UPDATE", "修改图书失败：" + e.getMessage(), "FAIL", "PUT /book");
            throw e;
        }
    }

    /**
     * 删除图书：有借阅流水的图书不允许删除，保证记录可追溯；前台应改为“下架”
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String username, String operator) {
        Book old = bookMapper.selectById(id);
        if (old == null) {
            operationLogService.record(username, operator, "BOOK_DELETE", "删除图书失败：图书不存在", "FAIL", "DELETE /book");
            throw new BusinessException("图书不存在或已被删除");
        }
        if (borrowRecordMapper.countByBook(id) > 0) {
            operationLogService.record(username, operator, "BOOK_DELETE", "删除图书失败：《" + old.getTitle() + "》已有借阅记录", "FAIL", "DELETE /book");
            throw new BusinessException("该图书已有借阅记录，删除会破坏历史流水，请改为“下架”");
        }
        bookMapper.deleteById(id);
        operationLogService.record(username, operator, "BOOK_DELETE", "删除图书《" + old.getTitle() + "》", "SUCCESS", "DELETE /book");
    }

    @Override
    public List<Book> availableOptions() {
        return bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, 1)
                .gt(Book::getAvailableStock, 0)
                .orderByAsc(Book::getTitle));
    }

    @Override
    public List<String> categories() {
        List<Object> objs = bookMapper.selectObjs(new QueryWrapper<Book>().select("DISTINCT category"));
        List<String> list = new ArrayList<>();
        for (Object obj : objs) {
            if (Objects.nonNull(obj)) {
                list.add(obj.toString());
            }
        }
        return list;
    }
}
