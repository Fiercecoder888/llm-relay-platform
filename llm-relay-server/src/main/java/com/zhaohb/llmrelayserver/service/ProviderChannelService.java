package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.model.entity.ProviderChannel;

import java.util.List;

public interface ProviderChannelService extends IService<ProviderChannel> {
    ProviderChannel getPrimaryChannel();

    List<ProviderChannel> getActiveChannels();

    void markHealthCheck(Long channelId, boolean healthy);
}
