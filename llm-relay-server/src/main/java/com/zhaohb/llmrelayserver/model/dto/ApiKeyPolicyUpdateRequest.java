package com.zhaohb.llmrelayserver.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApiKeyPolicyUpdateRequest {
    @NotNull
    @Min(1)
    private Integer dailyLimit;
    @NotNull
    @Min(1)
    private Integer monthlyLimit;
    @NotNull
    @Min(1)
    private Integer rpmLimit;
}

