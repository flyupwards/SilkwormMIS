package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_out")
public class StockOut extends BaseEntity {
    
    private String outNo;
    private String outType;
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
    private Long receiverId;
    private String receiverName;
    private LocalDate outDate;
    private String operator;
    private String status;
    private String auditor;
    private LocalDateTime auditTime;
    private String remark;
}
