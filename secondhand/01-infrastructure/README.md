# 01-infrastructure - 基础设施模块

## 📋 模块说明

本模块用于管理和启动项目所需的所有中间件服务，不包含任何业务代码。

## 🛠️ 包含的中间件

1. **Redis** - 缓存服务（端口: 6379）
2. **Nacos** - 服务注册与配置中心（端口: 8848）
3. **MongoDB** - 文档数据库（端口: 27017）
4. **MinIO** - 对象存储服务（API端口: 9002, Console端口: 9001）
5. **RabbitMQ** - 消息队列（已配置开机自启）
6. **贝锐花生壳** - 内网穿透工具（需手动启动客户端）

## 🚀 使用方法

### 方式一：PowerShell 脚本（推荐）

在项目根目录打开 PowerShell，执行：

```powershell
cd 01-infrastructure
.\start-infrastructure.ps1
```

或者直接在项目根目录执行：

```powershell
.\01-infrastructure\start-infrastructure.ps1
```

### 方式二：右键运行

1. 在文件资源管理器中进入 `01-infrastructure` 目录
2. 右键点击 `start-infrastructure.ps1`
3. 选择"使用 PowerShell 运行"

## ⚙️ 配置说明

如果中间件安装路径与默认不同，请编辑 `start-infrastructure.ps1` 文件，修改以下变量：

```powershell
$NACOS_PATH = "E:\Softwares\nacos-server-2.3.2\nacos\bin"
$MONGODB_PATH = "E:\Softwares\MongoDB\mongodb-windows-x86_64-5.0.5\mongodb\bin"
$MINIO_PATH = "E:\Softwares\Minio\minio-data"
$REDIS_SERVICE_NAME = "Redis"
$RABBITMQ_SERVICE_NAME = "RabbitMQ"
```

## 📌 注意事项

### 1. Redis 服务
- 脚本假设 Redis 已安装为 Windows 服务
- 如果未安装服务，需要手动运行 `redis-server.exe`
- 安装服务命令（在 Redis 目录执行）：
  ```cmd
  redis-server --service-install
  ```

### 2. Nacos
- 首次启动可能需要较长时间（约 30-60 秒）
- 访问 http://localhost:8848/nacos 确认启动成功
- 默认账号密码：nacos / nacos

### 3. MongoDB
- 脚本会自动创建数据目录（如果不存在）
- 确保 MongoDB 数据目录有足够磁盘空间

### 4. MinIO
- API 访问地址：http://localhost:9002
- Web Console 地址：http://localhost:9001
- 首次启动需要设置 Access Key 和 Secret Key

### 5. RabbitMQ
- 已配置为开机自启，脚本仅检查状态
- Management Plugin 访问地址：http://localhost:15672
- 默认账号密码：guest / guest

### 6. 贝锐花生壳
- 需要手动打开客户端并登录，同时，记得将其内网ip改为当前局域网的ipv6地址
- 脚本仅提供提醒，无法自动启动

## 🔍 验证服务状态

启动完成后，可以访问以下地址验证服务是否正常：

| 服务 | 地址 | 说明 |
|------|------|------|
| Nacos | http://localhost:8848/nacos | 服务注册中心 |
| MinIO Console | http://localhost:9001 | 对象存储管理界面 |
| MinIO API | http://localhost:9002 | 对象存储 API |
| RabbitMQ | http://localhost:15672 | 消息队列管理界面 |
| Redis | localhost:6379 | 使用 Redis 客户端连接 |
| MongoDB | localhost:27017 | 使用 MongoDB 客户端连接 |

## 🛑 停止服务

如需停止服务，可以：

1. **手动停止**：关闭对应的命令行窗口
2. **服务方式**：
   ```powershell
   # 停止 Redis
   Stop-Service -Name Redis
   
   # 停止 RabbitMQ
   Stop-Service -Name RabbitMQ
   ```
3. **进程方式**：
   ```powershell
   # 查找并停止 Nacos
   Get-Process | Where-Object { $_.Path -like "*nacos*" } | Stop-Process
   
   # 查找并停止 MongoDB
   Get-Process -Name mongod | Stop-Process
   
   # 查找并停止 MinIO
   Get-Process -Name minio | Stop-Process
   ```

## 📝 常见问题

### Q1: PowerShell 提示"无法加载文件，因为在此系统上禁止运行脚本"
**解决方案**：以管理员身份运行 PowerShell，执行：
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

### Q2: 某个服务启动失败
**解决方案**：
- 检查对应软件是否已正确安装
- 检查端口是否被占用
- 查看服务日志文件

### Q3: 如何修改默认端口
**解决方案**：编辑 `start-infrastructure.ps1` 中的启动参数，例如 MinIO：
```powershell
# 修改 --address 和 --console-address 参数
minio.exe server ./ --address ":9002" --console-address ":9001"
```

## 🔄 更新日志

- **v1.0.0** (2026-04-21)
  - 初始版本
  - 支持一键启动所有中间件
  - 智能检测服务状态，避免重复启动
  - 彩色输出，清晰展示启动进度
