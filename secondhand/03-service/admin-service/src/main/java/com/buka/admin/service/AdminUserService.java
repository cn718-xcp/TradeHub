package com.buka.admin.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.admin.mapper.UserAccountMapper;
import com.buka.admin.mapper.UserInfoMapper;
import com.buka.common.pojo.dto.AdminUpdateUserDTO;
import com.buka.common.pojo.entity.UserAccount;
import com.buka.common.pojo.entity.UserInfo;
import com.buka.common.pojo.vo.CountTrendVO;
import com.buka.common.pojo.vo.UserStatisticsVO;
import com.buka.common.util.TrendDateHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员用户管理服务
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserAccountMapper userAccountMapper;
    private final UserInfoMapper userInfoMapper;

    /**
     * 分页查询用户列表（支持筛选）
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param phone    手机号（可选）
     * @param status   状态（可选）
     * @return 用户列表分页结果
     */
    public Page<UserAccount> getUserList(Integer pageNum, Integer pageSize, String phone, Integer status) {
        Page<UserAccount> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<UserAccount> wrapper = new LambdaQueryWrapper<>();
        
        // 按手机号筛选
        if (StringUtils.hasText(phone)) {
            wrapper.like(UserAccount::getPhone, phone);
        }
        
        // 按状态筛选
        if (status != null) {
            wrapper.eq(UserAccount::getStatus, status);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(UserAccount::getCreateTime);
        
        return userAccountMapper.selectPage(page, wrapper);
    }

    /**
     * 根据用户ID获取用户详细信息（包含扩展信息）
     *
     * @param userId 用户ID
     * @return 用户账号和用户信息
     */
    public UserDetailVO getUserDetail(Long userId) {
        UserAccount userAccount = userAccountMapper.selectById(userId);
        if (userAccount == null) {
            throw new RuntimeException("用户不存在");
        }

        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getUserId, userId));

        UserDetailVO vo = new UserDetailVO();
        vo.setUserAccount(userAccount);
        vo.setUserInfo(userInfo);
        return vo;
    }

    /**
     * 管理员编辑用户信息
     *
     * @param userId 用户ID
     * @param dto    更新信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long userId, AdminUpdateUserDTO dto) {
        // 1. 验证用户是否存在
        UserAccount userAccount = userAccountMapper.selectById(userId);
        if (userAccount == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 查询或创建用户扩展信息
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getUserId, userId));

        if (userInfo == null) {
            userInfo = new UserInfo();
            userInfo.setUserId(userId);
        }

        // 3. 更新字段
        if (StringUtils.hasText(dto.getNickname())) {
            userInfo.setNickname(dto.getNickname());
        }
        if (StringUtils.hasText(dto.getAvatar())) {
            userInfo.setAvatar(dto.getAvatar());
        }
        if (StringUtils.hasText(dto.getIntroduction())) {
            userInfo.setIntroduction(dto.getIntroduction());
        }
        if (StringUtils.hasText(dto.getRealName())) {
            userInfo.setRealName(dto.getRealName());
        }
        if (StringUtils.hasText(dto.getIdCard())) {
            userInfo.setIdCard(dto.getIdCard());
        }
        if (dto.getCreditScore() != null) {
            userInfo.setCreditScore(dto.getCreditScore());
        }

        // 4. 保存或更新
        if (userInfo.getId() == null) {
            userInfoMapper.insert(userInfo);
        } else {
            userInfoMapper.updateById(userInfo);
        }
    }

    /**
     * 封禁用户
     *
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void banUser(Long userId) {
        UserAccount userAccount = userAccountMapper.selectById(userId);
        if (userAccount == null) {
            throw new RuntimeException("用户不存在");
        }

        if (userAccount.getStatus() == 0) {
            throw new RuntimeException("用户已被封禁");
        }

        userAccount.setStatus(0);
        userAccountMapper.updateById(userAccount);
    }

    /**
     * 解封用户
     *
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void unbanUser(Long userId) {
        UserAccount userAccount = userAccountMapper.selectById(userId);
        if (userAccount == null) {
            throw new RuntimeException("用户不存在");
        }

        if (userAccount.getStatus() == 1) {
            throw new RuntimeException("用户处于正常状态");
        }

        userAccount.setStatus(1);
        userAccountMapper.updateById(userAccount);
    }

    /**
     * 用户详情VO（内部类）
     */
    @lombok.Data
    public static class UserDetailVO {
        private UserAccount userAccount;
        private UserInfo userInfo;
    }
    // AdminUserService.java（新增方法）
    public UserStatisticsVO getUserStatistics() {
        UserStatisticsVO vo = new UserStatisticsVO();
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);

        // 总用户数
        vo.setTotalUsers(userAccountMapper.selectCount(null));
        // 今日新增用户数
        vo.setTodayNewUsers(userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().between(UserAccount::getCreateTime, todayStart, todayEnd)
        ));
        // 正常用户数（status=1）
        vo.setActiveUsers(userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getStatus, 1)
        ));
        // 封禁用户数（status=0）
        vo.setBannedUsers(userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getStatus, 0)
        ));
        return vo;
    }

    public CountTrendVO getNewUserTrend(int days) {
        CountTrendVO vo = new CountTrendVO();
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        TrendDateHelper.forEachDay(days, (day, label) -> {
            dates.add(label);
            counts.add(userAccountMapper.selectCount(
                new LambdaQueryWrapper<UserAccount>().between(
                    UserAccount::getCreateTime,
                    TrendDateHelper.dayStart(day),
                    TrendDateHelper.dayEnd(day)
                )
            ));
        });
        vo.setDates(dates);
        vo.setCounts(counts);
        return vo;
    }
}
