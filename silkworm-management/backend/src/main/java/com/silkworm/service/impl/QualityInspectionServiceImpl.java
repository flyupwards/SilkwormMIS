package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.QualityInspection;
import com.silkworm.mapper.QualityInspectionMapper;
import com.silkworm.service.QualityInspectionService;
import org.springframework.stereotype.Service;

@Service
public class QualityInspectionServiceImpl extends ServiceImpl<QualityInspectionMapper, QualityInspection> 
        implements QualityInspectionService {
}
