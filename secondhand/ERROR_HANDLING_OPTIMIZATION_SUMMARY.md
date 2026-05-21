# 错误处理优化完成说明

## 问题描述

用户反馈：在页面测试时发现，无论什么业务逻辑异常，页面都只会弹出500报错。特别是Token失效时应该返回HTTP 401，但实际返回的是HTTP 500，导致网关/监控会误判为服务器故障。

## 解决方案

### 后端修改（已完成）✅

#### 1. 网关层鉴权过滤器
**文件**: `04-gateway/src/main/java/com/buka/gateway/filter/SaTokenAuthFilter.java`

**功能**:
- 在网关层统一进行Token验证
- Token失效时直接返回HTTP 401状态码
- 提供清晰的错误消息（如"登录已过期"、"请先登录"等）
- 白名单路径不需要鉴权（登录接口、文档接口等）

**关键代码**:
```java
try {
    StpUtil.checkLogin();
    // 将用户ID放入请求头，供下游服务使用
    Object loginId = StpUtil.getLoginId();
    exchange.getRequest().mutate()
            .header("X-User-Id", String.valueOf(loginId))
            .build();
} catch (NotLoginException e) {
    return writeErrorResponse(exchange, HttpStatus.UNAUTHORIZED, 
            resolveNotLoginMessage(e));
}
```

#### 2. 全局异常处理器增强
**文件**: `02-common/common-security/src/main/java/com/buka/common/security/handler/GlobalExceptionHandler.java`

**新增功能**:
- 参数校验异常处理（MethodArgumentNotValidException）
- 非法参数异常处理（IllegalArgumentException）
- 空指针异常处理（NullPointerException）
- 通用异常处理（Exception）

**处理逻辑**:
- **NotLoginException**: HTTP 401 + 业务码401 + 详细消息
- **SaTokenException**: HTTP 401 + 业务码401
- **BusinessException**: HTTP 200 + 对应业务码（401时使用unauthorized方法）
- **RuntimeException**: HTTP 200 + 业务码500
- **ValidationException**: HTTP 200 + 业务码400
- **其他Exception**: HTTP 200 + 业务码500

#### 3. 网关依赖和配置
**文件**: 
- `04-gateway/pom.xml` - 添加Sa-Token依赖
- `04-gateway/src/main/resources/application.yml` - 添加Sa-Token和Redis配置

**添加的依赖**:
```xml
<!-- Sa-Token 网关鉴权 -->
<dependency>
    <groupId>cn.dev33</groupId>
    <artifactId>sa-token-reactor-spring-boot3-starter</artifactId>
    <version>1.37.0</version>
</dependency>
<!-- Sa-Token 整合 Redis -->
<dependency>
    <groupId>cn.dev33</groupId>
    <artifactId>sa-token-redis-jackson</artifactId>
    <version>1.37.0</version>
</dependency>
```

### 前端修改指南（需要你自行修改）⚠️

详见文档：[FRONTEND_ERROR_HANDLING_GUIDE.md](./FRONTEND_ERROR_HANDLING_GUIDE.md)

**主要修改点**:

1. **axios响应拦截器**
   - 检查HTTP状态码
   - 检查业务码（response.data.code）
   - 对401错误特殊处理（清除token、跳转登录页）
   - 对其他错误显示友好提示

2. **axios请求拦截器**
   - 自动携带Token到请求头
   - 格式：`Authorization: Bearer {token}`

3. **业务代码错误处理**
   - try-catch捕获异常
   - 拦截器已处理的错误不需要重复提示
   - Loading状态管理

## 错误处理流程

### 场景1：Token失效

```
用户请求 → 网关过滤器
         ↓
    Token验证失败
         ↓
    返回 HTTP 401
    Body: {"code": 401, "msg": "登录已过期，请重新登录", "data": null}
         ↓
    前端拦截器收到
         ↓
    清除本地token
         ↓
    跳转到登录页
```

### 场景2：业务逻辑错误

