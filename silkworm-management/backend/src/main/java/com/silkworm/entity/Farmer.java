package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("farmer")
public class Farmer extends BaseEntity {
    
    private String farmerNo;
    private String farmerName;
    private String idCard;
    private String phone;
    private String gender;
    private Integer age;
    private String avatar;
    private String province;
    private String city;
    private String district;
    private String town;
    private String village;
    private String address;
    private Integer householdSize;
    private BigDecimal breedingArea;
    private Integer rearingHouse;
    private Integer experienceYears;
    private String breedingScale;
    private String cooperatives;
    private String bankName;
    private String bankAccount;
    private Integer status;
    private String remark;
}
