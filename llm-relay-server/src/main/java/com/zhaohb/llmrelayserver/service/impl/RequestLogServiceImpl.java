package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.mapper.RequestLogMapper;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.model.vo.RequestLogStatsVO;
import com.zhaohb.llmrelayserver.service.RequestLogService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RequestLogServiceImpl extends ServiceImpl<RequestLogMapper, RequestLog> implements RequestLogService {
    @Override
    public PageResult<RequestLog> pageLogs(long current, long size, String model, Integer success, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<RequestLog> wrapper = new LambdaQueryWrapper<RequestLog>()
                .eq(model != null && !model.isBlank(), RequestLog::getModel, model)
                .eq(success != null, RequestLog::getSuccess, success)
                .ge(start != null, RequestLog::getCreatedAt, start)
                .le(end != null, RequestLog::getCreatedAt, end)
                .orderByDesc(RequestLog::getCreatedAt);
        Page<RequestLog> page = page(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
    }

    @Override
    public RequestLogStatsVO stats(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<RequestLog> wrapper = new LambdaQueryWrapper<RequestLog>()
                .ge(start != null, RequestLog::getCreatedAt, start)
                .le(end != null, RequestLog::getCreatedAt, end);
        List<RequestLog> logs = list(wrapper);
        long total = logs.size();
        long success = logs.stream().filter(i -> i.getSuccess() != null && i.getSuccess() == 1).count();
        BigDecimal cost = logs.stream()
                .map(i -> i.getEstimatedCost() == null ? BigDecimal.ZERO : i.getEstimatedCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long tokens = logs.stream().mapToLong(i -> i.getTotalTokens() == null ? 0 : i.getTotalTokens()).sum();
        long avgLatency = total == 0 ? 0 : (long) logs.stream().mapToLong(i -> i.getLatencyMs() == null ? 0 : i.getLatencyMs()).average().orElse(0);
        BigDecimal rate = total == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(success).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
        return new RequestLogStatsVO(total, success, rate, cost.setScale(6, RoundingMode.HALF_UP), tokens, avgLatency);
    }
}
