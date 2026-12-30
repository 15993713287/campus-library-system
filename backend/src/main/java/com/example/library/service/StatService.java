package com.example.library.service;

import com.example.library.vo.HotBookVO;
import com.example.library.vo.StatOverviewVO;
import com.example.library.vo.TrendVO;

import java.util.List;

public interface StatService {

    StatOverviewVO overview();

    List<HotBookVO> hotBooks(int limit);

    /** 最近 days 天的借阅趋势（没有借出的日期补 0，保证图表坐标轴连续） */
    List<TrendVO> trend(int days);
}
