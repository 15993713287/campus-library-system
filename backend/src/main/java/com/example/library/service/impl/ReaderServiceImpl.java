package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.BusinessException;
import com.example.library.entity.Reader;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.ReaderMapper;
import com.example.library.service.OperationLogService;
import com.example.library.service.ReaderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReaderServiceImpl implements ReaderService {

    private final ReaderMapper readerMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final OperationLogService operationLogService;

    @Override
    public IPage<Reader> page(int pageNo, int pageSize, String keyword, Integer status) {
        Page<Reader> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Reader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, Reader::getStatus, status)
                .and(StringUtils.hasText(keyword), q -> q.like(Reader::getName, keyword)
                        .or().like(Reader::getReaderNo, keyword)
                        .or().like(Reader::getDepartment, keyword))
                .orderByDesc(Reader::getId);
        return readerMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Reader reader, String username, String operator) {
        try {
            Long same = readerMapper.selectCount(new LambdaQueryWrapper<Reader>().eq(Reader::getReaderNo, reader.getReaderNo()));
            if (same != null && same > 0) {
                throw new BusinessException("借书证号「" + reader.getReaderNo() + "」已存在");
            }
            reader.setId(null);
            if (reader.getStatus() == null) {
                reader.setStatus(1);
            }
            readerMapper.insert(reader);
            operationLogService.record(username, operator, "READER_ADD", "新增读者「" + reader.getName() + "」（证号 " + reader.getReaderNo() + "）", "SUCCESS", "POST /reader");
        } catch (BusinessException e) {
            operationLogService.record(username, operator, "READER_ADD", "新增读者失败：" + e.getMessage(), "FAIL", "POST /reader");
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Reader reader, String username, String operator) {
        try {
            Reader old = readerMapper.selectById(reader.getId());
            if (old == null) {
                throw new BusinessException("读者不存在");
            }
            Long same = readerMapper.selectCount(new LambdaQueryWrapper<Reader>()
                    .eq(Reader::getReaderNo, reader.getReaderNo())
                    .ne(Reader::getId, reader.getId()));
            if (same != null && same > 0) {
                throw new BusinessException("借书证号「" + reader.getReaderNo() + "」已被其他读者占用");
            }
            // 停用前先确认没有未归还的图书，避免“停用了还在借”的脏数据
            if (reader.getStatus() != null && reader.getStatus() == 0) {
                int borrowing = borrowRecordMapper.countBorrowingByReader(reader.getId());
                if (borrowing > 0) {
                    throw new BusinessException("该读者还有 " + borrowing + " 册书未归还，归还后才能停用");
                }
            }
            readerMapper.updateById(reader);
            operationLogService.record(username, operator, "READER_UPDATE", "修改读者「" + reader.getName() + "」", "SUCCESS", "PUT /reader");
        } catch (BusinessException e) {
            operationLogService.record(username, operator, "READER_UPDATE", "修改读者失败：" + e.getMessage(), "FAIL", "PUT /reader");
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String username, String operator) {
        Reader old = readerMapper.selectById(id);
        if (old == null) {
            operationLogService.record(username, operator, "READER_DELETE", "删除读者失败：读者不存在", "FAIL", "DELETE /reader");
            throw new BusinessException("读者不存在或已被删除");
        }
        if (borrowRecordMapper.countByReader(id) > 0) {
            operationLogService.record(username, operator, "READER_DELETE", "删除读者失败：「" + old.getName() + "」已有借阅记录", "FAIL", "DELETE /reader");
            throw new BusinessException("该读者已有借阅记录，删除会破坏历史流水，请改为“停用”");
        }
        readerMapper.deleteById(id);
        operationLogService.record(username, operator, "READER_DELETE", "删除读者「" + old.getName() + "」", "SUCCESS", "DELETE /reader");
    }

    @Override
    public List<Reader> normalOptions() {
        return readerMapper.selectList(new LambdaQueryWrapper<Reader>()
                .eq(Reader::getStatus, 1)
                .orderByAsc(Reader::getReaderNo));
    }
}
