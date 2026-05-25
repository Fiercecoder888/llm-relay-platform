package com.zhaohb.llmrelayserver.service;

import com.zhaohb.llmrelayserver.model.vo.metrics.DailyMetricsVO;
import com.zhaohb.llmrelayserver.model.vo.metrics.MetricsOverviewVO;
import com.zhaohb.llmrelayserver.model.vo.metrics.ModelMetricsVO;

import java.util.List;

public interface MetricsService {
    MetricsOverviewVO overview(int days);

    List<DailyMetricsVO> daily(int days);

    List<ModelMetricsVO> models(int days, int limit);
}

