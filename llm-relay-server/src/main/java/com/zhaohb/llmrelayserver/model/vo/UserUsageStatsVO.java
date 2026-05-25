package com.zhaohb.llmrelayserver.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class UserUsageStatsVO {
    private Long userId;
    private long totalRequests;
    private long successRequests;
    private BigDecimal successRate;
    private BigDecimal totalCost;
    private long totalTokens;
    private long avgLatencyMs;
}

