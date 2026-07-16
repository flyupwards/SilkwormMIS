package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.QualityInspection;
import com.silkworm.service.QualityInspectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "质量质检管理")
@RestController
@RequestMapping("/quality")
@RequiredArgsConstructor
public class QualityInspectionController {
    
    private final QualityInspectionService qualityInspectionService;
    
    @Operation(summary = "分页查询质检记录")
    @GetMapping("/page")
    public Result<PageResult<QualityInspection>> page(PageQuery query,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) String inspectionType) {
        Page<QualityInspection> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<QualityInspection> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(QualityInspection::getInspectionNo, query.getKeyword())
                    .or().like(QualityInspection::getStrainName, query.getKeyword())
                    .or().like(QualityInspection::getBatchNo, query.getKeyword()));
        }
        if (result != null && !result.isEmpty()) {
            wrapper.eq(QualityInspection::getResult, result);
        }
        if (inspectionType != null && !inspectionType.isEmpty()) {
            wrapper.eq(QualityInspection::getInspectionType, inspectionType);
        }
        wrapper.orderByDesc(QualityInspection::getCreateTime);
        qualityInspectionService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取质检详情")
    @GetMapping("/{id}")
    public Result<QualityInspection> getById(@PathVariable Long id) {
        return Result.success(qualityInspectionService.getById(id));
    }
    
    @Operation(summary = "新增质检记录")
    @PostMapping
    public Result<Void> add(@RequestBody QualityInspection inspection) {
        qualityInspectionService.save(inspection);
        return Result.success();
    }
    
    @Operation(summary = "修改质检记录")
    @PutMapping
    public Result<Void> update(@RequestBody QualityInspection inspection) {
        qualityInspectionService.updateById(inspection);
        return Result.success();
    }
    
    @Operation(summary = "删除质检记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        qualityInspectionService.removeById(id);
        return Result.success();
    }
}
