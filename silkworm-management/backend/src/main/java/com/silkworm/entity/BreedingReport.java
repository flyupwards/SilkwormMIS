package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("breeding_report")
public class BreedingReport extends BaseEntity {
    
    private String reportNo;
    private Long farmerId;
    private String farmerName;
    private Long breedingId;
    private Long batchId;
    private String batchNo;
    private Long strainId;
    private String strainName;
    private LocalDate reportDate;
    private String growthStage;
    private BigDecimal feedingAmount;
    private BigDecimal temperature;
    private BigDecimal humidity;
    private Integer mortality;
    private String diseaseSituation;
    private String diseaseType;
    private Integer isEmergency;
    private String images;
    private String voiceUrl;
    private String remark;
    private String status;
    private String handler;
    private String handleResult;
    private LocalDateTime handleTime;
}
