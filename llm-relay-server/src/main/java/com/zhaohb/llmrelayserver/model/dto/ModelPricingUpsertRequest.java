package com.zhaohb.llmrelayserver.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ModelPricingUpsertRequest {
    @NotBlank
    private String model;
    private String provider;
    @NotNull
    private BigDecimal inputPricePer1k;
    @NotNull
    private BigDecimal outputPricePer1k;
}

