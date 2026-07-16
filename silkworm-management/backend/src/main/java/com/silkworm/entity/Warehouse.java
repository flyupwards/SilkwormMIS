package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("warehouse")
public class Warehouse extends BaseEntity {
    
    private String warehouseName;
    private String warehouseCode;
    private String address;
    private String manager;
    private String phone;
    private BigDecimal area;
    private BigDecimal temperature;
    private BigDecimal humidity;
    private Integer status;
    private String remark;
}
