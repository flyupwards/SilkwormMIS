package com.silkworm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.silkworm.entity.BreedingReport;

public interface BreedingReportService extends IService<BreedingReport> {
    
    boolean handleReport(Long id, String handler, String handleResult);
}
