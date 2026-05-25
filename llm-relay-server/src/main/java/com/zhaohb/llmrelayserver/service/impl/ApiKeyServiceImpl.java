package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.mapper.ApiKeyMapper;
import com.zhaohb.llmrelayserver.model.entity.ApiKey;
import com.zhaohb.llmrelayserver.model.vo.ApiKeyCreateResponse;
import com.zhaohb.llmrelayserver.service.ApiKeyPolicyService;
import com.zhaohb.llmrelayserver.service.ApiKeyService;
import com.zhaohb.llmrelayserver.util.ApiKeyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiKeyServiceImpl extends ServiceImpl<ApiKeyMapper, ApiKey> implements ApiKeyService {
    private final ApiKeyPolicyService apiKeyPolicyService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiKeyCreateResponse createKey(Long userId, String name) {
        String rawKey = ApiKeyUtils.generateRawKey();
        String keyPrefix = rawKey.substring(0, 12);
        ApiKey entity = new ApiKey();
        entity.setUserId(userId);
        entity.setName(name);
        entity.setKeyPrefix(keyPrefix);
        entity.setKeyHash(ApiKeyUtils.sha256(rawKey));
        entity.setStatus(1);
        save(entity);
        apiKeyPolicyService.ensureDefault(entity.getId());
        return new ApiKeyCreateResponse(entity.getId(), name, rawKey, keyPrefix);
    }

    @Override
    public List<ApiKey> listByUserId(Long userId) {
        return list(new LambdaQueryWrapper<ApiKey>()
                .eq(ApiKey::getUserId, userId)
                .orderByDesc(ApiKey::getCreatedAt));
    }

    @Override
    public void disableKey(Long userId, Long keyId) {
        ApiKey key = checkOwnership(userId, keyId);
        key.setStatus(0);
        updateById(key);
    }

    @Override
    public ApiKey verifyRawKey(String rawKey) {
        String hash = ApiKeyUtils.sha256(rawKey);
        return getOne(new LambdaQueryWrapper<ApiKey>()
                .eq(ApiKey::getKeyHash, hash)
                .eq(ApiKey::getStatus, 1));
    }

    @Override
    public ApiKey checkOwnership(Long userId, Long keyId) {
        ApiKey key = getById(keyId);
        if (key == null || !key.getUserId().equals(userId)) {
            throw new BizException(404, "API Key 不存在");
        }
        return key;
    }
}
