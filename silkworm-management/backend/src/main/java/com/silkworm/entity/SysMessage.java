package com.silkworm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_message")
public class SysMessage extends BaseEntity {
    
    private String title;
    private String content;
    private String messageType;
    private String priority;
    private String targetType;
    private String targetIds;
    private String sender;
    private LocalDateTime sendTime;
    private String status;
    private Integer readCount;
    private Integer totalCount;
}
