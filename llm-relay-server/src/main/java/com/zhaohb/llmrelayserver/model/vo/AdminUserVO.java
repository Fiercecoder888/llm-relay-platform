package com.zhaohb.llmrelayserver.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class AdminUserVO {
    private Long id;
    private String username;
    private String nickname;
    private Integer status;
    private BigDecimal balance;
    private String currency;
}

