package com.buka.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buka.common.pojo.entity.UserAccount;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户账号Mapper（跨服务访问user-service数据库）
 */
@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccount> {
}
