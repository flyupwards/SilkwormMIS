package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.BreedingBatch;
import com.silkworm.mapper.BreedingBatchMapper;
import com.silkworm.service.BreedingBatchService;
import org.springframework.stereotype.Service;

@Service
public class BreedingBatchServiceImpl extends ServiceImpl<BreedingBatchMapper, BreedingBatch> 
        implements BreedingBatchService {
}
