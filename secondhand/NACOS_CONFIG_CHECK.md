# Nacos 配置检查与同步指南

## 问题说明
如果 trade-service 的本地 application.yml 中已有 Sa-Token 配置，但仍然返回 401，很可能是 Nacos 配置中心的配置覆盖了本地配置。

## 检查步骤

### 1. 访问 Nacos 控制台
打开浏览器访问：http://127.0.0.1:8848/nacos

默认登录凭证：
- 用户名：nacos
- 密码：nacos

### 2. 查找 trade-service 配置
1. 点击左侧菜单 "配置管理" -> "配置列表"
2. 在搜索框中输入：`sh-trade`
3. 找到 Data ID 为 `sh-trade.yaml` 的配置项
4. 点击 "编辑" 按钮

### 3. 检查配置内容
查看配置文件中是否有 `sa-token` 相关配置。

**如果存在 sa-token 配置**，确保它包含以下内容：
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

**如果不存在 sa-token 配置**，需要添加上述配置。

### 4. 发布配置
1. 修改完成后，点击页面底部的 "发布" 按钮
2. 确认发布成功

### 5. 重启 trade-service
Nacos 配置更新后，需要重启 trade-service 才能使新配置生效：

**方式 1：使用脚本重启**
```powershell
.\restart-trade-service.ps1
```

**方式 2：手动重启**
1. 在 IDE 中停止 TradeApplication
2. 重新启动 TradeApplication
3. 等待服务完全启动

### 6. 验证配置是否生效

#### 方法 1：查看启动日志
启动 trade-service 时，查看控制台日志中是否有类似输出：
```
Loading config from Nacos: sh-trade.yaml
Sa-Token config loaded successfully
```

#### 方法 2：使用诊断脚本
```powershell
.\diagnose-trade-service.ps1
```

#### 方法 3：浏览器开发者工具
1. 打开浏览器开发者工具（F12）
2. 切换到 Network 标签
3. 点击「我的订单」
4. 查看 `/api/order/list` 请求：
   - 状态码应该是 200（而不是 401）
   - Response 中应该返回订单数据

## 常见问题

### Q1: 为什么 Nacos 配置会覆盖本地配置？
A: Spring Cloud 配置加载顺序是：
1. Bootstrap 配置
2. Nacos 远程配置
3. 本地 application.yml

Nacos 配置的优先级更高，会覆盖本地相同 key 的配置。

### Q2: 如何避免 Nacos 覆盖本地配置？
A: 有以下几种方式：
1. **推荐**：在 Nacos 中维护完整的配置
2. 使用不同的 profile（如 dev、prod）
3. 在 application.yml 中使用更高的优先级配置

### Q3: 如果不想使用 Nacos 怎么办？
A: 可以修改 `application.yml`，注释掉 Nacos 配置导入：
```yaml
spring:
  config:
    import:
      # - nacos:sh-trade.yaml?optional=true  # 注释掉这行
```

### Q4: Redis 连接失败会导致 401 吗？
A: 会的。Sa-Token 使用 Redis 存储 token 信息，如果 Redis 连接失败：
- 无法验证 token 有效性
- 会返回 401 错误

检查 Redis 是否运行：
```powershell
# 检查 Redis 端口
Get-NetTCPConnection -LocalPort 6379 -ErrorAction SilentlyContinue
```

## 完整配置示例

以下是 sh-trade.yaml 的完整配置示例：

```yaml
# Sa-Token 配置（必须与其他服务保持一致）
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

# Redis 配置（Sa-Token 需要）
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      database: 0

# 其他业务配置...
```

## 验证清单

完成以下检查后，问题应该得到解决：

- [ ] Nacos 中 sh-trade.yaml 包含正确的 sa-token 配置
- [ ] trade-service 已重启
- [ ] Redis 服务正常运行
- [ ] 前端 token 有效（未过期）
- [ ] 浏览器开发者工具中 /api/order/list 返回 200

## 联系支持

如果按照以上步骤操作后仍有问题，请提供以下信息：
1. 浏览器开发者工具 Network 面板中 /api/order/list 的请求和响应详情
2. trade-service 启动日志
3. Nacos 中 sh-trade.yaml 的完整配置内容
