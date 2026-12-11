package com.zhaohb.llmrelayserver.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("provider_channel")
public class ProviderChannel extends BaseEntity {
    @TableId
    private Long id;
    private String name;
    private String baseUrl;
    private String upstreamApiKey;
    private String defaultModel;
    private Integer status;
    private Integer priority;
    private LocalDateTime lastHealthAt;
}

