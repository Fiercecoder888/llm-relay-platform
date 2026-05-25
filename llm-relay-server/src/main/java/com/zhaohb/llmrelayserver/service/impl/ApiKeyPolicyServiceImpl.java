package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.mapper.ApiKeyMapper;
import com.zhaohb.llmrelayserver.mapper.ApiKeyPolicyMapper;
import com.zhaohb.llmrelayserver.model.dto.ApiKeyPolicyUpdateRequest;
import com.zhaohb.llmrelayserver.model.entity.ApiKey;
import com.zhaohb.llmrelayserver.model.entity.ApiKeyPolicy;
import com.zhaohb.llmrelayserver.service.ApiKeyPolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApiKeyPolicyServiceImpl extends ServiceImpl<ApiKeyPolicyMapper, ApiKeyPolicy> implements ApiKeyPolicyService {
    private final ApiKeyMapper apiKeyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiKeyPolicy ensureDefault(Long apiKeyId) {
        ApiKeyPolicy policy = getByApiKeyId(apiKeyId);
        if (policy != null) {
            return policy;
        }
        policy = new ApiKeyPolicy();
        policy.setApiKeyId(apiKeyId);
        policy.setDailyLimit(1000);
        policy.setMonthlyLimit(30000);
        policy.setRpmLimit(60);
        save(policy);
        return policy;
    }

    @Override
    public ApiKeyPolicy getByApiKeyId(Long apiKeyId) {
        return getOne(new LambdaQueryWrapper<ApiKeyPolicy>().eq(ApiKeyPolicy::getApiKeyId, apiKeyId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiKeyPolicy updatePolicy(Long userId, Long apiKeyId, ApiKeyPolicyUpdateRequest request) {
        ApiKey key = apiKeyMapper.selectById(apiKeyId);
        if (key == null || !key.getUserId().equals(userId)) {
            throw new BizException(404, "API Key 不存在");
        }
        ApiKeyPolicy policy = ensureDefault(apiKeyId);
        policy.setDailyLimit(request.getDailyLimit());
        policy.setMonthlyLimit(request.getMonthlyLimit());
        policy.setRpmLimit(request.getRpmLimit());
        updateById(policy);
        return policy;
    }
}
