package com.silkworm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.silkworm.entity.StockIn;

public interface StockInService extends IService<StockIn> {
    
    boolean approve(Long id, String auditor);
}
