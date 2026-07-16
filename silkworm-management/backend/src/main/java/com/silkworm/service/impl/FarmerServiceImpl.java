package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.Farmer;
import com.silkworm.mapper.FarmerMapper;
import com.silkworm.service.FarmerService;
import org.springframework.stereotype.Service;

@Service
public class FarmerServiceImpl extends ServiceImpl<FarmerMapper, Farmer> 
        implements FarmerService {
}
