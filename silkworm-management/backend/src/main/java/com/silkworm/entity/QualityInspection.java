package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quality_inspection")
public class QualityInspection extends BaseEntity {
    
    private String inspectionNo;
    private Long batchId;
    private String batchNo;
    private Long strainId;
    private String strainName;
    private String inspectionType;
    private BigDecimal sampleQuantity;
    private LocalDate inspectionDate;
    private String inspector;
    
    private BigDecimal eggHatchRate;
    private BigDecimal eggPurity;
    private BigDecimal eggUniformity;
    
    private BigDecimal cocoonWeight;
    private BigDecimal cocoonShellWeight;
    private BigDecimal cocoonShellRate;
    private BigDecimal cocoonLength;
    private BigDecimal cocoonWidth;
    
    private BigDecimal silkLength;
    private BigDecimal silkFineness;
    private BigDecimal silkStrength;
    private BigDecimal silkElonation;
    private BigDecimal silkCleanliness;
    
    private String result;
    private String grade;
    private String conclusion;
    private String images;
    private String status;
    private String auditor;
    private LocalDateTime auditTime;
    private String remark;
}
