package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("traceability_log")
public class TraceabilityLog extends BaseEntity {
    
    private Long traceId;
    private String traceCode;
    private String operationType;
    private LocalDateTime operationTime;
    private String operatorType;
    private Long operatorId;
    private String operatorName;
    private String location;
    private String description;
    private String images;
    private BigDecimal longitude;
    private BigDecimal latitude;
}
