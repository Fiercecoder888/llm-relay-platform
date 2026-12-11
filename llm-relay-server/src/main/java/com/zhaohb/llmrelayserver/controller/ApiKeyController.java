package com.zhaohb.llmrelayserver.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.model.dto.ApiKeyCreateRequest;
import com.zhaohb.llmrelayserver.model.dto.ApiKeyPolicyUpdateRequest;
import com.zhaohb.llmrelayserver.model.entity.ApiKey;
import com.zhaohb.llmrelayserver.model.entity.ApiKeyPolicy;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.model.vo.ApiKeyCreateResponse;
import com.zhaohb.llmrelayserver.service.ApiKeyPolicyService;
import com.zhaohb.llmrelayserver.service.ApiKeyService;
import com.zhaohb.llmrelayserver.service.RequestLogService;
import com.zhaohb.llmrelayserver.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/apikeys")
@RequiredArgsConstructor
public class ApiKeyController {
    private final ApiKeyService apiKeyService;
    private final ApiKeyPolicyService apiKeyPolicyService;
    private final SysUserService sysUserService;
    private final RequestLogService requestLogService;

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

    @GetMapping("/{id}/stats")
    public ApiResponse<Map<String, Object>> stats(@PathVariable Long id, Principal principal,
                                                   @RequestParam(defaultValue = "30") int days) {
        Long userId = currentUserId(principal);
        apiKeyService.checkOwnership(userId, id);
        LocalDateTime start = LocalDateTime.now().minusDays(Math.max(days, 1));
        List<RequestLog> logs = requestLogService.list(new LambdaQueryWrapper<RequestLog>()
                .eq(RequestLog::getApiKeyId, id).ge(RequestLog::getCreatedAt, start));
        long total = logs.size();
        long success = logs.stream().filter(l -> l.getSuccess() != null && l.getSuccess() == 1).count();
        BigDecimal cost = logs.stream().map(l -> l.getEstimatedCost() == null ? BigDecimal.ZERO : l.getEstimatedCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(6, RoundingMode.HALF_UP);
        long tokens = logs.stream().mapToLong(l -> l.getTotalTokens() == null ? 0 : l.getTotalTokens()).sum();
        long avgLatency = total == 0 ? 0 : (long) logs.stream().mapToLong(l -> l.getLatencyMs() == null ? 0 : l.getLatencyMs()).average().orElse(0);
        BigDecimal rate = total == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(success).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
        return ApiResponse.success(Map.of(
                "totalRequests", total,
                "successRequests", success,
                "successRate", rate,
                "totalCost", cost,
                "totalTokens", tokens,
                "avgLatencyMs", avgLatency
        ));
    }

    private Long currentUserId(Principal principal) {
        SysUser user = sysUserService.findByUsername(principal.getName());
        return user.getId();
    }
}
