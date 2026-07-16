package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.Traceability;
import com.silkworm.entity.TraceabilityLog;
import com.silkworm.service.TraceabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "蚕种溯源管理")
@RestController
@RequestMapping("/traceability")
@RequiredArgsConstructor
public class TraceabilityController {
    
    private final TraceabilityService traceabilityService;
    
    @Operation(summary = "分页查询溯源列表")
    @GetMapping("/page")
    public Result<PageResult<Traceability>> page(PageQuery query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String productType) {
        Page<Traceability> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Traceability> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(Traceability::getTraceCode, query.getKeyword())
                    .or().like(Traceability::getBatchNo, query.getKeyword())
                    .or().like(Traceability::getStrainName, query.getKeyword()));
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Traceability::getStatus, status);
        }
        if (productType != null && !productType.isEmpty()) {
            wrapper.eq(Traceability::getProductType, productType);
        }
        wrapper.orderByDesc(Traceability::getCreateTime);
        traceabilityService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "根据溯源码查询详情")
    @GetMapping("/code/{traceCode}")
    public Result<Map<String, Object>> getByTraceCode(@PathVariable String traceCode,
            @RequestParam(defaultValue = "web") String scanType,
            HttpServletRequest request) {
        Traceability traceability = traceabilityService.getByTraceCode(traceCode);
        if (traceability == null) {
            return Result.error("溯源码不存在");
        }
        
        List<TraceabilityLog> logs = traceabilityService.getTraceLogs(traceCode);
        
        String ip = request.getRemoteAddr();
        traceabilityService.recordScan(traceCode, scanType, ip);
        
        Map<String, Object> result = new HashMap<>();
        result.put("traceability", traceability);
        result.put("logs", logs);
        return Result.success(result);
    }
    
    @Operation(summary = "获取溯源详情")
    @GetMapping("/{id}")
    public Result<Traceability> getById(@PathVariable Long id) {
        return Result.success(traceabilityService.getById(id));
    }
    
    @Operation(summary = "获取溯源流转记录")
    @GetMapping("/{id}/logs")
    public Result<List<TraceabilityLog>> getLogs(@PathVariable Long id) {
        Traceability traceability = traceabilityService.getById(id);
        if (traceability == null) {
            return Result.error("溯源记录不存在");
        }
        return Result.success(traceabilityService.getTraceLogs(traceability.getTraceCode()));
    }
    
    @Operation(summary = "新增溯源记录")
    @PostMapping
    public Result<Void> add(@RequestBody Traceability traceability) {
        traceabilityService.save(traceability);
        return Result.success();
    }
    
    @Operation(summary = "修改溯源记录")
    @PutMapping
    public Result<Void> update(@RequestBody Traceability traceability) {
        traceabilityService.updateById(traceability);
        return Result.success();
    }
    
    @Operation(summary = "删除溯源记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        traceabilityService.removeById(id);
        return Result.success();
    }
}
