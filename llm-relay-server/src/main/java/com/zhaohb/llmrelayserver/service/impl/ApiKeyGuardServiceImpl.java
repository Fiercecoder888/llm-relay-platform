package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.model.entity.ApiKeyPolicy;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.service.ApiKeyGuardService;
import com.zhaohb.llmrelayserver.service.ApiKeyPolicyService;
import com.zhaohb.llmrelayserver.service.RequestLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ApiKeyGuardServiceImpl implements ApiKeyGuardService {
    private final ApiKeyPolicyService apiKeyPolicyService;
    private final RequestLogService requestLogService;

    private final ConcurrentHashMap<Long, MinuteWindow> minuteWindows = new ConcurrentHashMap<>();

    @Override
    public void checkAndConsume(Long apiKeyId) {
        ApiKeyPolicy policy = apiKeyPolicyService.ensureDefault(apiKeyId);
        checkRpm(apiKeyId, policy.getRpmLimit());
        checkDaily(apiKeyId, policy.getDailyLimit());
        checkMonthly(apiKeyId, policy.getMonthlyLimit());
    }

    private void checkRpm(Long apiKeyId, Integer rpmLimit) {
        if (rpmLimit == null || rpmLimit <= 0) return;
        long currentMinute = System.currentTimeMillis() / 60000;
        MinuteWindow updated = minuteWindows.compute(apiKeyId, (k, old) -> {
            if (old == null || old.minute != currentMinute) {
                return new MinuteWindow(currentMinute, 1);
            }
            return new MinuteWindow(old.minute, old.count + 1);
        });
        if (updated.count > rpmLimit) {
            throw new BizException(429, "请求过于频繁，请稍后再试");
        }
    }

    private void checkDaily(Long apiKeyId, Integer dailyLimit) {
        if (dailyLimit == null || dailyLimit <= 0) return;
        LocalDateTime start = LocalDate.now().atStartOfDay();
        long used = requestLogService.count(new LambdaQueryWrapper<RequestLog>()
                .eq(RequestLog::getApiKeyId, apiKeyId)
                .ge(RequestLog::getCreatedAt, start));
        if (used >= dailyLimit) {
            throw new BizException(429, "已达到今日调用上限");
        }
    }

    private void checkMonthly(Long apiKeyId, Integer monthlyLimit) {
        if (monthlyLimit == null || monthlyLimit <= 0) return;
        LocalDate first = LocalDate.now().withDayOfMonth(1);
        long used = requestLogService.count(new LambdaQueryWrapper<RequestLog>()
                .eq(RequestLog::getApiKeyId, apiKeyId)
                .ge(RequestLog::getCreatedAt, first.atStartOfDay()));
        if (used >= monthlyLimit) {
            throw new BizException(429, "已达到本月调用上限");
        }
    }

    private record MinuteWindow(long minute, int count) {}
}

