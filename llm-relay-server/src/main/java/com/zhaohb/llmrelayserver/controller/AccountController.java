package com.zhaohb.llmrelayserver.controller;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.model.entity.AccountLedger;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.model.entity.UserAccount;
import com.zhaohb.llmrelayserver.service.AccountLedgerService;
import com.zhaohb.llmrelayserver.service.SysUserService;
import com.zhaohb.llmrelayserver.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class AccountController {
    private final SysUserService sysUserService;
    private final UserAccountService userAccountService;
    private final AccountLedgerService accountLedgerService;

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
}

