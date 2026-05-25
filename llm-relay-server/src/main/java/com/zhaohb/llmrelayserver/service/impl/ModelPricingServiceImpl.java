package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.mapper.ModelPricingMapper;
import com.zhaohb.llmrelayserver.model.entity.ModelPricing;
import com.zhaohb.llmrelayserver.service.ModelPricingService;
import org.springframework.stereotype.Service;

@Service
public class ModelPricingServiceImpl extends ServiceImpl<ModelPricingMapper, ModelPricing> implements ModelPricingService {
    @Override
    public ModelPricing getActivePricing(String model) {
        return getOne(new LambdaQueryWrapper<ModelPricing>()
                .eq(ModelPricing::getModel, model)
                .eq(ModelPricing::getStatus, 1));
    }
}

