package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.BreedingReport;
import com.silkworm.service.BreedingReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "养殖情况上报")
@RestController
@RequestMapping("/breeding-report")
@RequiredArgsConstructor
public class BreedingReportController {
    
    private final BreedingReportService breedingReportService;
    
    @Operation(summary = "分页查询上报记录")
    @GetMapping("/page")
    public Result<PageResult<BreedingReport>> page(PageQuery query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String farmerId,
            @RequestParam(required = false) Boolean isEmergency) {
        Page<BreedingReport> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<BreedingReport> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(BreedingReport::getReportNo, query.getKeyword())
                    .or().like(BreedingReport::getFarmerName, query.getKeyword())
                    .or().like(BreedingReport::getStrainName, query.getKeyword()));
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(BreedingReport::getStatus, status);
        }
        if (farmerId != null && !farmerId.isEmpty()) {
            wrapper.eq(BreedingReport::getFarmerId, farmerId);
        }
        if (isEmergency != null && isEmergency) {
            wrapper.eq(BreedingReport::getIsEmergency, 1);
        }
        wrapper.orderByDesc(BreedingReport::getIsEmergency);
        wrapper.orderByDesc(BreedingReport::getCreateTime);
        breedingReportService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取上报详情")
    @GetMapping("/{id}")
    public Result<BreedingReport> getById(@PathVariable Long id) {
        return Result.success(breedingReportService.getById(id));
    }
    
    @Operation(summary = "新增上报记录")
    @PostMapping
    public Result<Void> add(@RequestBody BreedingReport report) {
        breedingReportService.save(report);
        return Result.success();
    }
    
    @Operation(summary = "处理上报")
    @PostMapping("/handle/{id}")
    public Result<Void> handleReport(@PathVariable Long id,
            @RequestParam String handler,
            @RequestParam String handleResult) {
        breedingReportService.handleReport(id, handler, handleResult);
        return Result.success();
    }
    
    @Operation(summary = "删除上报记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        breedingReportService.removeById(id);
        return Result.success();
    }
}
