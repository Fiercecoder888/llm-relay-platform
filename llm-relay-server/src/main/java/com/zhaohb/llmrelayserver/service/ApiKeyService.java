package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.model.entity.ApiKey;
import com.zhaohb.llmrelayserver.model.vo.ApiKeyCreateResponse;

import java.util.List;

public interface ApiKeyService extends IService<ApiKey> {
    ApiKeyCreateResponse createKey(Long userId, String name);

    List<ApiKey> listByUserId(Long userId);

    void disableKey(Long userId, Long keyId);

    ApiKey verifyRawKey(String rawKey);

    ApiKey checkOwnership(Long userId, Long keyId);
}
