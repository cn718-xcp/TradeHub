# 前端错误处理修改指南

## 问题说明

当前系统存在的问题：
1. 所有业务逻辑异常都返回HTTP 500，导致前端无法区分不同类型的错误
2. Token失效时应该返回HTTP 401，但现在也返回500
3. 前端无法根据HTTP状态码进行统一错误处理

## 后端已完成的修改

### 1. 网关层鉴权过滤器
- 文件：`04-gateway/src/main/java/com/buka/gateway/filter/SaTokenAuthFilter.java`
- 功能：在网关层统一进行Token验证，失败时返回HTTP 401

### 2. 全局异常处理器增强
- 文件：`02-common/common-security/src/main/java/com/buka/common/security/handler/GlobalExceptionHandler.java`
- 功能：
  - Token失效：返回HTTP 401 + 业务码401
  - 业务异常：返回HTTP 200 + 对应业务码
  - 参数校验异常：返回HTTP 200 + 业务码400
  - 其他异常：返回HTTP 200 + 业务码500

### 3. Result类已有unauthorized方法
- 文件：`02-common/common-pojo/src/main/java/com/buka/common/pojo/Result.java`
- 功能：专门处理401未授权情况

## 前端需要修改的内容

### 1. HTTP拦截器修改（推荐在axios拦截器中处理）

```javascript
// axios响应拦截器
axios.interceptors.response.use(
  response => {
    // HTTP 200 状态码，检查业务码
    const res = response.data;
    
    // 如果业务码不是200，说明有业务错误
    if (res.code !== 200) {
      // 业务码401：登录过期，跳转登录页
      if (res.code === 401) {
        Message.error(res.msg || '登录已过期，请重新登录');
        // 清除本地token
        localStorage.removeItem('token');
        // 跳转登录页
        router.push('/login');
        return Promise.reject(new Error(res.msg || '登录已过期'));
      }
      
      // 其他业务错误，显示错误消息
      Message.error(res.msg || '请求失败');
      return Promise.reject(new Error(res.msg || '请求失败'));
    }
    
    // 业务码200，正常返回数据
    return res;
  },
  error => {
    // HTTP 非200状态码处理
    console.error('HTTP错误:', error);
    
    if (error.response) {
      const status = error.response.status;
      
      switch (status) {
        case 401:
          // HTTP 401：未授权，token失效
          Message.error('登录已过期，请重新登录');
          localStorage.removeItem('token');
          router.push('/login');
          break;
          
        case 403:
          Message.error('没有权限访问该资源');
          break;
          
        case 404:
          Message.error('请求的资源不存在');
          break;
          
        case 500:
          Message.error('服务器内部错误');
          break;
          
        default:
          Message.error(error.response.data?.msg || '请求失败');
      }
    } else if (error.request) {
      // 请求已发送但没有收到响应
      Message.error('网络错误，请检查网络连接');
    } else {
      // 其他错误
      Message.error('请求配置错误');
    }
    
    return Promise.reject(error);
  }
);
```

### 2. 请求拦截器（确保携带Token）

```javascript
// axios请求拦截器
axios.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token');
    
    if (token) {
      // 添加Authorization头
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);
```

### 3. 具体业务代码中的错误处理

```javascript
// 示例：调用接口时的错误处理
async function loadData() {
  try {
    const response = await axios.get('/api/product/list');
    // 成功处理
    this.dataList = response.data;
  } catch (error) {
    // 错误已经在拦截器中处理并显示提示
    // 这里可以做额外的处理，比如记录日志
    console.error('加载数据失败:', error);
  }
}
```

### 4. Vue组件中的错误处理（如果使用Vue）

```javascript
export default {
  methods: {
    async handleSubmit() {
      try {
        const response = await this.$http.post('/api/order/create', this.form);
        this.$message.success('操作成功');
        // 刷新列表或跳转页面
      } catch (error) {
        // 错误已在拦截器中处理
        // 这里可以做一些UI状态恢复
        this.loading = false;
      }
    }
  }
}
```

## 错误码说明

| HTTP状态码 | 业务码 | 说明 | 前端处理方式 |
|-----------|--------|------|------------|
| 200 | 200 | 成功 | 正常处理数据 |
| 200 | 401 | Token失效 | 跳转登录页 |
| 200 | 其他 | 业务错误 | 显示错误消息 |
| 401 | 401 | 未授权（网关层） | 跳转登录页 |
| 403 | - | 禁止访问 | 显示权限不足提示 |
| 404 | - | 资源不存在 | 显示404提示 |
| 500 | - | 服务器错误 | 显示服务器错误提示 |

## 注意事项

1. **优先级**：先检查HTTP状态码，再检查业务码
2. **401处理**：无论是HTTP 401还是业务码401，都应该清除token并跳转登录页
3. **错误提示**：使用后端返回的msg字段作为错误提示内容
4. **用户体验**：避免重复提示，拦截器中已提示的错误，业务代码中不需要再次提示
5. **Loading状态**：在catch中记得关闭loading状态

## 测试建议

1. **Token失效测试**：
   - 登录后等待token过期
   - 或者手动删除/修改token
   - 发起请求，应该看到"登录已过期"提示并跳转登录页

2. **业务错误测试**：
   - 提交非法数据触发参数校验
   - 执行会抛出BusinessException的操作
   - 应该看到具体的错误提示信息

3. **网络错误测试**：
   - 断开网络连接后发起请求
   - 应该看到"网络错误"提示

## 总结

后端已经完成了统一的错误处理机制：
- ✅ Token失效返回HTTP 401
- ✅ 业务异常返回HTTP 200 + 业务码
- ✅ 详细的错误消息

前端需要做的：
- ⚠️ 在axios拦截器中统一处理HTTP状态码和业务码
- ⚠️ 对401错误进行特殊处理（清除token、跳转登录页）
- ⚠️ 对其他错误显示友好的提示信息

这样修改后，用户将看到清晰的错误提示，而不是笼统的"500错误"。
