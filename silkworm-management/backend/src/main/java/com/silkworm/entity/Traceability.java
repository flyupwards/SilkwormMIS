package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("traceability")
public class Traceability extends BaseEntity {
    
    private String traceCode;
    private String qrCodeUrl;
    private Long batchId;
    private String batchNo;
    private Long strainId;
    private String strainName;
    private String productType;
    private String spec;
    private BigDecimal quantity;
    private String unit;
    private String breedingBase;
    private String breeder;
    private LocalDate breedDate;
    private LocalDate productionDate;
    private String qualityGrade;
    private String inspectionNo;
    private String currentOwnerType;
    private Long currentOwnerId;
    private String currentOwnerName;
    private String status;
    private Integer scanCount;
}
