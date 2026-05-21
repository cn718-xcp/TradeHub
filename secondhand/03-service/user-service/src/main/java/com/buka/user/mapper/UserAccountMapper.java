package com.buka.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buka.common.pojo.entity.UserAccount; // 你需要在common-pojo里创建这个实体类
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccount> {
}