package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.StockOut;
import com.silkworm.service.StockOutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "出库管理")
@RestController
@RequestMapping("/stock-out")
@RequiredArgsConstructor
public class StockOutController {
    
    private final StockOutService stockOutService;
    
    @Operation(summary = "分页查询出库单")
    @GetMapping("/page")
    public Result<PageResult<StockOut>> page(PageQuery query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String outType) {
        Page<StockOut> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<StockOut> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(StockOut::getOutNo, query.getKeyword())
                    .or().like(StockOut::getStrainName, query.getKeyword())
                    .or().like(StockOut::getBatchNo, query.getKeyword()));
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(StockOut::getStatus, status);
        }
        if (outType != null && !outType.isEmpty()) {
            wrapper.eq(StockOut::getOutType, outType);
        }
        wrapper.orderByDesc(StockOut::getCreateTime);
        stockOutService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取出库单详情")
    @GetMapping("/{id}")
    public Result<StockOut> getById(@PathVariable Long id) {
        return Result.success(stockOutService.getById(id));
    }
    
    @Operation(summary = "新增出库单")
    @PostMapping
    public Result<Void> add(@RequestBody StockOut stockOut) {
        stockOutService.save(stockOut);
        return Result.success();
    }
    
    @Operation(summary = "修改出库单")
    @PutMapping
    public Result<Void> update(@RequestBody StockOut stockOut) {
        stockOutService.updateById(stockOut);
        return Result.success();
    }
    
    @Operation(summary = "审核出库单")
    @PostMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id, @RequestParam String auditor) {
        stockOutService.approve(id, auditor);
        return Result.success();
    }
    
    @Operation(summary = "删除出库单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        stockOutService.removeById(id);
        return Result.success();
    }
}
