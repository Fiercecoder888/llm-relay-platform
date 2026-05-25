package com.zhaohb.llmrelayserver.controller;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.model.vo.metrics.DailyMetricsVO;
import com.zhaohb.llmrelayserver.model.vo.metrics.MetricsOverviewVO;
import com.zhaohb.llmrelayserver.model.vo.metrics.ModelMetricsVO;
import com.zhaohb.llmrelayserver.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/metrics")
@RequiredArgsConstructor
public class MetricsController {
    private final MetricsService metricsService;

    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MetricsOverviewVO> overview(@RequestParam(defaultValue = "7") int days) {
        return ApiResponse.success(metricsService.overview(days));
    }

    @GetMapping("/daily")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<DailyMetricsVO>> daily(@RequestParam(defaultValue = "7") int days) {
        return ApiResponse.success(metricsService.daily(days));
    }

    @GetMapping("/models")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ModelMetricsVO>> models(
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ApiResponse.success(metricsService.models(days, limit));
    }
}

