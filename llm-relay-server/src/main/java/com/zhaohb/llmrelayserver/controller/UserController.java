package com.zhaohb.llmrelayserver.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.mapper.SysRoleMapper;
import com.zhaohb.llmrelayserver.mapper.SysUserRoleMapper;
import com.zhaohb.llmrelayserver.model.dto.AdminAdjustBalanceRequest;
import com.zhaohb.llmrelayserver.model.dto.AdminCreateUserRequest;
import com.zhaohb.llmrelayserver.model.entity.AccountLedger;
import com.zhaohb.llmrelayserver.model.entity.ApiKey;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.model.entity.SysRole;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.model.entity.SysUserRole;
import com.zhaohb.llmrelayserver.model.entity.UserAccount;
import com.zhaohb.llmrelayserver.model.vo.AdminUserVO;
import com.zhaohb.llmrelayserver.model.vo.UserUsageStatsVO;
import com.zhaohb.llmrelayserver.service.AccountLedgerService;
import com.zhaohb.llmrelayserver.service.ApiKeyService;
import com.zhaohb.llmrelayserver.service.RequestLogService;
import com.zhaohb.llmrelayserver.service.SysUserService;
import com.zhaohb.llmrelayserver.service.UserAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {
    private final SysUserService sysUserService;
    private final UserAccountService userAccountService;
    private final AccountLedgerService accountLedgerService;
    private final RequestLogService requestLogService;
    private final ApiKeyService apiKeyService;
    private final PasswordEncoder passwordEncoder;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<AdminUserVO>> list() {
        List<SysUser> users = sysUserService.list();
        List<AdminUserVO> vos = users.stream().map(u -> {
            UserAccount account = userAccountService.ensureAccount(u.getId());
            return new AdminUserVO(u.getId(), u.getUsername(), u.getNickname(), u.getStatus(), account.getBalance(), account.getCurrency());
        }).toList();
        return ApiResponse.success(vos);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AdminUserVO> create(@RequestBody @Valid AdminCreateUserRequest request) {
        if (sysUserService.findByUsername(request.getUsername()) != null) throw new BizException(400, "用户名已存在");
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setStatus(1);
        sysUserService.save(user);
        bindUserRole(user.getId());
        UserAccount account = userAccountService.ensureAccount(user.getId());
        return ApiResponse.success(new AdminUserVO(user.getId(), user.getUsername(), user.getNickname(), user.getStatus(), account.getBalance(), account.getCurrency()));
    }

    @PostMapping("/{id}/recharge")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserAccount> recharge(@PathVariable Long id, @RequestBody @Valid AdminAdjustBalanceRequest request) {
        if (sysUserService.getById(id) == null) throw new BizException(404, "用户不存在");
        return ApiResponse.success(userAccountService.addBalance(id, request.getAmount(), "ADMIN_RECHARGE", String.valueOf(id), "管理员充值"));
    }

    @GetMapping("/{id}/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserUsageStatsVO> stats(@PathVariable Long id, @RequestParam(defaultValue = "30") int days) {
        if (sysUserService.getById(id) == null) throw new BizException(404, "用户不存在");
        LocalDateTime start = LocalDateTime.now().minusDays(Math.max(days, 1));
        List<RequestLog> logs = requestLogService.list(new LambdaQueryWrapper<RequestLog>()
                .eq(RequestLog::getUserId, id).ge(RequestLog::getCreatedAt, start));
        long total = logs.size();
        long success = logs.stream().filter(i -> i.getSuccess() != null && i.getSuccess() == 1).count();
        BigDecimal cost = logs.stream().map(i -> i.getEstimatedCost() == null ? BigDecimal.ZERO : i.getEstimatedCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(6, RoundingMode.HALF_UP);
        long tokens = logs.stream().mapToLong(i -> i.getTotalTokens() == null ? 0 : i.getTotalTokens()).sum();
        long avgLatency = total == 0 ? 0 : (long) logs.stream().mapToLong(i -> i.getLatencyMs() == null ? 0 : i.getLatencyMs()).average().orElse(0);
        BigDecimal rate = total == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(success).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
        return ApiResponse.success(new UserUsageStatsVO(id, total, success, rate, cost, tokens, avgLatency));
    }

    @GetMapping("/{id}/ledger")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResult<AccountLedger>> ledger(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size
    ) {
        if (sysUserService.getById(id) == null) throw new BizException(404, "用户不存在");
        return ApiResponse.success(accountLedgerService.pageByUser(id, current, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        if (user == null) throw new BizException(404, "用户不存在");
        UserAccount account = userAccountService.ensureAccount(id);
        return ApiResponse.success(Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "nickname", user.getNickname(),
                "status", user.getStatus(),
                "balance", account.getBalance(),
                "currency", account.getCurrency(),
                "createdAt", user.getCreatedAt()
        ));
    }

    @GetMapping("/{id}/keys")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ApiKey>> keys(@PathVariable Long id) {
        if (sysUserService.getById(id) == null) throw new BizException(404, "用户不存在");
        List<ApiKey> list = apiKeyService.listByUserId(id);
        list.forEach(k -> k.setKeyHash(null));
        return ApiResponse.success(list);
    }

    private void bindUserRole(Long userId) {
        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "ROLE_USER"));
        if (role == null) {
            role = new SysRole();
            role.setRoleCode("ROLE_USER");
            role.setRoleName("普通用户");
            role.setStatus(1);
            sysRoleMapper.insert(role);
        }
        SysUserRole existing = sysUserRoleMapper.selectOne(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId).eq(SysUserRole::getRoleId, role.getId()));
        if (existing == null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(role.getId());
            sysUserRoleMapper.insert(userRole);
        }
    }
}

