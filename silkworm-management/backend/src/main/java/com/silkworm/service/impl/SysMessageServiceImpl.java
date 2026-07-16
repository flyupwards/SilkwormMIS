package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.SysMessage;
import com.silkworm.mapper.SysMessageMapper;
import com.silkworm.service.SysMessageService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class SysMessageServiceImpl extends ServiceImpl<SysMessageMapper, SysMessage> 
        implements SysMessageService {
    
    @Override
    public void sendMessage(SysMessage message) {
        message.setStatus("sent");
        message.setSendTime(LocalDateTime.now());
        save(message);
    }
}
