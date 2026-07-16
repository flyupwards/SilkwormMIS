package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.Inventory;
import com.silkworm.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "库存管理")
@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    @Operation(summary = "分页查询库存")
    @GetMapping("/page")
    public Result<PageResult<Inventory>> page(PageQuery query,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String productType,
            @RequestParam(required = false) String status) {
        Page<Inventory> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(Inventory::getBatchNo, query.getKeyword())
                    .or().like(Inventory::getStrainName, query.getKeyword()));
        }
        if (warehouseId != null && !warehouseId.isEmpty()) {
            wrapper.eq(Inventory::getWarehouseId, warehouseId);
        }
        if (productType != null && !productType.isEmpty()) {
            wrapper.eq(Inventory::getProductType, productType);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Inventory::getStatus, status);
        }
        wrapper.orderByDesc(Inventory::getUpdateTime);
        inventoryService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取库存预警列表")
    @GetMapping("/warning")
    public Result<List<Inventory>> getWarningList() {
        return Result.success(inventoryService.getWarningList());
    }
    
    @Operation(summary = "获取库存详情")
    @GetMapping("/{id}")
    public Result<Inventory> getById(@PathVariable Long id) {
        return Result.success(inventoryService.getById(id));
    }
    
    @Operation(summary = "新增库存")
    @PostMapping
    public Result<Void> add(@RequestBody Inventory inventory) {
        inventoryService.save(inventory);
        return Result.success();
    }
    
    @Operation(summary = "修改库存")
    @PutMapping
    public Result<Void> update(@RequestBody Inventory inventory) {
        inventoryService.updateById(inventory);
        return Result.success();
    }
    
    @Operation(summary = "删除库存")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inventoryService.removeById(id);
        return Result.success();
    }
}
