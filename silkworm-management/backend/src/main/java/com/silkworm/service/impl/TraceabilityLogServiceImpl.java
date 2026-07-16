package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.TraceabilityLog;
import com.silkworm.mapper.TraceabilityLogMapper;
import com.silkworm.service.TraceabilityLogService;
import org.springframework.stereotype.Service;

@Service
public class TraceabilityLogServiceImpl extends ServiceImpl<TraceabilityLogMapper, TraceabilityLog> 
        implements TraceabilityLogService {
}
