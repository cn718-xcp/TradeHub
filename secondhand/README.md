# TradeHub - 二手交易平台

<div align="center">

![Java](https://img.shields.io/badge/Java-17-blue.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-latest-orange.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

一个基于 Spring Cloud 微服务架构的现代化二手交易平台后端系统

[文档](#-文档) • [快速开始](#-快速开始) • [API](#-api-文档) • [贡献](#-贡献指南) • [许可证](#-许可证)

</div>

---

## 📋 目录

- [项目简介](#-项目简介)
- [技术栈](#-技术栈)
- [项目架构](#-项目架构)
- [功能特性](#-功能特性)
- [前置要求](#-前置要求)
- [快速开始](#-快速开始)
- [配置说明](#-配置说明)
- [API 文档](#-api-文档)
- [开发指南](#-开发指南)
- [部署](#-部署)
- [测试](#-测试)
- [常见问题](#-常见问题)
- [贡献指南](#-贡献指南)
- [社区](#-社区)
- [许可证](#-许可证)
- [致谢](#-致谢)

---

## 🌟 项目简介

TradeHub 是一个功能完善的二手交易平台，采用现代化的微服务架构设计。项目包含用户管理、商品发布、在线交易、智能推荐等核心功能，适合学习和生产使用。

**主要特点：**
- 🏗️ 清晰的微服务架构
- 🔐 完善的安全认证机制
- 📱 RESTful API 设计
- 🤖 AI 智能推荐
- 📊 实时数据统计
- 🚀 高性能缓存
- 📝 完整的 API 文档

## 🏗️ 项目架构

### 模块结构

```
TradeHub/
├── 01-infrastructure/          # 基础设施
│   ├── docker-compose.yml      # Docker 编排
│   └── scripts/                # 启动脚本
├── 02-common/                  # 公共模块
│   ├── common-core/            # 核心工具类和常量
│   ├── common-feign/           # Feign 客户端配置
│   ├── common-mybatis/         # MyBatis 通用配置
│   ├── common-pojo/            # 通用 POJO 和 DTO
│   └── common-security/        # 安全认证配置
├── 03-service/                 # 业务服务层
│   ├── admin-service/          # 后台管理服务
│   ├── ai-service/             # AI 智能推荐服务
│   ├── file-service/           # 文件上传服务
│   ├── interaction-service/    # 互动服务（评论、点赞）
│   ├── product-service/        # 商品管理服务
│   ├── trade-service/          # 订单交易服务
│   └── user-service/           # 用户认证服务
├── 04-gateway/                 # API 网关
│   └── 路由配置和过滤器
├── .github/workflows/          # CI/CD 配置
├── docs/                       # 项目文档
└── pom.xml                     # Maven 父 POM
```

## 💻 技术栈

### 后端框架
- **核心框架**: Spring Boot 3.x
- **微服务**: Spring Cloud
- **服务发现**: Nacos Discovery
- **配置中心**: Nacos Config
- **API 网关**: Spring Cloud Gateway
- **负载均衡**: Spring Cloud LoadBalancer

### 数据存储
- **关系数据库**: MySQL 8.0+
- **缓存**: Redis 6.0+
- **ORM**: MyBatis-Plus 3.5+
- **连接池**: HikariCP

### 安全认证
- **认证**: JWT (JSON Web Token)
- **授权**: Spring Security
- **加密**: BCrypt

### 工具库
- **API 文档**: SpringDoc OpenAPI 3 (Swagger UI)
- **HTTP 客户端**: OpenFeign
- **JSON 处理**: Jackson
- **对象映射**: MapStruct
- **验证**: Hibernate Validator

### 构建与部署
- **构建工具**: Maven 3.6+
- **JDK**: Java 17+
- **容器化**: Docker (准备中)
- **CI/CD**: GitHub Actions

## 📋 前置要求

在开始之前，请确保你的系统已安装以下软件：

| 软件 | 版本要求 | 下载地址 |
|------|---------|----------|
| JDK | 17+ | [Oracle](https://www.oracle.com/java/technologies/downloads/) |
| Maven | 3.6+ | [Maven](https://maven.apache.org/download.cgi) |
| MySQL | 8.0+ | [MySQL](https://dev.mysql.com/downloads/) |
| Redis | 6.0+ | [Redis](https://redis.io/download) |
| Nacos | 2.x | [Nacos](https://nacos.io/download/) |
| Git | 最新 | [Git](https://git-scm.com/) |

**推荐开发工具：**
- IntelliJ IDEA Ultimate（支持 Spring）
- VS Code（前端开发）
- Postman / Apifox（API 测试）
- Navicat / DBeaver（数据库管理）

## 🚀 快速开始

### 方式一：本地运行

#### 1. 克隆项目

```bash
git clone https://github.com/cn718-xcp/TradeHub.git
cd TradeHub/secondhand
```

#### 2. 启动基础设施

**使用脚本启动（推荐）：**

```bash
cd 01-infrastructure
# Windows
start.bat
# 或 PowerShell
./start-infrastructure.ps1
```

**手动启动：**

```bash
# 启动 Nacos
cd nacos/bin
startup.cmd -m standalone  # Windows
# 或
sh startup.sh -m standalone  # Linux/Mac

# 启动 MySQL 和 Redis（如果使用 Docker）
docker-compose up -d
```

访问 Nacos 控制台：http://localhost:8848/nacos （默认账号：nacos/nacos）

#### 3. 初始化数据库

创建数据库并导入 SQL 脚本：

```bash
# 用户服务
mysql -u root -p < 03-service/user-service/schema.sql

# 商品服务
mysql -u root -p < 03-service/product-service/schema.sql

# 交易服务
mysql -u root -p < 03-service/trade-service/schema.sql

# 管理服务
mysql -u root -p < 03-service/admin-service/schema.sql

# 其他服务按需导入
```

#### 4. 配置数据库密码

`application.yml` 使用环境变量，不提交真实密码。任选其一：

```powershell
# PowerShell
$env:MYSQL_PASSWORD="你的MySQL密码"
```

或参考 [`application-local.yml.example`](application-local.yml.example) 在各服务下创建 `application-local.yml`（已被 Git 忽略）。

#### 5. 编译项目

```bash
# 清理并编译
mvn clean install -DskipTests

# 或者只编译不运行测试
mvn clean package -DskipTests
```

#### 6. 启动服务

**推荐启动顺序：**

1. **网关服务** (必须首先启动)
   ```bash
   cd 04-gateway
   mvn spring-boot:run
   ```

2. **公共服务**
   ```bash
   # 用户服务
   cd 03-service/user-service
   mvn spring-boot:run
   
   # 商品服务
   cd 03-service/product-service
   mvn spring-boot:run
   ```

3. **其他业务服务**
   ```bash
   # 根据需要启动其他服务
   cd 03-service/trade-service
   mvn spring-boot:run
   ```

所有服务默认启动端口：
- Gateway: 8080
- User Service: 8081
- Product Service: 8082
- Trade Service: 8083
- AI Service: 8084
- File Service: 8085
- Interaction Service: 8086
- Admin Service: 8087

#### 7. 验证服务

访问 Swagger UI：http://localhost:8080/swagger-ui.html

查看服务注册情况：http://localhost:8848/nacos

---

### 方式二：Docker 运行（准备中）

```bash
# 构建镜像
docker-compose build

# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f
```

## 📖 API 文档

### 在线文档

启动服务后访问 Swagger UI：

- **网关统一入口**: http://localhost:8080/swagger-ui.html
- **用户服务**: http://localhost:8081/swagger-ui.html
- **商品服务**: http://localhost:8082/swagger-ui.html
- **交易服务**: http://localhost:8083/swagger-ui.html

### 文档资源

- 📘 [完整 API 文档](API_DOCUMENTATION.md)

### API 示例

**用户登录：**

```bash
curl -X POST http://localhost:8080/api/user/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test@example.com",
    "password": "password123"
  }'
```

**响应：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1234567890,
    "username": "test@example.com"
  }
}
```

---

## 🔐 敏感信息处理

- 数据库密码：通过环境变量 `MYSQL_PASSWORD` 或本地 `application-local.yml` 配置
- 通义千问 API Key：环境变量 `DASHSCOPE_API_KEY`
- `bootstrap.yml`、`application-local.yml` 不会提交到 Git

若你曾在旧版本将真实密码或 API Key 推送到 GitHub，请**立即在对应平台轮换密钥**。

## 👨‍💻 开发指南

### 代码规范

- 遵循 [阿里巴巴 Java 开发手册](https://github.com/alibaba/p3c)
- 使用 4 个空格缩进
- 类名使用 PascalCase（如 `UserService`）
- 方法和变量使用 camelCase（如 `getUserById`）
- 常量使用 UPPER_SNAKE_CASE（如 `MAX_RETRY_COUNT`）
- 包名全部小写（如 `com.buka.user.service`）

### Git 工作流

```bash
# 1. 从 develop 创建功能分支
git checkout develop
git checkout -b feat/user-login

# 2. 开发并提交
git add .
git commit -m "feat: add user login feature"

# 3. 推送到远程
git push origin feat/user-login

# 4. 创建 Pull Request 到 develop 分支
```

### 提交信息规范

使用语义化提交信息：

```
type(scope): subject

body

footer
```

**Type 类型：**
- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档更新
- `style`: 代码格式
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具变动

**示例：**

```bash
feat(user-service): add JWT authentication

- Implement JWT token generation
- Add token validation filter
- Update user login endpoint

Closes #123
```

### 分支管理

- `main`: 生产环境稳定版本
- `develop`: 开发分支
- `feature/*`: 新功能分支
- `bugfix/*`: Bug 修复分支
- `hotfix/*`: 紧急修复分支
- `release/*`: 发布准备分支

---

## 🧪 测试

### 单元测试

```bash
# 运行所有测试
mvn test

# 运行特定模块测试
cd 03-service/user-service
mvn test

# 生成测试覆盖率报告
mvn jacoco:report
```

### 集成测试

```bash
# 运行集成测试
mvn verify -Pintegration-test
```

### API 测试

使用 Postman 或 curl 测试 API：

```bash
# 测试用户注册
curl -X POST http://localhost:8080/api/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123456"
  }'
```

---

## 📦 部署

### Docker 部署（准备中）

```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f [service-name]
```

### 生产环境部署

#### 1. 打包应用

```bash
mvn clean package -DskipTests
```

#### 2. 上传到服务器

```bash
scp target/*.jar user@server:/opt/tradehub/
```

#### 3. 配置环境变量

在服务器上设置环境变量：

```bash
export DB_HOST=your-db-host
export DB_PASSWORD=your-db-password
export REDIS_HOST=your-redis-host
```

#### 4. 启动服务

```bash
java -jar -Xms512m -Xmx1024m \
  -Dspring.profiles.active=prod \
  target/*.jar
```

#### 5. 使用 systemd 管理（Linux）

创建 `/etc/systemd/system/tradehub.service`：

```ini
[Unit]
Description=TradeHub Service
After=syslog.target network.target

[Service]
Type=simple
User=tradehub
WorkingDirectory=/opt/tradehub
ExecStart=/usr/bin/java -jar tradehub.jar
SuccessExitStatus=143
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

启动服务：

```bash
sudo systemctl enable tradehub
sudo systemctl start tradehub
sudo systemctl status tradehub
```

### Kubernetes 部署（计划中）

```bash
# 部署到 K8s
kubectl apply -f k8s/
```

---

## 🤝 贡献指南

欢迎为 TradeHub 做出贡献！请阅读我们的：

- 📖 [贡献指南](CONTRIBUTING.md) - 如何参与项目
- 📜 [行为准则](CODE_OF_CONDUCT.md) - 社区规范
- 🔒 [安全政策](SECURITY.md) - 报告安全问题

### 快速开始贡献

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

感谢所有贡献者！🙏

---

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

---

## 📞 联系方式

- **项目负责人**: cn718-xcp
- **Email**: 18100452718@163.com
- **GitHub Issues**: [创建新 Issue](https://github.com/cn718-xcp/TradeHub/issues)
- **GitHub Discussions**: [参与讨论](https://github.com/cn718-xcp/TradeHub/discussions)

---

## ⭐ Star History

如果这个项目对你有帮助，请给个 Star ⭐

[![Star History Chart](https://api.star-history.com/svg?repos=cn718-xcp/TradeHub&type=Date)](https://star-history.com/#cn718-xcp/TradeHub&Date)

---

## 🙏 致谢

感谢以下开源项目：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Cloud](https://spring.io/projects/spring-cloud)
- [MyBatis-Plus](https://baomidou.com/)
- [Nacos](https://nacos.io/)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)

感谢所有为 TradeHub 做出贡献的开发者！

---

<div align="center">

Made with ❤️ by cn718-xcp

[回到顶部 ↑](#tradehub---二手交易平台)

</div>
