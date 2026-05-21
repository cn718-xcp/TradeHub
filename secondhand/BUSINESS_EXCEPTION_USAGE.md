# 业务异常使用示例

## BusinessException的使用方式

### 1. 默认500错误码（通用业务错误）

```java
// 简单用法 - 默认code=500
throw new BusinessException("商品库存不足");

// 输出结果：
// HTTP状态码: 200
// 响应体: {"code": 500, "msg": "商品库存不足", "data": null}
```

### 2. 自定义错误码

```java
// 401 - 未授权
throw new BusinessException(401, "登录已过期，请重新登录");

// 403 - 禁止访问
throw new BusinessException(403, "无权操作此订单");

// 404 - 资源不存在
throw new BusinessException(404, "商品不存在");

// 400 - 参数错误
throw new BusinessException(400, "手机号格式不正确");

// 输出结果示例（以401为例）：
// HTTP状态码: 200
// 响应体: {"code": 401, "msg": "登录已过期，请重新登录", "data": null}
```

### 3. 常见业务场景示例

#### 用户认证相关

```java
// Token失效
throw new BusinessException(401, "登录已过期，请重新登录");

// 密码错误
throw new BusinessException(400, "密码错误");

// 账号被封禁
throw new BusinessException(403, "账号已被封禁，请联系客服");

// 验证码错误
throw new BusinessException(400, "验证码错误或已过期");
```

#### 权限相关

```java
// 无权操作
throw new BusinessException(403, "无权操作此资源");

// 不是自己的商品
throw new BusinessException(403, "只能操作自己的商品");

// 管理员权限
throw new BusinessException(403, "需要管理员权限");
```

#### 业务逻辑相关

```java
// 资源不存在
throw new BusinessException(404, "订单不存在");

// 库存不足
throw new BusinessException(400, "商品库存不足");

// 状态不允许
throw new BusinessException(400, "订单已取消，无法支付");

// 重复操作
throw new BusinessException(400, "请勿重复提交");

// 数据验证失败
throw new BusinessException(400, "商品价格必须大于0");
```

#### 文件上传相关

```java
// 文件过大
throw new BusinessException(400, "文件大小不能超过5MB");

// 文件格式不支持
throw new BusinessException(400, "只支持jpg、png格式的图片");

// 文件上传失败
throw new BusinessException(500, "文件上传失败，请稍后重试");
```

### 4. 在Service层的使用示例

```java
@Service
public class OrderService {
    
    public void createOrder(CreateOrderDTO dto, Long userId) {
        // 验证商品是否存在
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        
        // 验证库存
        if (product.getStock() < dto.getCount()) {
            throw new BusinessException(400, "商品库存不足");
        }
        
        // 验证商品状态
        if (product.getStatus() != 1) {
            throw new BusinessException(400, "商品已下架");
        }
        
        // 验证是否是自己的商品
        if (product.getSellerId().equals(userId)) {
            throw new BusinessException(400, "不能购买自己的商品");
        }
        
        // ... 创建订单逻辑
    }
    
    public void cancelOrder(String orderNo, Long userId) {
        Order order = getOrderById(orderNo);
        
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        
        // 权限验证
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }
        
        // 状态验证
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new BusinessException(400, "当前订单状态无法取消");
        }
        
        // ... 取消订单逻辑
    }
}
```

### 5. 在Controller层的使用示例

```java
@RestController
@RequestMapping("/api/product")
public class ProductController {
    
    @PostMapping("/create")
    public Result<Void> createProduct(@Valid @RequestBody ProductDTO dto) {
        // 获取当前用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 价格验证
        if (dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "商品价格必须大于0");
        }
        
        // 分类验证
        if (dto.getCategoryId() == null) {
            throw new BusinessException(400, "商品分类不能为空");
        }
        
        productService.createProduct(dto, userId);
        return Result.success();
    }
}
```

### 6. 错误码规范建议

| 错误码 | 说明 | 使用场景 |
|--------|------|----------|
| 200 | 成功 | 正常返回 |
| 400 | 请求参数错误 | 参数校验失败、业务规则不满足 |
| 401 | 未授权 | Token失效、未登录 |
| 403 | 禁止访问 | 权限不足、无权操作 |
| 404 | 资源不存在 | 数据不存在 |
| 500 | 服务器内部错误 | 系统异常、未知错误 |

### 7. 注意事项

1. **优先使用具体错误码**：不要都用500，应该根据实际情况使用400、401、403、404等
2. **错误消息要清晰**：让用户能够理解发生了什么，以及如何解决
3. **安全性考虑**：不要暴露敏感信息，如数据库错误详情、堆栈信息等
4. **一致性**：同一类错误使用相同的错误码和相似的消息格式
5. **国际化考虑**：如果系统需要支持多语言，错误消息应该使用消息键而不是硬编码文本

### 8. 前端接收到的响应示例

```javascript
// 成功响应
{
  "code": 200,
  "msg": "success",
  "data": { /* 数据 */ }
}

// 参数错误
{
  "code": 400,
  "msg": "商品库存不足",
  "data": null
}

// 未授权
{
  "code": 401,
  "msg": "登录已过期，请重新登录",
  "data": null
}

// 禁止访问
{
  "code": 403,
  "msg": "无权操作此订单",
  "data": null
}

// 资源不存在
{
  "code": 404,
  "msg": "订单不存在",
  "data": null
}

// 服务器错误
{
  "code": 500,
  "msg": "服务器内部错误",
  "data": null
}
```

## 总结

使用BusinessException时：
1. 根据错误类型选择合适的错误码
2. 提供清晰、友好的错误消息
3. 不要在错误消息中暴露敏感信息
4. 保持错误处理的一致性

这样前端就可以根据错误码进行统一处理，提供更好的用户体验。
