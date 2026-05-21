package com.buka.user.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.core.constant.RedisConstants;
import com.buka.common.pojo.dto.ChangePasswordDTO;
import com.buka.common.pojo.dto.LoginDTO;
import com.buka.common.pojo.dto.RegisterDTO;
import com.buka.common.pojo.dto.ResetPasswordDTO;
import com.buka.common.pojo.dto.UpdateUserInfoDTO;
import com.buka.common.pojo.entity.UserAccount;
import com.buka.common.pojo.entity.UserInfo;
import com.buka.common.pojo.vo.UserPublicProfileVO;
import com.buka.user.mapper.UserAccountMapper;
import com.buka.user.mapper.UserInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final StringRedisTemplate stringRedisTemplate;
    private final UserAccountMapper userAccountMapper;
    private final UserInfoMapper userInfoMapper;
    @Autowired
    private ExecutorService businessExecutor;

    /**
     * MD5加密工具方法
     */
    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }

    // 1. 发送验证码 (模拟发送，实际项目接阿里云/腾讯云)
    public void sendCode(String phone) {
        // 这里为了演示，直接把验证码设为 123456，并存入Redis
        String code = "123456";
        //多线程
        businessExecutor.submit(() -> {
            try {
                // 模拟短信SDK调用（耗时1-2秒）
                Thread.sleep(1500);
                System.out.println("【短信服务】向" + phone + "发送验证码：" + code);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // 记录异常日志
            }
        });
        
        // 存入 Redis
        stringRedisTemplate.opsForValue().set(RedisConstants.LOGIN_CODE_KEY + phone, code, 
                                                RedisConstants.LOGIN_CODE_TTL, TimeUnit.MINUTES);
    }

    // 2. 注册
    public void register(RegisterDTO dto) {
        // 校验验证码
        String cacheCode = stringRedisTemplate.opsForValue().get(RedisConstants.LOGIN_CODE_KEY + dto.getPhone());
        if (!dto.getCode().equals(cacheCode)) {
            throw new RuntimeException("验证码错误");
        }

        // 校验手机号是否已注册
        Long count = userAccountMapper.selectCount(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getPhone, dto.getPhone()));
        if (count > 0) {
            throw new RuntimeException("手机号已注册");
        }

        // 新建账号 (密码MD5加密后存储)
        UserAccount account = new UserAccount();
        account.setPhone(dto.getPhone());
        account.setPassword(md5(dto.getPassword())); // MD5加密
        userAccountMapper.insert(account);

        // 初始化 user_info 表，保存用户昵称
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(account.getId());
        userInfo.setNickname(dto.getNickname());
        userInfo.setIntroduction("");
        userInfo.setCreditScore(100);
        userInfoMapper.insert(userInfo);

        // 删除验证码
        stringRedisTemplate.delete(RedisConstants.LOGIN_CODE_KEY + dto.getPhone());
    }

    // 3. 登录
    public String login(LoginDTO dto) {
        // 1. 查找用户
        UserAccount user = userAccountMapper.selectOne(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getPhone, dto.getPhone()));
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 校验逻辑 (验证码登录 or 密码登录)
        if (dto.getLoginType() == 1) {
            String cacheCode = stringRedisTemplate.opsForValue().get(RedisConstants.LOGIN_CODE_KEY + dto.getPhone());
            if (!dto.getCode().equals(cacheCode)) {
                throw new RuntimeException("验证码错误");
            }
        } else {
            // 密码登录：前端传的是MD5加密后的密码
            String inputPassword = dto.getPassword() != null ? dto.getPassword().trim() : "";
            String dbPassword = user.getPassword() != null ? user.getPassword().trim() : "";
            
            System.out.println("========================================");
            System.out.println("[DEBUG] 登录调试信息:");
            System.out.println("[DEBUG] 手机号: " + dto.getPhone());
            System.out.println("[DEBUG] 输入密码长度: " + inputPassword.length());
            System.out.println("[DEBUG] 数据库密码长度: " + dbPassword.length());
            System.out.println("[DEBUG] 输入密码: '" + inputPassword + "'");
            System.out.println("[DEBUG] 数据库密码: '" + dbPassword + "'");
            
            // 判断前端传的是否为MD5（32位十六进制字符串）
            boolean isMd5Input = inputPassword.length() == 32 && inputPassword.matches("[a-f0-9]+");
            boolean isMd5Db = dbPassword.length() == 32 && dbPassword.matches("[a-f0-9]+");
            
            System.out.println("[DEBUG] 输入是否为MD5: " + isMd5Input);
            System.out.println("[DEBUG] 数据库是否为MD5: " + isMd5Db);
            
            // 调试：打印两种情况的MD5值
            if (!isMd5Input) {
                System.out.println("[DEBUG] 输入密码的MD5: " + md5(inputPassword));
            }
            if (!isMd5Db) {
                System.out.println("[DEBUG] 数据库密码的MD5: " + md5(dbPassword));
            }
            
            boolean passwordMatch;
            if (isMd5Input && !isMd5Db) {
                // 前端传MD5，数据库是明文：将数据库密码MD5后比较
                String dbPasswordMd5 = md5(dbPassword);
                System.out.println("[DEBUG] 数据库密码MD5: " + dbPasswordMd5);
                passwordMatch = inputPassword.equalsIgnoreCase(dbPasswordMd5);
            } else if (!isMd5Input && isMd5Db) {
                // 前端传明文，数据库是MD5：将输入密码MD5后比较
                String inputPasswordMd5 = md5(inputPassword);
                System.out.println("[DEBUG] 输入密码MD5: " + inputPasswordMd5);
                passwordMatch = inputPasswordMd5.equalsIgnoreCase(dbPassword);
            } else {
                // 两者格式相同，直接比较
                passwordMatch = inputPassword.equals(dbPassword);
            }
            
            System.out.println("[DEBUG] 密码是否匹配: " + passwordMatch);
            System.out.println("========================================");
            
            if (!passwordMatch) {
                throw new RuntimeException("密码错误");
            }
        }

        // 3. 登录成功，生成Token
        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }

    // 4. 登出
    public void logout() {
        StpUtil.logout();
    }

    // 5. 编辑个人信息
    public void updateUserInfo(UpdateUserInfoDTO dto) {
        // 获取当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 查询用户信息记录
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getUserId, userId));
        
        if (userInfo == null) {
            // 如果不存在，创建新的用户信息记录
            userInfo = new UserInfo();
            userInfo.setUserId(userId);
        }
        
        // 更新字段（只更新非空字段）
        if (StringUtils.hasText(dto.getNickname())) {
            userInfo.setNickname(dto.getNickname());
        }
        if (StringUtils.hasText(dto.getAvatar())) {
            userInfo.setAvatar(dto.getAvatar());
        }
        if (StringUtils.hasText(dto.getIntroduction())) {
            userInfo.setIntroduction(dto.getIntroduction());
        }
        
        // 保存或更新
        if (userInfo.getId() == null) {
            userInfoMapper.insert(userInfo);
        } else {
            userInfoMapper.updateById(userInfo);
        }
    }

    // 6. 修改密码
    public void changePassword(ChangePasswordDTO dto) {
        // 获取当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 查询用户账号
        UserAccount user = userAccountMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证原密码
        if (!dto.getOldPassword().equals(user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        // 更新密码（MD5加密后存储）
        user.setPassword(md5(dto.getNewPassword()));
        userAccountMapper.updateById(user);
        
        // 登出，让用户重新登录
        StpUtil.logout();
    }

    // 7. 发送重置密码验证码
    public void sendResetPasswordCode(String phone) {
        // 验证手机号是否已注册
        UserAccount user = userAccountMapper.selectOne(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getPhone, phone));
        if (user == null) {
            throw new RuntimeException("该手机号未注册");
        }
        
        // 生成验证码
        String code = "123456";
        
        // 异步发送短信
        businessExecutor.submit(() -> {
            try {
                Thread.sleep(1500);
                System.out.println("【短信服务】向" + phone + "发送重置密码验证码：" + code);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        // 存入Redis
        stringRedisTemplate.opsForValue().set(
            RedisConstants.RESET_PASSWORD_CODE_KEY + phone, 
            code, 
            RedisConstants.RESET_PASSWORD_CODE_TTL, 
            TimeUnit.MINUTES
        );
    }

    // 8. 重置密码
    public void resetPassword(ResetPasswordDTO dto) {
        // 验证验证码
        String cacheCode = stringRedisTemplate.opsForValue().get(
            RedisConstants.RESET_PASSWORD_CODE_KEY + dto.getPhone()
        );
        if (!dto.getCode().equals(cacheCode)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        
        // 查找用户
        UserAccount user = userAccountMapper.selectOne(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getPhone, dto.getPhone()));
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 更新密码（MD5加密后存储）
        user.setPassword(md5(dto.getNewPassword()));
        userAccountMapper.updateById(user);
        
        // 删除验证码
        stringRedisTemplate.delete(RedisConstants.RESET_PASSWORD_CODE_KEY + dto.getPhone());
    }

    // 9. 获取用户详细信息
    public com.buka.common.pojo.entity.UserInfo getUserDetail(Long userId) {
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getUserId, userId));
        
        if (userInfo == null) {
            // 如果用户信息不存在，创建一个默认的
            userInfo = new UserInfo();
            userInfo.setUserId(userId);
            userInfo.setNickname("用户" + userId);
            userInfo.setIntroduction("");
            userInfo.setCreditScore(100);
            userInfoMapper.insert(userInfo);
        }
        
        return userInfo;
    }

    /** 批量查询公开昵称（评价列表、私信会话等展示用） */
    public List<UserPublicProfileVO> getPublicProfiles(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        Set<Long> unique = new LinkedHashSet<>();
        for (Long id : userIds) {
            if (id != null && id > 0) {
                unique.add(id);
            }
        }
        if (unique.isEmpty()) {
            return List.of();
        }

        List<UserInfo> rows = userInfoMapper.selectList(new LambdaQueryWrapper<UserInfo>()
                .in(UserInfo::getUserId, unique));
        Map<Long, UserInfo> byUserId = rows.stream()
                .collect(Collectors.toMap(UserInfo::getUserId, info -> info, (a, b) -> a));

        List<UserPublicProfileVO> result = new ArrayList<>(unique.size());
        for (Long uid : unique) {
            UserInfo info = byUserId.get(uid);
            UserPublicProfileVO vo = new UserPublicProfileVO();
            vo.setUserId(uid);
            if (info != null && StringUtils.hasText(info.getNickname())) {
                vo.setNickname(info.getNickname().trim());
                vo.setAvatar(info.getAvatar());
            } else {
                vo.setNickname("用户" + uid);
            }
            result.add(vo);
        }
        return result;
    }
}