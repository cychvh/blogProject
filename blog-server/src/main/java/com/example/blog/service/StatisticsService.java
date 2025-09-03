package com.example.blog.service;

import com.example.blog.repository.BlogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private BlogRepository blogRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    public Map<String, Long> getBlogStatistics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0);

        Map<String, Long> stats = new HashMap<>();
        stats.put("total", blogRepository.count());
        stats.put("monthly", blogRepository.countByCreateTimeAfter(startOfMonth));
        stats.put("today", blogRepository.countByCreateTimeAfter(startOfDay));

        return stats;
    }

    public List<Map<String, Object>> getBlogTrend() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Map<String, Object>> trend = new ArrayList<>();

        // 创建过去30天的日期列表
        for (int i = 0; i < 30; i++) {
            LocalDateTime date = thirtyDaysAgo.plusDays(i);
            LocalDateTime nextDate = date.plusDays(1);

            long count = blogRepository.countByCreateTimeBetween(date, nextDate);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(DATE_FORMATTER));
            dayData.put("count", count);
            trend.add(dayData);
        }

        return trend;
    }
}
