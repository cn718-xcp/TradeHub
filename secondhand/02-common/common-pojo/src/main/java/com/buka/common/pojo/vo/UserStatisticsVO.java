// UserStatisticsVO.java
package com.buka.common.pojo.vo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
@Schema(description = "用户统计VO")
public class UserStatisticsVO {
    @Schema(description = "总用户数")
    private Long totalUsers;
    @Schema(description = "今日新增用户数")
    private Long todayNewUsers;
    @Schema(description = "正常用户数")
    private Long activeUsers;
    @Schema(description = "封禁用户数")
    private Long bannedUsers;
}