package com.zhaohb.llmrelayserver.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiKeyCreateResponse {
    private Long id;
    private String name;
    private String apiKey;
    private String keyPrefix;
}

