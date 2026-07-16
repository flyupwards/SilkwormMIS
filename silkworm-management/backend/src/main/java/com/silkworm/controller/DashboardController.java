package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.silkworm.common.Result;
import com.silkworm.entity.BreedingBatch;
import com.silkworm.entity.Farmer;
import com.silkworm.entity.Inventory;
import com.silkworm.entity.SilkwormStrain;
import com.silkworm.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "数据大屏")
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final SilkwormStrainService strainService;
    private final BreedingBatchService breedingBatchService;
    private final InventoryService inventoryService;
    private final FarmerService farmerService;
    private final QualityInspectionService qualityInspectionService;
    private final BreedingReportService breedingReportService;
    private final TraceabilityService traceabilityService;
    
    @Operation(summary = "获取统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> data = new HashMap<>();
        
        long strainCount = strainService.count(new LambdaQueryWrapper<SilkwormStrain>()
                .eq(SilkwormStrain::getStatus, 1));
        data.put("strainCount", strainCount);
        
        long breedingCount = breedingBatchService.count(new LambdaQueryWrapper<BreedingBatch>()
                .eq(BreedingBatch::getStatus, "breeding"));
        data.put("breedingCount", breedingCount);
        
        List<Inventory> inventories = inventoryService.list();
        BigDecimal totalInventory = inventories.stream()
                .map(Inventory::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalInventory", totalInventory);
        
        long farmerCount = farmerService.count(new LambdaQueryWrapper<Farmer>()
                .eq(Farmer::getStatus, 1));
        data.put("farmerCount", farmerCount);
        
        long warningCount = inventoryService.getWarningList().size();
        data.put("warningCount", warningCount);
        
        long todayReportCount = breedingReportService.count(new LambdaQueryWrapper<com.silkworm.entity.BreedingReport>()
                .ge(com.silkworm.entity.BreedingReport::getCreateTime, LocalDate.now().atStartOfDay()));
        data.put("todayReportCount", todayReportCount);
        
        long traceCount = traceabilityService.count();
        data.put("traceCount", traceCount);
        
        long qualityCount = qualityInspectionService.count();
        data.put("qualityCount", qualityCount);
        
        return Result.success(data);
    }
    
    @Operation(summary = "获取品类型分布")
    @GetMapping("/strain-type")
    public Result<Map<String, Object>> getStrainTypeDistribution() {
        List<SilkwormStrain> strains = strainService.list();
        Map<String, Long> typeMap = strains.stream()
                .collect(Collectors.groupingBy(s -> s.getStrainType() != null ? s.getStrainType() : "其他", Collectors.counting()));
        
        List<Map<String, Object>> list = new ArrayList<>();
        typeMap.forEach((k, v) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", k);
            item.put("value", v);
            list.add(item);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        return Result.success(result);
    }
    
    @Operation(summary = "获取库存预警列表")
    @GetMapping("/inventory-warning")
    public Result<List<Inventory>> getInventoryWarning() {
        return Result.success(inventoryService.getWarningList());
    }
    
    @Operation(summary = "获取最近繁育批次")
    @GetMapping("/recent-batches")
    public Result<List<BreedingBatch>> getRecentBatches() {
        List<BreedingBatch> batches = breedingBatchService.list(
                new LambdaQueryWrapper<BreedingBatch>()
                        .orderByDesc(BreedingBatch::getCreateTime)
                        .last("LIMIT 10"));
        return Result.success(batches);
    }
    
    @Operation(summary = "各仓库库存统计")
    @GetMapping("/inventory-by-warehouse")
    public Result<Map<String, Object>> getInventoryByWarehouse() {
        List<Inventory> inventories = inventoryService.list();
        Map<String, BigDecimal> warehouseMap = inventories.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getWarehouseName() != null ? i.getWarehouseName() : "未知仓库",
                        Collectors.reducing(BigDecimal.ZERO, Inventory::getQuantity, BigDecimal::add)));
        
        List<String> categories = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();
        warehouseMap.forEach((k, v) -> {
            categories.add(k);
            values.add(v);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("categories", categories);
        result.put("values", values);
        return Result.success(result);
    }
    
    @Operation(summary = "近30天养殖上报趋势")
    @GetMapping("/report-trend")
    public Result<Map<String, Object>> getReportTrend() {
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        
        for (int i = 29; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            dates.add(date.toString());
            
            long count = breedingReportService.count(
                    new LambdaQueryWrapper<com.silkworm.entity.BreedingReport>()
                            .ge(com.silkworm.entity.BreedingReport::getReportDate, date)
                            .lt(com.silkworm.entity.BreedingReport::getReportDate, date.plusDays(1)));
            counts.add(count);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("counts", counts);
        return Result.success(result);
    }
    
    @Operation(summary = "农户区域分布")
    @GetMapping("/farmer-district")
    public Result<Map<String, Object>> getFarmerDistrict() {
        List<Farmer> farmers = farmerService.list();
        Map<String, Long> districtMap = farmers.stream()
                .collect(Collectors.groupingBy(f -> f.getDistrict() != null ? f.getDistrict() : "未知区域", Collectors.counting()));
        
        List<Map<String, Object>> list = new ArrayList<>();
        districtMap.forEach((k, v) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", k);
            item.put("value", v);
            list.add(item);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        return Result.success(result);
    }
}
