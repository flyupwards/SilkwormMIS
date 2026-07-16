package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("scan_record")
public class ScanRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long traceId;
    private String traceCode;
    private LocalDateTime scanTime;
    private String scanType;
    private Long userId;
    private String userType;
    private String ipAddress;
    private String deviceInfo;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private LocalDateTime createTime;
}
