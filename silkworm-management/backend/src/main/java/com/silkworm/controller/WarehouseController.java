package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.Warehouse;
import com.silkworm.service.WarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "仓库管理")
@RestController
@RequestMapping("/warehouse")
@RequiredArgsConstructor
public class WarehouseController {
    
    private final WarehouseService warehouseService;
    
    @Operation(summary = "分页查询仓库")
    @GetMapping("/page")
    public Result<PageResult<Warehouse>> page(PageQuery query) {
        Page<Warehouse> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(Warehouse::getWarehouseName, query.getKeyword())
                    .or().like(Warehouse::getWarehouseCode, query.getKeyword()));
        }
        wrapper.orderByDesc(Warehouse::getCreateTime);
        warehouseService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取所有仓库")
    @GetMapping("/list")
    public Result<List<Warehouse>> list() {
        return Result.success(warehouseService.list(
                new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getStatus, 1)
                        .orderByDesc(Warehouse::getCreateTime)));
    }
    
    @Operation(summary = "获取仓库详情")
    @GetMapping("/{id}")
    public Result<Warehouse> getById(@PathVariable Long id) {
        return Result.success(warehouseService.getById(id));
    }
    
    @Operation(summary = "新增仓库")
    @PostMapping
    public Result<Void> add(@RequestBody Warehouse warehouse) {
        warehouseService.save(warehouse);
        return Result.success();
    }
    
    @Operation(summary = "修改仓库")
    @PutMapping
    public Result<Void> update(@RequestBody Warehouse warehouse) {
        warehouseService.updateById(warehouse);
        return Result.success();
    }
    
    @Operation(summary = "删除仓库")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.removeById(id);
        return Result.success();
    }
}
