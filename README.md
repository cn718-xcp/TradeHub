# TradeHub — 二手交易平台

基于 **Spring Cloud 微服务** 与 **Vue 3** 的前后端分离二手交易平台，本地可完整运行。

| 目录 | 说明 |
|------|------|
| [`secondhand/`](secondhand/) | 后端（Java 17、Spring Boot 3、Nacos、MySQL、Redis） |
| [`secondhand-frontend/`](secondhand-frontend/) | 前端（Vue 3、TypeScript、Vite、Element Plus） |

## 快速开始

### 1. 克隆仓库

```bash
git clone https://github.com/cn718-xcp/TradeHub.git
cd TradeHub
```

### 2. 启动后端

详见 [`secondhand/README.md`](secondhand/README.md)：

1. 启动 MySQL、Redis、RabbitMQ、Nacos（可用 `secondhand/01-infrastructure` 中的脚本）
2. 导入各服务的 `schema.sql`
3. 配置数据库密码（见下方「本地配置」）
4. 在 `secondhand/` 目录执行 `mvn clean install -DskipTests`，再按顺序启动网关与各微服务

### 3. 启动前端

```bash
cd secondhand-frontend
npm install
npm run dev
```

浏览器访问 http://localhost:5173

## 本地配置（重要）

仓库中的 `application.yml` **不包含真实密码**，使用环境变量占位符。克隆后请任选其一：

**方式 A — 环境变量（推荐）**

```bash
# Windows PowerShell 示例
$env:MYSQL_PASSWORD="你的MySQL密码"
$env:REDIS_PASSWORD=""   # 无密码可留空
```

**方式 B — 本地覆盖文件（不提交 Git）**

在各服务 `src/main/resources/` 下新建 `application-local.yml`（已在 `.gitignore` 中忽略），例如：

```yaml
spring:
  datasource:
    password: 你的MySQL密码
```

并在 `application.yml` 的 `spring.profiles.active` 中增加 `local`，或在该文件末尾添加 `spring.config.import: optional:classpath:application-local.yml`。

前端环境变量见 [`secondhand-frontend/.env.development`](secondhand-frontend/.env.development)（仅 API 前缀，无密钥）。

## 技术栈概览

- **后端**：Spring Boot 3.2、Spring Cloud、Nacos、MyBatis-Plus、Sa-Token、OpenFeign
- **前端**：Vue 3、TypeScript、Vite、Pinia、Element Plus、ECharts

## 文档

- [后端 README](secondhand/README.md)
- [前端 README](secondhand-frontend/README.md)
- [API 说明](secondhand/API_DOCUMENTATION.md)
- [贡献指南](secondhand/CONTRIBUTING.md)
- [安全说明](secondhand/SECURITY.md)

## 许可证

[MIT License](LICENSE)
