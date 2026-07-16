package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.Inventory;
import com.silkworm.entity.StockIn;
import com.silkworm.exception.BusinessException;
import com.silkworm.mapper.StockInMapper;
import com.silkworm.service.InventoryService;
import com.silkworm.service.StockInService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StockInServiceImpl extends ServiceImpl<StockInMapper, StockIn> 
        implements StockInService {
    
    private final InventoryService inventoryService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approve(Long id, String auditor) {
        StockIn stockIn = getById(id);
        if (stockIn == null) {
            throw new BusinessException("入库单不存在");
        }
        if (!"pending".equals(stockIn.getStatus())) {
            throw new BusinessException("入库单状态不允许审核");
        }
        
        stockIn.setStatus("approved");
        stockIn.setAuditor(auditor);
        stockIn.setAuditTime(LocalDateTime.now());
        updateById(stockIn);
        
        Inventory inventory = inventoryService.getOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getBatchId, stockIn.getBatchId())
                .eq(Inventory::getWarehouseId, stockIn.getWarehouseId())
                .eq(Inventory::getProductType, stockIn.getProductType())
                .eq(Inventory::getDeleted, 0));
        
        if (inventory != null) {
            inventory.setQuantity(inventory.getQuantity().add(stockIn.getQuantity()));
            inventoryService.updateById(inventory);
        } else {
            inventory = new Inventory();
            inventory.setBatchId(stockIn.getBatchId());
            inventory.setBatchNo(stockIn.getBatchNo());
            inventory.setStrainId(stockIn.getStrainId());
            inventory.setStrainName(stockIn.getStrainName());
            inventory.setProductType(stockIn.getProductType());
            inventory.setSpec(stockIn.getSpec());
            inventory.setUnit(stockIn.getUnit());
            inventory.setQuantity(stockIn.getQuantity());
            inventory.setWarnQuantity(new BigDecimal("100"));
            inventory.setWarehouseId(stockIn.getWarehouseId());
            inventory.setWarehouseName(stockIn.getWarehouseName());
            inventory.setLocation(stockIn.getLocation());
            inventory.setStatus("normal");
            inventoryService.save(inventory);
        }
        
        return true;
    }
}
