package com.zhaohb.llmrelayserver.controller;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.model.dto.ApiKeyCreateRequest;
import com.zhaohb.llmrelayserver.model.dto.ApiKeyPolicyUpdateRequest;
import com.zhaohb.llmrelayserver.model.entity.ApiKey;
import com.zhaohb.llmrelayserver.model.entity.ApiKeyPolicy;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.model.vo.ApiKeyCreateResponse;
import com.zhaohb.llmrelayserver.service.ApiKeyPolicyService;
import com.zhaohb.llmrelayserver.service.ApiKeyService;
import com.zhaohb.llmrelayserver.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/apikeys")
@RequiredArgsConstructor
public class ApiKeyController {
    private final ApiKeyService apiKeyService;
    private final ApiKeyPolicyService apiKeyPolicyService;
    private final SysUserService sysUserService;

    @PostMapping
    public ApiResponse<ApiKeyCreateResponse> create(@RequestBody @Valid ApiKeyCreateRequest request, Principal principal) {
        Long userId = currentUserId(principal);
        return ApiResponse.success(apiKeyService.createKey(userId, request.getName()));
    }

    @GetMapping
    public ApiResponse<List<ApiKey>> list(Principal principal) {
        Long userId = currentUserId(principal);
        List<ApiKey> list = apiKeyService.listByUserId(userId);
        list.forEach(item -> item.setKeyHash(null));
        return ApiResponse.success(list);
    }

    @PatchMapping("/{id}/disable")
    public ApiResponse<Void> disable(@PathVariable Long id, Principal principal) {
        Long userId = currentUserId(principal);
        apiKeyService.disableKey(userId, id);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/policy")
    public ApiResponse<ApiKeyPolicy> policy(@PathVariable Long id, Principal principal) {
        Long userId = currentUserId(principal);
        apiKeyService.checkOwnership(userId, id);
        return ApiResponse.success(apiKeyPolicyService.ensureDefault(id));
    }

    @PutMapping("/{id}/policy")
    public ApiResponse<ApiKeyPolicy> updatePolicy(
            @PathVariable Long id,
            @RequestBody @Valid ApiKeyPolicyUpdateRequest request,
            Principal principal
    ) {
        Long userId = currentUserId(principal);
        return ApiResponse.success(apiKeyPolicyService.updatePolicy(userId, id, request));
    }

    private Long currentUserId(Principal principal) {
        SysUser user = sysUserService.findByUsername(principal.getName());
        return user.getId();
    }
}
