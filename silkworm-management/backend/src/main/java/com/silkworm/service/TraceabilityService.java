package com.silkworm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.silkworm.entity.Traceability;
import com.silkworm.entity.TraceabilityLog;
import java.util.List;

public interface TraceabilityService extends IService<Traceability> {
    
    Traceability getByTraceCode(String traceCode);
    
    List<TraceabilityLog> getTraceLogs(String traceCode);
    
    void recordScan(String traceCode, String scanType, String ip);
}
