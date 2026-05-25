package com.zhaohb.llmrelayserver.model.vo.metrics;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ModelMetricsVO {
    private String model;
    private long totalRequests;
    private long successRequests;
    private BigDecimal totalCost;
    private long totalTokens;
}

