package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("farmer_breeding")
public class FarmerBreeding extends BaseEntity {
    
    private Long farmerId;
    private String farmerName;
    private Long batchId;
    private String batchNo;
    private Long strainId;
    private String strainName;
    private LocalDate receiveDate;
    private BigDecimal receiveQuantity;
    private LocalDate startDate;
    private LocalDate expectedEndDate;
    private LocalDate actualEndDate;
    private BigDecimal cocoonQuantity;
    private String cocoonGrade;
    private BigDecimal incomeAmount;
    private String status;
    private String remark;
}
