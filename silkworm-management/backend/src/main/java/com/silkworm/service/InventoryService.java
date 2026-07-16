package com.silkworm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.silkworm.entity.Inventory;
import java.util.List;

public interface InventoryService extends IService<Inventory> {
    
    List<Inventory> getWarningList();
}
