package com.zhaohb.llmrelayserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhaohb.llmrelayserver.model.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    SysUser findByUsername(String username);
}

