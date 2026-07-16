package com.silkworm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.silkworm.entity.SysMessage;

public interface SysMessageService extends IService<SysMessage> {
    
    void sendMessage(SysMessage message);
}
