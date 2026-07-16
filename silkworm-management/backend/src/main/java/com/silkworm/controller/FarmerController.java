package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.Farmer;
import com.silkworm.service.FarmerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "农户档案管理")
@RestController
@RequestMapping("/farmer")
@RequiredArgsConstructor
public class FarmerController {
    
    private final FarmerService farmerService;
    
    @Operation(summary = "分页查询农户列表")
    @GetMapping("/page")
    public Result<PageResult<Farmer>> page(PageQuery query,
            @RequestParam(required = false) String breedingScale,
            @RequestParam(required = false) String district) {
        Page<Farmer> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Farmer> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(Farmer::getFarmerName, query.getKeyword())
                    .or().like(Farmer::getFarmerNo, query.getKeyword())
                    .or().like(Farmer::getPhone, query.getKeyword()));
        }
        if (breedingScale != null && !breedingScale.isEmpty()) {
            wrapper.eq(Farmer::getBreedingScale, breedingScale);
        }
        if (district != null && !district.isEmpty()) {
            wrapper.eq(Farmer::getDistrict, district);
        }
        wrapper.orderByDesc(Farmer::getCreateTime);
        farmerService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取所有农户列表")
    @GetMapping("/list")
    public Result<List<Farmer>> list() {
        return Result.success(farmerService.list(
                new LambdaQueryWrapper<Farmer>().eq(Farmer::getStatus, 1)
                        .orderByDesc(Farmer::getCreateTime)));
    }
    
    @Operation(summary = "获取农户详情")
    @GetMapping("/{id}")
    public Result<Farmer> getById(@PathVariable Long id) {
        return Result.success(farmerService.getById(id));
    }
    
    @Operation(summary = "新增农户")
    @PostMapping
    public Result<Void> add(@RequestBody Farmer farmer) {
        farmerService.save(farmer);
        return Result.success();
    }
    
    @Operation(summary = "修改农户")
    @PutMapping
    public Result<Void> update(@RequestBody Farmer farmer) {
        farmerService.updateById(farmer);
        return Result.success();
    }
    
    @Operation(summary = "删除农户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        farmerService.removeById(id);
        return Result.success();
    }
}
