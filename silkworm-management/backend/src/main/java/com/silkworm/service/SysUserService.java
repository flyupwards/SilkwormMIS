package com.silkworm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.silkworm.dto.LoginDTO;
import com.silkworm.entity.SysUser;
import com.silkworm.vo.LoginVO;

public interface SysUserService extends IService<SysUser> {
    
    LoginVO login(LoginDTO loginDTO);
    
    SysUser getByUsername(String username);
}
