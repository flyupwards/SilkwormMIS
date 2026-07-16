package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.ScanRecord;
import com.silkworm.mapper.ScanRecordMapper;
import com.silkworm.service.ScanRecordService;
import org.springframework.stereotype.Service;

@Service
public class ScanRecordServiceImpl extends ServiceImpl<ScanRecordMapper, ScanRecord> 
        implements ScanRecordService {
}
