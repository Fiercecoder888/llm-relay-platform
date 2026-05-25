package com.zhaohb.llmrelayserver.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("api_key")
public class ApiKey extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private String name;
    private String keyPrefix;
    private String keyHash;
    private Integer status;
}

