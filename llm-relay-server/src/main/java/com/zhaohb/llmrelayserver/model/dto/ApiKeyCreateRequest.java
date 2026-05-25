package com.zhaohb.llmrelayserver.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApiKeyCreateRequest {
    @NotBlank(message = "API Key 名称不能为空")
    private String name;
}