```
用户请求 → 网关（Token验证通过）→ 微服务
                                    ↓
                              业务逻辑异常
                                    ↓
                              抛出 BusinessException(400, "库存不足")
                                    ↓
                              GlobalExceptionHandler捕获
                                    ↓
                              返回 HTTP 200
                              Body: {"code": 400, "msg": "库存不足", "data": null}
                                    ↓
                              前端拦截器收到
                                    ↓
                              显示错误提示："库存不足"
```

### 场景3：参数校验失败

```
用户请求 → 网关（Token验证通过）→ 微服务
                                    ↓
                              @Valid校验失败
                                    ↓
                              MethodArgumentNotValidException
                                    ↓
                              GlobalExceptionHandler捕获
                                    ↓
                              返回 HTTP 200
                              Body: {"code": 400, "msg": "手机号: 手机号格式不正确", "data": null}
                                    ↓
                              前端拦截器收到
                                    ↓
                              显示错误提示
```

## 错误码规范

| HTTP状态码 | 业务码 | 说明 | 前端处理方式 |
|-----------|--------|------|------------|
| 200 | 200 | 成功 | 正常处理数据 |
| 200 | 401 | Token失效 | 跳转登录页 |
| 200 | 400 | 参数错误 | 显示错误消息 |
| 200 | 403 | 禁止访问 | 显示权限提示 |
| 200 | 404 | 资源不存在 | 显示404提示 |
| 200 | 500 | 业务错误 | 显示错误消息 |
| 401 | 401 | 未授权（网关） | 跳转登录页 |
| 403 | - | 禁止访问（网关） | 显示权限提示 |
| 404 | - | 资源不存在（网关） | 显示404提示 |
| 500 | - | 服务器错误（网关） | 显示服务器错误 |

## 测试建议

### 1. Token失效测试
- 登录后等待token过期（或手动删除token）
- 发起任意需要认证的请求
- **预期结果**: 弹出"登录已过期，请重新登录"提示，并自动跳转到登录页

### 2. 业务错误测试
- 提交非法数据（如价格为负数）
- 执行违反业务规则的操作（如购买自己的商品）
- **预期结果**: 弹出具体的错误提示，如"商品价格必须大于0"

### 3. 参数校验测试
- 提交表单时留空必填字段
- 输入格式错误的数据（如错误的手机号）
- **预期结果**: 弹出参数校验失败的提示

### 4. 权限测试
- 尝试操作不属于自己的资源
- 使用普通用户访问管理员接口
- **预期结果**: 弹出"无权操作此资源"或"需要管理员权限"提示

## 注意事项

### 后端
1. ✅ 所有异常都不会返回HTTP 500（除非真正的服务器内部错误）
2. ✅ Token失效统一返回HTTP 401
3. ✅ 业务异常返回HTTP 200 + 业务码
4. ✅ 错误消息清晰友好

### 前端
1. ⚠️ 需要实现统一的错误拦截器
2. ⚠️ 优先检查HTTP状态码，再检查业务码
3. ⚠️ 401错误要清除token并跳转登录页
4. ⚠️ 避免重复显示错误提示

## 相关文档

1. [前端错误处理修改指南](./FRONTEND_ERROR_HANDLING_GUIDE.md) - 详细的前端修改步骤
2. [业务异常使用示例](./BUSINESS_EXCEPTION_USAGE.md) - 如何正确使用BusinessException

## 总结

✅ **后端已完成**:
- 网关层统一鉴权，Token失效返回HTTP 401
- 全局异常处理器完善，各类异常都有明确的处理方式
- 错误消息清晰友好，便于用户理解

⚠️ **前端需要修改**:
- 实现axios拦截器统一处理错误
- 根据HTTP状态码和业务码进行不同处理
- 对401错误进行特殊处理（清除token、跳转登录页）

这样修改后，用户将看到清晰的错误提示，而不是笼统的"500错误"，大大提升用户体验。
