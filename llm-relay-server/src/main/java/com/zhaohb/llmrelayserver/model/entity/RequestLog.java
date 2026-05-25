package com.zhaohb.llmrelayserver.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("request_log")
public class RequestLog extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private Long apiKeyId;
    private Long channelId;
    private String model;
    private String requestPath;
    private Integer success;
    private Long latencyMs;
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
    private BigDecimal estimatedCost;
    private String errorMessage;
}

