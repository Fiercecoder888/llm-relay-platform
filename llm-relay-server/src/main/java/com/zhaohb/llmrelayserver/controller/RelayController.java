package com.zhaohb.llmrelayserver.controller;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.model.dto.RelayChatRequest;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.security.ApiCallerContext;
import com.zhaohb.llmrelayserver.security.ApiCallerContextHolder;
import com.zhaohb.llmrelayserver.service.ApiKeyGuardService;
import com.zhaohb.llmrelayserver.service.RelayService;
import com.zhaohb.llmrelayserver.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/relay")
@RequiredArgsConstructor
public class RelayController {
    private final RelayService relayService;
    private final SysUserService sysUserService;
    private final ApiKeyGuardService apiKeyGuardService;

    @PostMapping("/chat/completions")
    public ApiResponse<Map<String, Object>> chatCompletions(@RequestBody @Valid RelayChatRequest request, Principal principal) {
        ApiCallerContext caller = ApiCallerContextHolder.get();
        if (caller != null) {
            if (caller.getApiKeyId() != null) {
                apiKeyGuardService.checkAndConsume(caller.getApiKeyId());
            }
            return ApiResponse.success(relayService.chatCompletions(caller.getUserId(), caller.getApiKeyId(), request));
        }
        if (principal == null) {
            throw new BizException(401, "未登录");
        }
        SysUser user = sysUserService.findByUsername(principal.getName());
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }
        return ApiResponse.success(relayService.chatCompletions(user.getId(), null, request));
    }
}

