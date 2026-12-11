package com.zhaohb.llmrelayserver.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProviderChannelCreateRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String baseUrl;
    @NotBlank
    private String upstreamApiKey;
    @NotBlank
    private String defaultModel;
    private Integer priority = 100;
}

