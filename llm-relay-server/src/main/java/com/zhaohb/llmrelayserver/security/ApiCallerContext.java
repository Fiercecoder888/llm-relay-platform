package com.zhaohb.llmrelayserver.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiCallerContext {
    private Long userId;
    private Long apiKeyId;
    private String callType;
}

