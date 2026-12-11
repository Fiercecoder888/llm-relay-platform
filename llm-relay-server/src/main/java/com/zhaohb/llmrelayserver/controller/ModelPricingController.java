package com.zhaohb.llmrelayserver.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.model.dto.ModelPricingUpsertRequest;
import com.zhaohb.llmrelayserver.model.entity.ModelPricing;
import com.zhaohb.llmrelayserver.service.ModelPricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/model-pricing")
@RequiredArgsConstructor
public class ModelPricingController {
    private final ModelPricingService modelPricingService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ModelPricing>> list() {
        return ApiResponse.success(modelPricingService.list(new LambdaQueryWrapper<ModelPricing>().orderByAsc(ModelPricing::getModel)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> upsert(@RequestBody @Valid ModelPricingUpsertRequest request) {
        ModelPricing pricing = modelPricingService.getOne(new LambdaQueryWrapper<ModelPricing>().eq(ModelPricing::getModel, request.getModel()));
        if (pricing == null) {
            pricing = new ModelPricing();
            pricing.setModel(request.getModel());
            pricing.setProvider(request.getProvider() != null ? request.getProvider() : "Other");
            pricing.setCurrency("USD");
            pricing.setStatus(1);
            pricing.setInputPricePer1k(request.getInputPricePer1k());
            pricing.setOutputPricePer1k(request.getOutputPricePer1k());
            modelPricingService.save(pricing);
        } else {
            pricing.setInputPricePer1k(request.getInputPricePer1k());
            pricing.setOutputPricePer1k(request.getOutputPricePer1k());
            modelPricingService.updateById(pricing);
        }
        return ApiResponse.success();
    }
}

