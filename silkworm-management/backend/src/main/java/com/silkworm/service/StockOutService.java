package com.silkworm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.silkworm.entity.StockOut;

public interface StockOutService extends IService<StockOut> {
    
    boolean approve(Long id, String auditor);
}
