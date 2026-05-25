package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.model.dto.ApiKeyPolicyUpdateRequest;
import com.zhaohb.llmrelayserver.model.entity.ApiKeyPolicy;

public interface ApiKeyPolicyService extends IService<ApiKeyPolicy> {
    ApiKeyPolicy ensureDefault(Long apiKeyId);

    ApiKeyPolicy getByApiKeyId(Long apiKeyId);

    ApiKeyPolicy updatePolicy(Long userId, Long apiKeyId, ApiKeyPolicyUpdateRequest request);
}

