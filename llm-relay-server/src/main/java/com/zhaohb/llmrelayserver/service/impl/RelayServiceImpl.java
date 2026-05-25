package com.zhaohb.llmrelayserver.service.impl;

import com.zhaohb.llmrelayserver.model.dto.RelayChatRequest;
import com.zhaohb.llmrelayserver.model.entity.ModelPricing;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.model.entity.ProviderChannel;
import com.zhaohb.llmrelayserver.service.ModelPricingService;
import com.zhaohb.llmrelayserver.service.ProviderChannelService;
import com.zhaohb.llmrelayserver.service.RequestLogService;
import com.zhaohb.llmrelayserver.service.RelayService;
import com.zhaohb.llmrelayserver.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RelayServiceImpl implements RelayService {
    private final ProviderChannelService providerChannelService;
    private final ModelPricingService modelPricingService;
    private final RequestLogService requestLogService;
    private final UserAccountService userAccountService;
    private final RestClient restClient;

    @Override
    public Map<String, Object> chatCompletions(Long userId, Long apiKeyId, RelayChatRequest request) {
        long start = System.currentTimeMillis();
        ProviderChannel channel = providerChannelService.getActiveChannel();
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", request.getModel() == null || request.getModel().isBlank() ? channel.getDefaultModel() : request.getModel());
        payload.put("messages", request.getMessages());
        if (request.getTemperature() != null) {
            payload.put("temperature", request.getTemperature());
        }
        String model = (String) payload.get("model");
        String url = trimTrailingSlash(channel.getBaseUrl()) + "/v1/chat/completions";
        try {
            Map<String, Object> result = restClient.post()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + channel.getUpstreamApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);
            Integer totalTokens = extractInt(result, "usage", "total_tokens");
            Integer promptTokens = extractInt(result, "usage", "prompt_tokens");
            Integer completionTokens = extractInt(result, "usage", "completion_tokens");
            BigDecimal estimatedCost = estimateCost(model, promptTokens, completionTokens, totalTokens);
            userAccountService.deductBalance(userId, estimatedCost);
            saveLog(userId, apiKeyId, channel.getId(), model, 1, System.currentTimeMillis() - start,
                    promptTokens, completionTokens, totalTokens, estimatedCost, null);
            return result;
        } catch (Exception ex) {
            saveLog(userId, apiKeyId, channel.getId(), model, 0, System.currentTimeMillis() - start,
                    null, null, null, BigDecimal.ZERO, ex.getMessage());
            throw ex;
        }
    }

    private String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    @SuppressWarnings("unchecked")
    private Integer extractInt(Map<String, Object> root, String level1, String key) {
        if (root == null || !root.containsKey(level1)) {
            return null;
        }
        Object node = root.get(level1);
        if (!(node instanceof Map<?, ?> map)) {
            return null;
        }
        Object value = ((Map<String, Object>) map).get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        return null;
    }

    private BigDecimal estimateCost(String model, Integer promptTokens, Integer completionTokens, Integer totalTokens) {
        ModelPricing pricing = modelPricingService.getActivePricing(model);
        if (pricing == null) {
            return fallbackEstimateCost(totalTokens);
        }
        BigDecimal in = tokensToK(promptTokens).multiply(pricing.getInputPricePer1k());
        BigDecimal out = tokensToK(completionTokens).multiply(pricing.getOutputPricePer1k());
        return in.add(out).setScale(6, java.math.RoundingMode.HALF_UP);
    }

    private BigDecimal fallbackEstimateCost(Integer totalTokens) {
        if (totalTokens == null || totalTokens <= 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(totalTokens)
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("0.002"));
    }

    private BigDecimal tokensToK(Integer tokens) {
        if (tokens == null || tokens <= 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(tokens).divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
    }

    private void saveLog(Long userId, Long apiKeyId, Long channelId, String model, Integer success,
                         Long latencyMs, Integer promptTokens, Integer completionTokens, Integer totalTokens,
                         BigDecimal estimatedCost, String errorMessage) {
        RequestLog log = new RequestLog();
        log.setUserId(userId);
        log.setApiKeyId(apiKeyId);
        log.setChannelId(channelId);
        log.setModel(model);
        log.setRequestPath("/api/relay/chat/completions");
        log.setSuccess(success);
        log.setLatencyMs(latencyMs);
        log.setPromptTokens(promptTokens);
        log.setCompletionTokens(completionTokens);
        log.setTotalTokens(totalTokens);
        log.setEstimatedCost(estimatedCost);
        log.setErrorMessage(errorMessage != null && errorMessage.length() > 500 ? errorMessage.substring(0, 500) : errorMessage);
        requestLogService.save(log);
    }
}
