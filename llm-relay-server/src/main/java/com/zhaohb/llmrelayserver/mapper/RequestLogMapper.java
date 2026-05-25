package com.zhaohb.llmrelayserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhaohb.llmrelayserver.model.entity.RequestLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RequestLogMapper extends BaseMapper<RequestLog> {
}

