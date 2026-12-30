package com.example.library.controller;

import com.example.library.common.Result;
import com.example.library.service.StatService;
import com.example.library.vo.HotBookVO;
import com.example.library.vo.StatOverviewVO;
import com.example.library.vo.TrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 统计模块 */
@RestController
@RequestMapping("/stat")
@RequiredArgsConstructor
public class StatController {

    private final StatService statService;

    /** 首页概览数字 */
    @GetMapping("/overview")
    public Result<StatOverviewVO> overview() {
        return Result.ok(statService.overview());
    }

    /** 借阅排行 Top N */
    @GetMapping("/hot-books")
    public Result<List<HotBookVO>> hotBooks(@RequestParam(defaultValue = "5") int limit) {
        return Result.ok(statService.hotBooks(limit));
    }

    /** 最近 N 天借阅趋势 */
    @GetMapping("/trend")
    public Result<List<TrendVO>> trend(@RequestParam(defaultValue = "7") int days) {
        return Result.ok(statService.trend(days));
    }
}
