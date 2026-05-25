package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.mapper.UserAccountMapper;
import com.zhaohb.llmrelayserver.model.entity.UserAccount;
import com.zhaohb.llmrelayserver.service.AccountLedgerService;
import com.zhaohb.llmrelayserver.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UserAccountServiceImpl extends ServiceImpl<UserAccountMapper, UserAccount> implements UserAccountService {
    private final AccountLedgerService accountLedgerService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccount ensureAccount(Long userId) {
        UserAccount account = getOne(new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getUserId, userId));
        if (account != null) return account;
        account = new UserAccount();
        account.setUserId(userId);
        account.setBalance(new BigDecimal("20.000000"));
        account.setCurrency("USD");
        save(account);
        return account;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductBalance(Long userId, BigDecimal cost) {
        deductBalance(userId, cost, "SYSTEM", "", "自动扣费");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccount addBalance(Long userId, BigDecimal amount) {
        return addBalance(userId, amount, "SYSTEM", "", "管理员充值");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductBalance(Long userId, BigDecimal cost, String referenceType, String referenceId, String note) {
        if (cost == null || cost.compareTo(BigDecimal.ZERO) <= 0) return;
        UserAccount account = ensureAccount(userId);
        BigDecimal before = account.getBalance();
        if (before.compareTo(cost) < 0) throw new BizException(402, "余额不足");
        BigDecimal after = before.subtract(cost);
        account.setBalance(after);
        updateById(account);
        accountLedgerService.record(userId, "DEBIT", cost.negate(), before, after, referenceType, referenceId, note);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccount addBalance(Long userId, BigDecimal amount, String referenceType, String referenceId, String note) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) throw new BizException(400, "充值金额必须大于0");
        UserAccount account = ensureAccount(userId);
        BigDecimal before = account.getBalance();
        BigDecimal after = before.add(amount);
        account.setBalance(after);
        updateById(account);
        accountLedgerService.record(userId, "CREDIT", amount, before, after, referenceType, referenceId, note);
        return account;
    }
}

