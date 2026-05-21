package com.buka.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buka.common.pojo.entity.UserInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户信息Mapper（跨服务访问user-service数据库）
 */
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {
}
