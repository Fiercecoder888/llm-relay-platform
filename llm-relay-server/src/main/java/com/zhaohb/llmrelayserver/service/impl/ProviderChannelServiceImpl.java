package com.zhaohb.llmrelayserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.mapper.ProviderChannelMapper;
import com.zhaohb.llmrelayserver.model.entity.ProviderChannel;
import com.zhaohb.llmrelayserver.service.ProviderChannelService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProviderChannelServiceImpl extends ServiceImpl<ProviderChannelMapper, ProviderChannel> implements ProviderChannelService {

    @Override
    public ProviderChannel getPrimaryChannel() {
        ProviderChannel channel = getOne(new LambdaQueryWrapper<ProviderChannel>()
                .eq(ProviderChannel::getStatus, 1)
                .orderByAsc(ProviderChannel::getPriority)
                .last("limit 1"));
        if (channel == null) {
            throw new BizException(4001, "未配置可用的渠道");
        }
        return channel;
    }

    @Override
    public List<ProviderChannel> getActiveChannels() {
        return list(new LambdaQueryWrapper<ProviderChannel>()
                .eq(ProviderChannel::getStatus, 1)
                .orderByAsc(ProviderChannel::getPriority));
    }

    @Override
    public void markHealthCheck(Long channelId, boolean healthy) {
        ProviderChannel channel = getById(channelId);
        if (channel == null) return;
        channel.setLastHealthAt(LocalDateTime.now());
        if (!healthy) {
            channel.setStatus(0);
        }
        updateById(channel);
    }
}
