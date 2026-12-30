package com.example.library.service.impl;

import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.StatMapper;
import com.example.library.service.StatService;
import com.example.library.vo.HotBookVO;
import com.example.library.vo.StatOverviewVO;
import com.example.library.vo.TrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatServiceImpl implements StatService {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("MM-dd");

    private final StatMapper statMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public StatOverviewVO overview() {
        return statMapper.selectOverview();
    }

    @Override
    public List<HotBookVO> hotBooks(int limit) {
        return borrowRecordMapper.selectHotBooks(limit);
    }

    @Override
    public List<TrendVO> trend(int days) {
        List<TrendVO> dbList = borrowRecordMapper.selectBorrowTrend(days);
        Map<String, Integer> countMap = new HashMap<>();
        for (TrendVO item : dbList) {
            countMap.put(item.getDay(), item.getNum());
        }
        // 从早到晚补齐每一天，图表上不会出现断档
        List<TrendVO> result = new ArrayList<>();
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        for (int i = 0; i < days; i++) {
            String day = start.plusDays(i).format(DAY_FORMAT);
            TrendVO vo = new TrendVO();
            vo.setDay(day);
            vo.setNum(countMap.getOrDefault(day, 0));
            result.add(vo);
        }
        return result;
    }
}
