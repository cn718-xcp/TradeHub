package com.buka.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buka.common.pojo.entity.AdminAccount;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员账号Mapper
 */
@Mapper
public interface AdminAccountMapper extends BaseMapper<AdminAccount> {
}
