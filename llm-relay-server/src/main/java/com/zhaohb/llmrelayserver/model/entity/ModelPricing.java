package com.zhaohb.llmrelayserver.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model_pricing")
public class ModelPricing extends BaseEntity {
    @TableId
    private Long id;
    private String model;
    private String provider;
    private BigDecimal inputPricePer1k;
    private BigDecimal outputPricePer1k;
    private String currency;
    private Integer status;
}

