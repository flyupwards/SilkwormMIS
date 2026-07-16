package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.StockIn;
import com.silkworm.service.StockInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "入库管理")
@RestController
@RequestMapping("/stock-in")
@RequiredArgsConstructor
public class StockInController {
    
    private final StockInService stockInService;
    
    @Operation(summary = "分页查询入库单")
    @GetMapping("/page")
    public Result<PageResult<StockIn>> page(PageQuery query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String inType) {
        Page<StockIn> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<StockIn> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(StockIn::getInNo, query.getKeyword())
                    .or().like(StockIn::getStrainName, query.getKeyword())
                    .or().like(StockIn::getBatchNo, query.getKeyword()));
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(StockIn::getStatus, status);
        }
        if (inType != null && !inType.isEmpty()) {
            wrapper.eq(StockIn::getInType, inType);
        }
        wrapper.orderByDesc(StockIn::getCreateTime);
        stockInService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取入库单详情")
    @GetMapping("/{id}")
    public Result<StockIn> getById(@PathVariable Long id) {
        return Result.success(stockInService.getById(id));
    }
    
    @Operation(summary = "新增入库单")
    @PostMapping
    public Result<Void> add(@RequestBody StockIn stockIn) {
        stockInService.save(stockIn);
        return Result.success();
    }
    
    @Operation(summary = "修改入库单")
    @PutMapping
    public Result<Void> update(@RequestBody StockIn stockIn) {
        stockInService.updateById(stockIn);
        return Result.success();
    }
    
    @Operation(summary = "审核入库单")
    @PostMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id, @RequestParam String auditor) {
        stockInService.approve(id, auditor);
        return Result.success();
    }
    
    @Operation(summary = "删除入库单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        stockInService.removeById(id);
        return Result.success();
    }
}
