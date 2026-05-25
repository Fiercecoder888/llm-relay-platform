package com.zhaohb.llmrelayserver.controller;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.model.dto.ProviderChannelCreateRequest;
import com.zhaohb.llmrelayserver.model.entity.ProviderChannel;
import com.zhaohb.llmrelayserver.service.ProviderChannelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/channels")
@RequiredArgsConstructor
public class ProviderChannelController {
    private final ProviderChannelService providerChannelService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ProviderChannel>> list() {
        List<ProviderChannel> list = providerChannelService.list();
        list.forEach(item -> item.setUpstreamApiKey(mask(item.getUpstreamApiKey())));
        return ApiResponse.success(list);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProviderChannel> create(@RequestBody @Valid ProviderChannelCreateRequest request) {
        ProviderChannel channel = new ProviderChannel();
        channel.setName(request.getName());
        channel.setBaseUrl(request.getBaseUrl());
        channel.setUpstreamApiKey(request.getUpstreamApiKey());
        channel.setDefaultModel(request.getDefaultModel());
        channel.setStatus(1);
        providerChannelService.save(channel);
        channel.setUpstreamApiKey(mask(channel.getUpstreamApiKey()));
        return ApiResponse.success(channel);
    }

    @PatchMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> disable(@PathVariable Long id) {
        ProviderChannel channel = providerChannelService.getById(id);
        if (channel == null) {
            throw new BizException(404, "渠道不存在");
        }
        channel.setStatus(0);
        providerChannelService.updateById(channel);
        return ApiResponse.success();
    }

    private String mask(String value) {
        if (value == null || value.length() <= 8) {
            return "****";
        }
        return value.substring(0, 4) + "****" + value.substring(value.length() - 4);
    }
}
