package com.zhaohb.llmrelayserver.service;

import com.zhaohb.llmrelayserver.model.dto.RelayChatRequest;

import java.util.Map;

public interface RelayService {
    Map<String, Object> chatCompletions(Long userId, Long apiKeyId, RelayChatRequest request);
}
