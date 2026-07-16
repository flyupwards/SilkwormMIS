package com.silkworm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.Inventory;
import com.silkworm.mapper.InventoryMapper;
import com.silkworm.service.InventoryService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> 
        implements InventoryService {
    
    @Override
    public List<Inventory> getWarningList() {
        return list(new LambdaQueryWrapper<Inventory>()
                .apply("quantity <= warn_quantity")
                .eq(Inventory::getDeleted, 0)
                .orderByAsc(Inventory::getQuantity));
    }
}
