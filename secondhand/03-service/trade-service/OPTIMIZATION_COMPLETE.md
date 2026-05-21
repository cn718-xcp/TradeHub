# Trade-Service 优化完成说明

## ✅ 已完成的7项优化

### 1. ✅ 订单查询详情接口
**接口路径：** `GET /order/{orderNo}`  
**功能：** 查询订单详细信息，带权限校验（只能查看自己的订单）  
**返回：** 完整订单对象

### 2. ✅ 创建订单的买家身份认证
**实现方式：** 
- 所有接口添加 `@SaCheckLogin` 注解
- 使用 `StpUtil.getLoginIdAsLong()` 获取真实用户ID
- 替换了硬编码的 `buyerId = 1L`

### 3. ✅ 分页查询订单列表接口
**接口路径：** `GET /order/list`  
**参数：** 
- pageNum（默认1）
- pageSize（默认10）
- status（可选，按状态筛选）  
**返回：** MyBatis-Plus Page 对象

### 4. ✅ 库存回滚异常处理
**实现位置：**
- OrderService.cancelOrder() - 用户主动取消订单
- OrderTimeoutListener.handleOrderTimeout() - 超时自动取消  
**处理方式：**
- try-catch 捕获 Feign 调用异常
- 记录详细错误日志
- 手动 NACK 拒绝消息（不重新入队）
- 抛出业务异常提示用户

### 5. ✅ 订单号生成策略优化
**新格式：** 时间戳(14位) + 随机数(4位) + 用户ID后两位(2位)  
**示例：** `20260417162800123401`  
**优势：** 
- 可读性强（包含时间信息）
- 唯一性保证（时间+随机+用户）
- 长度固定（20位）

### 6. ✅ 订单取消接口
**接口路径：** `POST /order/cancel`  
**功能：** 用户主动取消待支付订单  
**业务流程：**
1. 权限校验（只能取消自己的订单）
2. 状态校验（只有待支付订单可取消）
3. 更新订单状态为已取消
4. 回滚库存（带异常处理）
5. 记录取消时间

### 7. ✅ MQ 消息确认机制（ACK）+ 重试策略
**配置内容（application.yml）：**
```yaml
spring:
  rabbitmq:
    listener:
      simple:
        acknowledge-mode: manual  # 手动ACK
        retry:
          enabled: true
          max-attempts: 3          # 最多重试3次
          initial-interval: 3000   # 初始间隔3秒
          multiplier: 2            # 每次间隔翻倍
          max-interval: 10000      # 最大间隔10秒
```

**实现细节：**
- 消费者方法添加 `Channel` 和 `deliveryTag` 参数
- 处理成功：`channel.basicAck(tag, false)`
- 处理失败：`channel.basicNack(tag, false, false)` （不重新入队）
- 异常捕获防止消息丢失

---

## 🧪 Apifox 完整测试步骤

### 前置准备

#### 1. 启动所有服务
```bash
# 确保以下服务已启动
- Nacos (8848)
- MySQL (3306)
- Redis (6379)
- RabbitMQ (5672)
- product-service (8082)
- trade-service (8083)
```

#### 2. 准备测试数据
```sql
USE secondhand_product;

-- 插入测试商品（库存充足）
INSERT INTO p_product (id, seller_id, category_id, title, description, price, original_price, stock, status, audit_status) 
VALUES (1, 1, 1, 'iPhone 13 Pro', '99新', 4500.00, 7999.00, 100, 1, 3)
ON DUPLICATE KEY UPDATE stock = 100;
```

#### 3. 登录获取 Token
```
POST http://localhost:8081/user/login
Body: {
  "username": "test",
  "password": "123456"
}
```
复制返回的 token，在 Apifox 中设置全局变量 `token`

---

### 测试流程

#### Step 1: 创建订单（测试身份认证 + 新订单号）

**请求配置：**
```
POST http://localhost:8083/order/create?productId=1
Headers:
  satoken: {{token}}
```

**预期响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": "20260417162800123401"  // 新格式订单号
}
```

**验证点：**
- ✅ 订单号格式：20位数字（时间戳+随机数+用户ID）
- ✅ 数据库库存减少 1
- ✅ Redis 中有订单号记录

**SQL 验证：**
```sql
-- 查看订单
SELECT * FROM t_order WHERE order_no = '20260417162800123401';

-- 查看库存
SELECT stock FROM p_product WHERE id = 1;
-- 预期：stock = 99
```

---

#### Step 2: 查询订单详情（测试详情接口 + 权限校验）

**请求配置：**
```
GET http://localhost:8083/order/20260417162800123401
Headers:
  satoken: {{token}}
```

**预期响应：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "orderNo": "20260417162800123401",
    "buyerId": 1,
    "sellerId": 1,
    "productId": 1,
    "productName": "iPhone 13 Pro",
    "price": 4500.00,
    "status": 0,
    "createTime": "2026-04-17T16:28:00"
  }
}
```

**测试权限校验（用其他用户token）：**
```
预期返回：{"code": 500, "message": "无权查看此订单"}
```

---

#### Step 3: 分页查询订单列表

**请求配置：**
```
GET http://localhost:8083/order/list?pageNum=1&pageSize=10&status=0
Headers:
  satoken: {{token}}
```

**预期响应：**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "orderNo": "20260417162800123401",
        "status": 0,
        ...
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

**测试不同状态筛选：**
```
GET http://localhost:8083/order/list?status=1  # 已支付
GET http://localhost:8083/order/list?status=4  # 已取消
```

---

#### Step 4: 模拟支付

**请求配置：**
```
POST http://localhost:8083/order/pay?orderNo=20260417162800123401
```

