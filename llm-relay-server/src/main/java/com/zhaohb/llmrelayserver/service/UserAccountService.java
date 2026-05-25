package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.model.entity.UserAccount;

import java.math.BigDecimal;

public interface UserAccountService extends IService<UserAccount> {
    UserAccount ensureAccount(Long userId);

    void deductBalance(Long userId, BigDecimal cost);

    UserAccount addBalance(Long userId, BigDecimal amount);

    void deductBalance(Long userId, BigDecimal cost, String referenceType, String referenceId, String note);

    UserAccount addBalance(Long userId, BigDecimal amount, String referenceType, String referenceId, String note);
}
