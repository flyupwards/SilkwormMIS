package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.BreedingReport;
import com.silkworm.exception.BusinessException;
import com.silkworm.mapper.BreedingReportMapper;
import com.silkworm.service.BreedingReportService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class BreedingReportServiceImpl extends ServiceImpl<BreedingReportMapper, BreedingReport> 
        implements BreedingReportService {
    
    @Override
    public boolean handleReport(Long id, String handler, String handleResult) {
        BreedingReport report = getById(id);
        if (report == null) {
            throw new BusinessException("上报记录不存在");
        }
        report.setStatus("resolved");
        report.setHandler(handler);
        report.setHandleResult(handleResult);
        report.setHandleTime(LocalDateTime.now());
        return updateById(report);
    }
}
