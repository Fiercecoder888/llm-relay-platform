package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.mapper.ProviderChannelMapper;
import com.zhaohb.llmrelayserver.model.entity.ProviderChannel;
import com.zhaohb.llmrelayserver.service.ProviderChannelService;
import org.springframework.stereotype.Service;

@Service
public class ProviderChannelServiceImpl extends ServiceImpl<ProviderChannelMapper, ProviderChannel> implements ProviderChannelService {
    @Override
    public ProviderChannel getActiveChannel() {
        ProviderChannel channel = getOne(new LambdaQueryWrapper<ProviderChannel>()
                .eq(ProviderChannel::getStatus, 1)
                .orderByAsc(ProviderChannel::getId)
                .last("limit 1"));
        if (channel == null) {
            throw new BizException(4001, "未配置可用的渠道");
        }
        return channel;
    }
}

