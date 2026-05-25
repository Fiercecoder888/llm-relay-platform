package com.zhaohb.llmrelayserver.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("api_key_policy")
public class ApiKeyPolicy extends BaseEntity {
    @TableId
    private Long id;
    private Long apiKeyId;
    private Integer dailyLimit;
    private Integer monthlyLimit;
    private Integer rpmLimit;
}

