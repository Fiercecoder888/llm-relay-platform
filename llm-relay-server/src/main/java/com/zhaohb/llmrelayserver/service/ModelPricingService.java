package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.model.entity.ModelPricing;

public interface ModelPricingService extends IService<ModelPricing> {
    ModelPricing getActivePricing(String model);
}