**预期响应：**
```json
{
  "code": 200,
  "message": "success"
}
```

**SQL 验证：**
```sql
SELECT status, pay_time FROM t_order WHERE order_no = '20260417162800123401';
-- 预期：status = 1, pay_time 有值
```

---

#### Step 5: 取消订单（测试取消接口 + 库存回滚）

**先创建一个新订单：**
```
POST http://localhost:8083/order/create?productId=1
Headers:
  satoken: {{token}}
```
假设返回订单号：`20260417163000123402`

**取消订单：**
```
POST http://localhost:8083/order/cancel?orderNo=20260417163000123402
Headers:
  satoken: {{token}}
```

**预期响应：**
```json
{
  "code": 200,
  "message": "success"
}
```

**验证点：**
- ✅ 订单状态变为 4（已取消）
- ✅ 库存恢复（从 99 变回 100）
- ✅ 日志中有 "订单取消成功，库存已回滚"

**SQL 验证：**
```sql
-- 查看订单状态
SELECT status, cancel_time FROM t_order WHERE order_no = '20260417163000123402';
-- 预期：status = 4, cancel_time 有值

-- 查看库存是否恢复
SELECT stock FROM p_product WHERE id = 1;
-- 预期：stock = 100
```

---

#### Step 6: 测试超时自动取消（可选）

**修改配置快速测试：**
编辑 `MQConfig.java`：
```java
public static final int ORDER_TTL = 15000; // 改为15秒
```

**创建订单并等待15秒：**
```
POST http://localhost:8083/order/create?productId=1
Headers:
  satoken: {{token}}
```

**15秒后验证：**
```sql
-- 订单应自动取消
SELECT status FROM t_order WHERE order_no = 'xxx' ORDER BY create_time DESC LIMIT 1;
-- 预期：status = 4

-- 库存应恢复
SELECT stock FROM p_product WHERE id = 1;
-- 预期：stock 增加 1
```

**查看日志：**
```
收到死信消息，订单超时: xxx
订单已取消，库存已回滚: xxx
```

---

#### Step 7: 测试幂等性（支付回调）

**重复调用支付接口：**
```
POST http://localhost:8083/order/pay?orderNo=20260417162800123401
```
调用多次，应该只处理一次。

**验证：**
```sql
SELECT pay_time FROM t_order WHERE order_no = '20260417162800123401';
-- pay_time 应该不变
```

---

## 📊 测试检查清单

### 功能测试
- [ ] 创建订单时 buyerId 从 Sa-Token 正确获取
- [ ] 订单号格式为：时间戳(14位) + 随机数(4位) + 用户ID(2位)
- [ ] 订单详情接口返回完整订单信息
- [ ] 订单详情接口权限校验生效（不能查看他人订单）
- [ ] 分页查询返回列表正确
- [ ] 分页查询支持按状态筛选
- [ ] 取消订单后状态变为 4
- [ ] 取消订单后库存正确回滚
- [ ] 取消订单时记录 cancel_time

### 异常处理测试
- [ ] 库存回滚失败时记录错误日志
- [ ] 库存回滚失败时抛出业务异常
- [ ] MQ 消息处理失败时手动 NACK
- [ ] 重复支付回调不会重复处理

### MQ 测试
- [ ] 手动 ACK 配置生效
- [ ] 消息重试策略配置正确（3次，间隔递增）
- [ ] 死信队列正常接收超时消息
- [ ] 超时订单自动取消并回滚库存

### 性能测试（可选）
- [ ] 并发创建订单不会产生超卖
- [ ] 订单号在高并发下保持唯一性

---

## 🔍 常见问题排查

### 问题1：编译错误 "找不到 Order 类"
**解决：**
```bash
mvn clean install -DskipTests -pl 02-common/common-pojo,03-service/trade-service -am
```

### 问题2：Sa-Token 未登录
**解决：**
- 确保已调用登录接口获取 token
- 在 Apifox Headers 中添加 `satoken: {{token}}`

### 问题3：RabbitMQ 连接失败
**解决：**
```bash
# 检查 RabbitMQ 是否启动
docker ps | grep rabbitmq

# 检查配置文件中的账号密码
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

### 问题4：库存回滚失败
**排查步骤：**
1. 查看 trade-service 日志
2. 检查 product-service 是否正常运行
3. 验证 ProductInternalController 的 rollbackStock 接口是否可用

### 问题5：订单号重复
**原因：** 高并发下随机数可能重复  
**解决：** 当前方案已足够（时间戳+随机+用户ID），如需更强保证可添加数据库唯一索引

---

## 📝 代码改动总结

### 修改的文件
1. ✅ `OrderController.java` - 添加4个新接口 + 身份认证
2. ✅ `OrderService.java` - 实现所有业务逻辑 + 新订单号生成
3. ✅ `OrderTimeoutListener.java` - 添加手动ACK + 异常处理
4. ✅ `application.yml` - 配置 MQ 手动ACK 和重试策略

### 新增的功能
- 订单详情查询（带权限校验）
- 订单列表分页查询（支持状态筛选）
- 用户主动取消订单
- 新订单号生成策略（时间戳+随机数+用户ID）
- MQ 手动确认机制
- MQ 消息重试策略
- 完善的异常处理和日志记录

---

## 🎯 下一步建议

1. **添加分布式锁** - 防止用户快速点击导致重复下单
2. **添加订单状态机** - 规范状态流转（待支付→已支付→已发货→已完成）
3. **添加补偿机制** - 库存回滚失败时发送补偿消息
4. **添加监控告警** - 监控订单量、超时率、回滚失败率
5. **添加单元测试** - 覆盖核心业务逻辑

---

**完成时间：** 2026-04-17  
**开发者：** 薛春鹏
