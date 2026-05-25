package com.zhaohb.llmrelayserver.controller;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.model.vo.RequestLogStatsVO;
import com.zhaohb.llmrelayserver.service.RequestLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/admin/request-logs")
@RequiredArgsConstructor
public class RequestLogController {
    private final RequestLogService requestLogService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResult<RequestLog>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer success,
            @RequestParam(required = false) String startAt,
            @RequestParam(required = false) String endAt
    ) {
        return ApiResponse.success(requestLogService.pageLogs(current, size, model, success, parseTime(startAt), parseTime(endAt)));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<RequestLogStatsVO> stats(
            @RequestParam(required = false) String startAt,
            @RequestParam(required = false) String endAt
    ) {
        return ApiResponse.success(requestLogService.stats(parseTime(startAt), parseTime(endAt)));
    }

    private LocalDateTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
