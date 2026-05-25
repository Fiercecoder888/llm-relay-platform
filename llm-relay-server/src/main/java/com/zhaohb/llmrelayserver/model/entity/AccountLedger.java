package com.zhaohb.llmrelayserver.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("account_ledger")
public class AccountLedger extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private String changeType;
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String referenceType;
    private String referenceId;
    private String note;
}

