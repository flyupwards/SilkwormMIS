package com.silkworm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.ScanRecord;
import com.silkworm.entity.Traceability;
import com.silkworm.entity.TraceabilityLog;
import com.silkworm.mapper.TraceabilityMapper;
import com.silkworm.service.ScanRecordService;
import com.silkworm.service.TraceabilityLogService;
import com.silkworm.service.TraceabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TraceabilityServiceImpl extends ServiceImpl<TraceabilityMapper, Traceability> 
        implements TraceabilityService {
    
    private final TraceabilityLogService traceabilityLogService;
    private final ScanRecordService scanRecordService;
    
    @Override
    public Traceability getByTraceCode(String traceCode) {
        return getOne(new LambdaQueryWrapper<Traceability>()
                .eq(Traceability::getTraceCode, traceCode)
                .eq(Traceability::getDeleted, 0));
    }
    
    @Override
    public List<TraceabilityLog> getTraceLogs(String traceCode) {
        return traceabilityLogService.list(new LambdaQueryWrapper<TraceabilityLog>()
                .eq(TraceabilityLog::getTraceCode, traceCode)
                .eq(TraceabilityLog::getDeleted, 0)
                .orderByAsc(TraceabilityLog::getOperationTime));
    }
    
    @Override
    public void recordScan(String traceCode, String scanType, String ip) {
        Traceability traceability = getByTraceCode(traceCode);
        if (traceability != null) {
            traceability.setScanCount(traceability.getScanCount() + 1);
            updateById(traceability);
        }
        
        ScanRecord record = new ScanRecord();
        record.setTraceId(traceability != null ? traceability.getId() : null);
        record.setTraceCode(traceCode);
        record.setScanType(scanType);
        record.setIpAddress(ip);
        scanRecordService.save(record);
    }
}
