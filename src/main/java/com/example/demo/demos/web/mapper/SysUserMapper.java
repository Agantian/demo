package com.example.demo.demos.web.mapper;

import com.example.demo.demos.web.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper {

    SysUser findByUsername(String username);
}
