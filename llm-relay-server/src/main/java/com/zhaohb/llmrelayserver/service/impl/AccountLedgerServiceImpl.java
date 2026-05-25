package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.mapper.AccountLedgerMapper;
import com.zhaohb.llmrelayserver.model.entity.AccountLedger;
import com.zhaohb.llmrelayserver.service.AccountLedgerService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AccountLedgerServiceImpl extends ServiceImpl<AccountLedgerMapper, AccountLedger> implements AccountLedgerService {
    @Override
    public void record(Long userId, String changeType, BigDecimal amount, BigDecimal before, BigDecimal after, String referenceType, String referenceId, String note) {
        AccountLedger ledger = new AccountLedger();
        ledger.setUserId(userId);
        ledger.setChangeType(changeType);
        ledger.setAmount(amount);
        ledger.setBalanceBefore(before);
        ledger.setBalanceAfter(after);
        ledger.setReferenceType(referenceType);
        ledger.setReferenceId(referenceId);
        ledger.setNote(note);
        save(ledger);
    }

    @Override
    public PageResult<AccountLedger> pageByUser(Long userId, long current, long size) {
        Page<AccountLedger> page = page(new Page<>(current, size), new LambdaQueryWrapper<AccountLedger>()
                .eq(AccountLedger::getUserId, userId)
                .orderByDesc(AccountLedger::getCreatedAt));
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
    }
}

