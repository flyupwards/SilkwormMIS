package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("silkworm_strain")
public class SilkwormStrain extends BaseEntity {
    
    private String strainCode;
    private String strainName;
    private String strainType;
    private String origin;
    private Integer breedYear;
    private String breeder;
    private String characteristics;
    private String suitableArea;
    private String cocoonQuality;
    private String silkQuality;
    private String diseaseResistance;
    private String description;
    private String images;
    private Integer status;
}
