package com.silkworm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.silkworm.entity.Warehouse;
import com.silkworm.mapper.WarehouseMapper;
import com.silkworm.service.WarehouseService;
import org.springframework.stereotype.Service;

@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> 
        implements WarehouseService {
}
