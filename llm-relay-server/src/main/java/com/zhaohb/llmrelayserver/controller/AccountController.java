package com.zhaohb.llmrelayserver.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.model.entity.AccountLedger;
import com.zhaohb.llmrelayserver.model.entity.ModelPricing;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.model.entity.UserAccount;
import com.zhaohb.llmrelayserver.service.AccountLedgerService;
import com.zhaohb.llmrelayserver.service.ModelPricingService;
import com.zhaohb.llmrelayserver.service.SysUserService;
import com.zhaohb.llmrelayserver.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class AccountController {
    private final SysUserService sysUserService;
    private final UserAccountService userAccountService;
    private final AccountLedgerService accountLedgerService;
    private final ModelPricingService modelPricingService;

    @GetMapping("/account")
    public ApiResponse<UserAccount> account(Principal principal) {
        SysUser user = sysUserService.findByUsername(principal.getName());
        if (user == null) throw new BizException(401, "用户不存在");
        return ApiResponse.success(userAccountService.ensureAccount(user.getId()));
    }

    @GetMapping("/ledger")
    public ApiResponse<PageResult<AccountLedger>> ledger(
            Principal principal,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size
    ) {
        SysUser user = sysUserService.findByUsername(principal.getName());
        if (user == null) throw new BizException(401, "用户不存在");
        return ApiResponse.success(accountLedgerService.pageByUser(user.getId(), current, size));
    }

    @GetMapping("/models")
    public ApiResponse<List<ModelPricing>> models(
            @RequestParam(required = false) String provider
    ) {
        LambdaQueryWrapper<ModelPricing> qw = new LambdaQueryWrapper<ModelPricing>()
                .eq(ModelPricing::getStatus, 1)
                .orderByAsc(ModelPricing::getModel);
        if (provider != null && !provider.isEmpty()) {
            qw.eq(ModelPricing::getProvider, provider);
        }
        return ApiResponse.success(modelPricingService.list(qw));
    }
}

