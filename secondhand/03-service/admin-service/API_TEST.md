# 管理员接口API测试说明

## 前置准备

### 1. 执行数据库脚本
```bash
# 执行管理员表创建脚本（可选，当前使用Redis存储管理员信息）
mysql -u root -p < schema.sql

# 执行测试数据脚本
mysql -u root -p < test-data.sql
```

### 2. 启动服务
确保以下服务已启动：
- Nacos (127.0.0.1:8848)
- Redis (127.0.0.1:6379)
- MySQL (127.0.0.1:3306)
- admin-service (端口: 8085)

### 3. 访问Knife4j文档
浏览器打开：http://localhost:8085/doc.html

---

## 接口列表

### 1. 管理员登录
**接口**: `POST /admin/auth/login`

**请求体**:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9..."
}
```

**说明**: 
- 返回的token需要在后续请求中添加到请求头
- 请求头格式: `satoken: {token值}`

---

### 2. 管理员登出
**接口**: `POST /admin/auth/logout`

**请求头**:
```
satoken: {登录返回的token}
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": null
}
```

---

### 3. 用户列表（分页+筛选）
**接口**: `GET /admin/user/list`

**请求头**:
```
satoken: {登录返回的token}
```

**查询参数**:
- pageNum: 页码（默认1）
- pageSize: 每页大小（默认10）
- phone: 手机号筛选（可选）
- status: 状态筛选 1-正常 0-封禁（可选）

**示例URL**:
```
http://localhost:8085/admin/user/list?pageNum=1&pageSize=10&status=1
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "phone": "13800138000",
        "password": "123456",
        "status": 1,
        "createTime": "2024-01-01T12:00:00",
        "updateTime": "2024-01-01T12:00:00"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 4. 获取用户详细信息
**接口**: `GET /admin/user/{id}`

**请求头**:
```
satoken: {登录返回的token}
```

**路径参数**:
- id: 用户ID

**示例URL**:
```
http://localhost:8085/admin/user/1
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "userAccount": {
      "id": 1,
      "phone": "13800138000",
      "status": 1
    },
    "userInfo": {
      "id": 1,
      "userId": 1,
      "nickname": "测试用户1",
      "avatar": "https://example.com/avatar1.jpg",
      "introduction": "我是测试用户1",
      "realName": "张三",
      "creditScore": 100
    }
  }
}
```

---

### 5. 编辑用户信息
**接口**: `PUT /admin/user/{id}`

**请求头**:
```
satoken: {登录返回的token}
Content-Type: application/json
```

**路径参数**:
- id: 用户ID

**请求体**:
```json
{
  "nickname": "新昵称",
  "avatar": "https://example.com/new-avatar.jpg",
  "introduction": "新的个人简介",
  "realName": "新姓名",
  "creditScore": 90
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": null
}
```

---

### 6. 封禁用户
**接口**: `POST /admin/user/ban/{id}`

**请求头**:
```
satoken: {登录返回的token}
```

**路径参数**:
- id: 用户ID

**示例URL**:
```
http://localhost:8085/admin/user/ban/1
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": null
}
```

**说明**: 
- 封禁后用户status变为0
- 被封禁的用户无法登录系统

---

### 7. 解封用户
**接口**: `POST /admin/user/unban/{id}`

**请求头**:
```
satoken: {登录返回的token}
```

**路径参数**:
- id: 用户ID

**示例URL**:
```
http://localhost:8085/admin/user/unban/1
```

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": null
}
```

**说明**: 
- 解封后用户status变为1
- 用户可以正常登录

---

## Postman测试流程

### 步骤1: 登录获取Token
1. 创建POST请求到 `http://localhost:8085/admin/auth/login`
2. Body选择raw -> JSON，输入:
```json
{
  "username": "admin",
  "password": "admin123"
}
```
3. 发送请求，复制响应中的token

### 步骤2: 设置环境变量
在Postman中设置环境变量:
- 变量名: `admin_token`
- 变量值: 复制的token

### 步骤3: 测试其他接口
在其他接口的Headers中添加:
- Key: `satoken`
- Value: `{{admin_token}}`

---

## cURL测试示例

### 登录
```bash
curl -X POST http://localhost:8085/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 获取用户列表
```bash
curl -X GET "http://localhost:8085/admin/user/list?pageNum=1&pageSize=10" \
  -H "satoken: YOUR_TOKEN_HERE"
```

### 封禁用户
```bash
curl -X POST http://localhost:8085/admin/user/ban/1 \
  -H "satoken: YOUR_TOKEN_HERE"
```

---

## 注意事项

1. **管理员账号**: 当前使用硬编码的管理员账号（admin/admin123），实际项目应从数据库读取并加密存储
2. **Token有效期**: Token默认30天有效，可在application.yml中配置
3. **跨服务调用**: admin-service直接连接user数据库操作用户数据，这在微服务架构中是合理的（管理后台特殊场景）
4. **事务管理**: 用户操作使用了@Transactional保证数据一致性
5. **日志记录**: 登录操作会记录到Redis，建议后续完善操作日志功能

---

## 技术亮点（简历描述建议）

1. **基于Sa-Token的认证授权**: 实现管理员登录、登出、权限控制
2. **MyBatis-Plus高效开发**: 使用LambdaQueryWrapper实现动态查询和分页
3. **RESTful API设计**: 遵循REST规范，接口语义清晰
4. **统一响应封装**: 使用Result<T>统一返回格式
5. **参数校验**: 使用Jakarta Validation进行请求参数校验
6. **异常处理**: 统一的异常处理和错误提示
7. **Swagger/Knife4j文档**: 自动生成API文档，方便前后端联调
8. **微服务架构**: admin-service通过Feign与其他服务交互
9. **Redis缓存**: 使用Redis存储登录日志和管理员会话
10. **事务管理**: 使用Spring声明式事务保证数据一致性
