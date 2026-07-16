package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.SilkwormStrain;
import com.silkworm.mapper.SilkwormStrainMapper;
import com.silkworm.service.SilkwormStrainService;
import org.springframework.stereotype.Service;

@Service
public class SilkwormStrainServiceImpl extends ServiceImpl<SilkwormStrainMapper, SilkwormStrain> 
        implements SilkwormStrainService {
}
