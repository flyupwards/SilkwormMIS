package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_in")
public class StockIn extends BaseEntity {
    
    private String inNo;
    private String inType;
    private Long batchId;
    private String batchNo;
    private Long strainId;
    private String strainName;
    private String productType;
    private String spec;
    private String unit;
    private BigDecimal quantity;
    private Long warehouseId;
    private String warehouseName;
    private String location;
    private Long supplierId;
    private String supplierName;
    private LocalDate inDate;
    private String operator;
    private String status;
    private String auditor;
    private LocalDateTime auditTime;
    private String remark;
}
