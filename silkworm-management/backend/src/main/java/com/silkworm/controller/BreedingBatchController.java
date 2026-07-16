package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.BreedingBatch;
import com.silkworm.service.BreedingBatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "繁育批次管理")
@RestController
@RequestMapping("/breeding")
@RequiredArgsConstructor
public class BreedingBatchController {
    
    private final BreedingBatchService breedingBatchService;
    
    @Operation(summary = "分页查询繁育批次")
    @GetMapping("/page")
    public Result<PageResult<BreedingBatch>> page(PageQuery query,
            @RequestParam(required = false) String strainId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String growthStage) {
        Page<BreedingBatch> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<BreedingBatch> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(BreedingBatch::getBatchNo, query.getKeyword())
                    .or().like(BreedingBatch::getStrainName, query.getKeyword()));
        }
        if (strainId != null && !strainId.isEmpty()) {
            wrapper.eq(BreedingBatch::getStrainId, strainId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(BreedingBatch::getStatus, status);
        }
        if (growthStage != null && !growthStage.isEmpty()) {
            wrapper.eq(BreedingBatch::getGrowthStage, growthStage);
        }
        wrapper.orderByDesc(BreedingBatch::getCreateTime);
        breedingBatchService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取繁育批次列表")
    @GetMapping("/list")
    public Result<List<BreedingBatch>> list() {
        return Result.success(breedingBatchService.list(
                new LambdaQueryWrapper<BreedingBatch>().orderByDesc(BreedingBatch::getCreateTime)));
    }
    
    @Operation(summary = "获取批次详情")
    @GetMapping("/{id}")
    public Result<BreedingBatch> getById(@PathVariable Long id) {
        return Result.success(breedingBatchService.getById(id));
    }
    
    @Operation(summary = "新增繁育批次")
    @PostMapping
    public Result<Void> add(@RequestBody BreedingBatch batch) {
        breedingBatchService.save(batch);
        return Result.success();
    }
    
    @Operation(summary = "修改繁育批次")
    @PutMapping
    public Result<Void> update(@RequestBody BreedingBatch batch) {
        breedingBatchService.updateById(batch);
        return Result.success();
    }
    
    @Operation(summary = "删除繁育批次")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        breedingBatchService.removeById(id);
        return Result.success();
    }
}
