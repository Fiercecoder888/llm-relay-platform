package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.model.entity.AccountLedger;

import java.math.BigDecimal;

public interface AccountLedgerService extends IService<AccountLedger> {
    void record(Long userId, String changeType, BigDecimal amount, BigDecimal before, BigDecimal after, String referenceType, String referenceId, String note);

    PageResult<AccountLedger> pageByUser(Long userId, long current, long size);
}

