package com.zhaohb.llmrelayserver.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminAdjustBalanceRequest {
    @NotNull
    private BigDecimal amount;
}

