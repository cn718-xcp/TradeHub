# 订单接口 401 问题 - 快速解决方案

## 问题现象
- 点击「我的订单」后，页面突然跳转到登录页
- 浏览器出现红色提示框（一闪而过）
- 商品接口正常，只有订单接口有问题

## 根本原因
trade-service 的 Sa-Token 配置缺失或未生效，导致无法识别前端发送的 `Authorization: Bearer <token>` 请求头。

## 快速解决步骤

### ⚡ 最快解决方案（3 步搞定）

#### 步骤 1：确认配置文件已包含 Sa-Token 配置
✅ 已确认 `trade-service/src/main/resources/application.yml` 第 60-71 行已有正确配置：
```yaml
sa-token:
  token-name: Authorization
  token-prefix: Bearer
  is-read-header: true
  is-read-cookie: false
  timeout: 2592000
  is-concurrent: true
  is-share: true
  token-style: uuid
  is-log: false
  active-timeout: -1
```

#### 步骤 2：重启 trade-service（关键！）

**方式 A：使用自动化脚本（推荐）**
```powershell
# 在项目根目录执行
.\restart-trade-service.ps1
```

**方式 B：手动重启**
1. 在 IDE 中停止 TradeApplication
2. 重新启动 TradeApplication
3. 等待控制台显示 "Started TradeApplication"

#### 步骤 3：重新登录并测试
1. 清除浏览器缓存（Ctrl + Shift + Delete）
2. 重新登录系统
3. 点击「我的订单」
4. ✅ 应该能正常显示订单列表

---

## 如果问题仍然存在

### 检查清单

#### ✓ 1. 检查 trade-service 是否正常运行
```powershell
# 检查端口 8083 是否被监听
Get-NetTCPConnection -LocalPort 8083 -ErrorAction SilentlyContinue
```
如果没有输出，说明服务未启动。

#### ✓ 2. 检查 Nacos 配置（如果使用）
1. 访问 http://127.0.0.1:8848/nacos
2. 找到 `sh-trade.yaml` 配置
3. 确保包含 sa-token 配置（见上方配置内容）
4. 发布后重启 trade-service

详细操作见：[NACOS_CONFIG_CHECK.md](./NACOS_CONFIG_CHECK.md)

#### ✓ 3. 检查 Redis 是否运行
```powershell
# 检查 Redis 端口 6379
Get-NetTCPConnection -LocalPort 6379 -ErrorAction SilentlyContinue
```
Sa-Token 需要 Redis 存储 token 信息。

#### ✓ 4. 使用诊断脚本
```powershell
.\diagnose-trade-service.ps1
```
该脚本会自动检查所有配置并测试接口。

---

## 技术细节

### 为什么会出现这个问题？

1. **前端发送的请求格式**：
   ```
   Authorization: Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...
   ```

2. **Sa-Token 默认行为**：
   - 默认读取的请求头名称是 `satoken`
   - 不会自动识别 `Authorization` 头

3. **配置的作用**：
   ```yaml
   sa-token:
     token-name: Authorization    # 告诉 Sa-Token 从 Authorization 头读取
     token-prefix: Bearer         # 去掉 "Bearer " 前缀
     is-read-header: true         # 从请求头读取（而不是 Cookie）
   ```

### 为什么商品接口正常？
- `/product/list` 接口没有 `@SaCheckLogin` 注解，不需要登录
- `/order/list` 接口有 `@SaCheckLogin` 注解，必须验证登录状态

### 其他服务为什么正常？
- user-service、product-service、interaction-service 的 application.yml 中都有 Sa-Token 配置
- trade-service 之前缺少这个配置（现已添加）

---

## 验证是否解决

### 方法 1：浏览器开发者工具
1. 按 F12 打开开发者工具
2. 切换到 Network 标签
3. 点击「我的订单」
4. 查看 `/api/order/list` 请求：
   - ✅ 状态码：200
   - ✅ Response：返回订单数据
   - ❌ 状态码：401（仍未解决）

### 方法 2：直接测试接口
```powershell
# 获取 token（从浏览器 localStorage 或 Cookie）
$token = "你的token"

# 测试接口
$headers = @{
    "Authorization" = "Bearer $token"
}
Invoke-RestMethod -Uri "http://localhost:8083/order/list?pageNum=1&pageSize=10" -Method Get -Headers $headers
```

---

## 相关文件

- **配置文件**：`03-service/trade-service/src/main/resources/application.yml`
- **控制器**：`03-service/trade-service/src/main/java/com/buka/trade/controller/OrderController.java`
- **Sa-Token 配置类**：`02-common/common-security/src/main/java/com/buka/common/security/util/SaTokenConfig.java`

## 辅助脚本

- `restart-trade-service.ps1` - 快速重启 trade-service
- `diagnose-trade-service.ps1` - 完整诊断工具
- `NACOS_CONFIG_CHECK.md` - Nacos 配置检查指南

---

## 常见问题 FAQ

### Q: 重启后还是 401 怎么办？
A: 
1. 确认确实重启了（查看启动时间）
2. 检查 Nacos 配置是否覆盖了本地配置
3. 重新登录获取新 token
4. 检查 Redis 是否正常运行

### Q: 能否不使用 Nacos？
A: 可以，注释掉 application.yml 中的这行：
```yaml
spring:
  config:
    import:
      # - nacos:sh-trade.yaml?optional=true  # 注释掉
```

### Q: 为什么配置已经存在但还是不行？
A: Spring Boot 启动时加载配置，修改配置后必须重启才能生效。

### Q: 其他微服务会影响吗？
A: 不会，每个服务的 Sa-Token 配置是独立的，只要都连接同一个 Redis 就能共享登录状态。

---

## 需要帮助？

如果按照以上步骤操作后仍有问题，请提供：
1. 浏览器 Network 面板中 `/api/order/list` 的请求和响应截图
2. trade-service 的启动日志
3. 运行 `.\diagnose-trade-service.ps1` 的输出结果
