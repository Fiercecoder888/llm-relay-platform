package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.common.PageResult;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import com.zhaohb.llmrelayserver.model.vo.RequestLogStatsVO;

import java.time.LocalDateTime;

public interface RequestLogService extends IService<RequestLog> {
    PageResult<RequestLog> pageLogs(long current, long size, String model, Integer success, LocalDateTime start, LocalDateTime end);

    RequestLogStatsVO stats(LocalDateTime start, LocalDateTime end);
}
