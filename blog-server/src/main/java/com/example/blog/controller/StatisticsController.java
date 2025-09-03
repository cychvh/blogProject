package com.example.blog.controller;

import com.example.blog.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*", maxAge = 3600)
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @GetMapping("/blog")
    public ResponseEntity<?> getBlogStatistics() {
        try {
            return ResponseEntity.ok(statisticsService.getBlogStatistics());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("获取统计数据失败");
        }
    }
    
    @GetMapping("/trend")
    public ResponseEntity<?> getBlogTrend() {
        try {
            return ResponseEntity.ok(statisticsService.getBlogTrend());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("获取趋势数据失败");
        }
    }
}
