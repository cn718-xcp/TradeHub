package com.buka.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buka.common.pojo.entity.LogisticsTrack;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LogisticsTrackMapper extends BaseMapper<LogisticsTrack> {
    // MyBatis-Plus 已内置基础 CRUD，如需复杂 SQL 在此处扩展
}
