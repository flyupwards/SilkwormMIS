package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.SilkwormStrain;
import com.silkworm.service.SilkwormStrainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "蚕种品系管理")
@RestController
@RequestMapping("/strain")
@RequiredArgsConstructor
public class SilkwormStrainController {
    
    private final SilkwormStrainService strainService;
    
    @Operation(summary = "分页查询品系列表")
    @GetMapping("/page")
    public Result<PageResult<SilkwormStrain>> page(PageQuery query) {
        Page<SilkwormStrain> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SilkwormStrain> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(SilkwormStrain::getStrainName, query.getKeyword())
                    .or().like(SilkwormStrain::getStrainCode, query.getKeyword()));
        }
        wrapper.orderByDesc(SilkwormStrain::getCreateTime);
        strainService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取所有品系列表")
    @GetMapping("/list")
    public Result<List<SilkwormStrain>> list() {
        return Result.success(strainService.list(
                new LambdaQueryWrapper<SilkwormStrain>().eq(SilkwormStrain::getStatus, 1)
                        .orderByDesc(SilkwormStrain::getCreateTime)));
    }
    
    @Operation(summary = "获取品系详情")
    @GetMapping("/{id}")
    public Result<SilkwormStrain> getById(@PathVariable Long id) {
        return Result.success(strainService.getById(id));
    }
    
    @Operation(summary = "新增品系")
    @PostMapping
    public Result<Void> add(@RequestBody SilkwormStrain strain) {
        strainService.save(strain);
        return Result.success();
    }
    
    @Operation(summary = "修改品系")
    @PutMapping
    public Result<Void> update(@RequestBody SilkwormStrain strain) {
        strainService.updateById(strain);
        return Result.success();
    }
    
    @Operation(summary = "删除品系")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        strainService.removeById(id);
        return Result.success();
    }
}
