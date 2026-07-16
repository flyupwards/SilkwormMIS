package com.silkworm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.silkworm.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
