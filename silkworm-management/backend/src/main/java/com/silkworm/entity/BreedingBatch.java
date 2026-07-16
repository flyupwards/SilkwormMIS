package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("breeding_batch")
public class BreedingBatch extends BaseEntity {
    
    private String batchNo;
    private Long strainId;
    private String strainName;
    private String parentMale;
    private String parentFemale;
    private String breedingType;
    private LocalDate breedDate;
    private LocalDate expectedHatchDate;
    private LocalDate actualHatchDate;
    private Integer eggQuantity;
    private BigDecimal hatchRate;
    private String breedingBase;
    private String breeder;
    private BigDecimal temperature;
    private BigDecimal humidity;
    private String feedType;
    private String growthStage;
    private String status;
    private String remark;
}
