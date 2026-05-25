package com.zhaohb.llmrelayserver.service;

public interface ApiKeyGuardService {
    void checkAndConsume(Long apiKeyId);
}

