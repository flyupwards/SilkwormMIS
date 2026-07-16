package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory")
public class Inventory extends BaseEntity {
    
    private Long batchId;
    private String batchNo;
    private Long strainId;
    private String strainName;
    private String productType;
    private String spec;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal warnQuantity;
    private Long warehouseId;
    private String warehouseName;
    private String location;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private String status;
    private String remark;
}
