package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.Inventory;
import com.silkworm.entity.StockOut;
import com.silkworm.entity.Traceability;
import com.silkworm.entity.TraceabilityLog;
import com.silkworm.exception.BusinessException;
import com.silkworm.mapper.StockOutMapper;
import com.silkworm.service.InventoryService;
import com.silkworm.service.StockOutService;
import com.silkworm.service.TraceabilityService;
import com.silkworm.service.TraceabilityLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StockOutServiceImpl extends ServiceImpl<StockOutMapper, StockOut> 
        implements StockOutService {
    
    private final InventoryService inventoryService;
    private final TraceabilityService traceabilityService;
    private final TraceabilityLogService traceabilityLogService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approve(Long id, String auditor) {
        StockOut stockOut = getById(id);
        if (stockOut == null) {
            throw new BusinessException("出库单不存在");
        }
        if (!"pending".equals(stockOut.getStatus())) {
            throw new BusinessException("出库单状态不允许审核");
        }
        
        Inventory inventory = inventoryService.getOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getBatchId, stockOut.getBatchId())
                .eq(Inventory::getWarehouseId, stockOut.getWarehouseId())
                .eq(Inventory::getProductType, stockOut.getProductType())
                .eq(Inventory::getDeleted, 0));
        
        if (inventory == null || inventory.getQuantity().compareTo(stockOut.getQuantity()) < 0) {
            throw new BusinessException("库存不足");
        }
        
        stockOut.setStatus("approved");
        stockOut.setAuditor(auditor);
        stockOut.setAuditTime(LocalDateTime.now());
        updateById(stockOut);
        
        inventory.setQuantity(inventory.getQuantity().subtract(stockOut.getQuantity()));
        inventoryService.updateById(inventory);
        
        String traceCode = "TRC" + IdUtil.getSnowflakeNextIdStr();
        Traceability traceability = new Traceability();
        traceability.setTraceCode(traceCode);
        traceability.setBatchId(stockOut.getBatchId());
        traceability.setBatchNo(stockOut.getBatchNo());
        traceability.setStrainId(stockOut.getStrainId());
        traceability.setStrainName(stockOut.getStrainName());
        traceability.setProductType(stockOut.getProductType());
        traceability.setSpec(stockOut.getSpec());
        traceability.setQuantity(stockOut.getQuantity());
        traceability.setUnit(stockOut.getUnit());
        traceability.setCurrentOwnerType("farmer");
        traceability.setCurrentOwnerId(stockOut.getReceiverId());
        traceability.setCurrentOwnerName(stockOut.getReceiverName());
        traceability.setStatus("active");
        traceability.setScanCount(0);
        traceabilityService.save(traceability);
        
        TraceabilityLog log = new TraceabilityLog();
        log.setTraceId(traceability.getId());
        log.setTraceCode(traceCode);
        log.setOperationType("out");
        log.setOperationTime(LocalDateTime.now());
        log.setOperatorType("company");
        log.setOperatorName(auditor);
        log.setDescription("出库给农户：" + stockOut.getReceiverName());
        traceabilityLogService.save(log);
        
        return true;
    }
}
