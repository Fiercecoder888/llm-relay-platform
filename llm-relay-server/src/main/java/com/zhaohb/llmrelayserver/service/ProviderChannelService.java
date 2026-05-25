package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.model.entity.ProviderChannel;

public interface ProviderChannelService extends IService<ProviderChannel> {
    ProviderChannel getActiveChannel();
}

