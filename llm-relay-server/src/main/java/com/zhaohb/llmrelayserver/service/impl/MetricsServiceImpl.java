package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.model.vo.metrics.DailyMetricsVO;
import com.zhaohb.llmrelayserver.model.vo.metrics.MetricsOverviewVO;
import com.zhaohb.llmrelayserver.model.vo.metrics.ModelMetricsVO;
import com.zhaohb.llmrelayserver.service.MetricsService;
import com.zhaohb.llmrelayserver.service.RequestLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetricsServiceImpl implements MetricsService {
    private final RequestLogService requestLogService;

    @Override
    public MetricsOverviewVO overview(int days) {
        List<RequestLog> logs = loadRange(days);
        return buildOverview(logs);
    }

    @Override
    public List<DailyMetricsVO> daily(int days) {
        List<RequestLog> logs = loadRange(days);
        Map<LocalDate, List<RequestLog>> grouped = logs.stream()
                .collect(Collectors.groupingBy(i -> i.getCreatedAt().toLocalDate()));
        List<DailyMetricsVO> result = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            List<RequestLog> dayLogs = grouped.getOrDefault(day, List.of());
            result.add(new DailyMetricsVO(
                    day.toString(),
                    dayLogs.size(),
                    dayLogs.stream().filter(i2 -> i2.getSuccess() != null && i2.getSuccess() == 1).count(),
                    dayLogs.stream().map(i2 -> i2.getEstimatedCost() == null ? BigDecimal.ZERO : i2.getEstimatedCost())
                            .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(6, RoundingMode.HALF_UP),
                    dayLogs.stream().mapToLong(i2 -> i2.getTotalTokens() == null ? 0 : i2.getTotalTokens()).sum()
            ));
        }
        return result;
    }

    @Override
    public List<ModelMetricsVO> models(int days, int limit) {
        List<RequestLog> logs = loadRange(days);
        return logs.stream()
                .collect(Collectors.groupingBy(RequestLog::getModel))
                .entrySet()
                .stream()
                .map(e -> {
                    List<RequestLog> items = e.getValue();
                    return new ModelMetricsVO(
                            e.getKey(),
                            items.size(),
                            items.stream().filter(i -> i.getSuccess() != null && i.getSuccess() == 1).count(),
                            items.stream().map(i -> i.getEstimatedCost() == null ? BigDecimal.ZERO : i.getEstimatedCost())
                                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(6, RoundingMode.HALF_UP),
                            items.stream().mapToLong(i -> i.getTotalTokens() == null ? 0 : i.getTotalTokens()).sum()
                    );
                })
                .sorted(Comparator.comparingLong(ModelMetricsVO::getTotalRequests).reversed())
                .limit(Math.max(limit, 1))
                .toList();
    }

    private List<RequestLog> loadRange(int days) {
        int realDays = Math.max(days, 1);
        LocalDateTime start = LocalDate.now().minusDays(realDays - 1).atStartOfDay();
        return requestLogService.list(new LambdaQueryWrapper<RequestLog>()
                .ge(RequestLog::getCreatedAt, start));
    }

    private MetricsOverviewVO buildOverview(List<RequestLog> logs) {
        long total = logs.size();
        long success = logs.stream().filter(i -> i.getSuccess() != null && i.getSuccess() == 1).count();
        BigDecimal totalCost = logs.stream()
                .map(i -> i.getEstimatedCost() == null ? BigDecimal.ZERO : i.getEstimatedCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(6, RoundingMode.HALF_UP);
        long totalTokens = logs.stream().mapToLong(i -> i.getTotalTokens() == null ? 0 : i.getTotalTokens()).sum();
        long avgLatency = total == 0 ? 0 : (long) logs.stream().mapToLong(i -> i.getLatencyMs() == null ? 0 : i.getLatencyMs()).average().orElse(0);
        BigDecimal successRate = total == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(success).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
        return new MetricsOverviewVO(total, success, successRate, totalCost, totalTokens, avgLatency);
    }
}

