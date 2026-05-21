# 变更日志 (Changelog)

本项目遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

### Added
- 初始项目架构搭建
- 微服务基础设施配置
- 完整的用户认证和授权系统
- 商品管理功能
- 交易系统实现
- AI 智能推荐集成
- 文件上传服务
- 互动功能（评论、点赞、收藏）
- 后台管理系统

### Changed
- 优化了错误处理机制
- 改进了 API 响应格式
- 统一了业务异常处理

### Fixed
- 修复了长整型 ID 精度问题
- 解决了订单服务 401 认证问题
- 修复了库存数据同步问题

### Security
- 实施了 JWT Token 认证
- 添加了敏感信息过滤
- 完善了 API 访问控制

---

## [1.0.0] - 2026-05-21

### 🎉 首次正式发布

#### Core Features
- ✅ 完整的微服务架构
  - 网关服务 (Gateway)
  - 用户服务 (User Service)
  - 商品服务 (Product Service)
  - 交易服务 (Trade Service)
  - AI 服务 (AI Service)
  - 文件服务 (File Service)
  - 互动服务 (Interaction Service)
  - 管理服务 (Admin Service)

- ✅ 公共模块
  - common-core: 核心工具类
  - common-feign: Feign 客户端
  - common-mybatis: MyBatis 配置
  - common-pojo: 通用 POJO
  - common-security: 安全认证

#### Technology Stack
- Spring Boot 3.x
- Spring Cloud
- Nacos 服务发现与配置
- MySQL 8.0+ 数据库
- Redis 缓存
- MyBatis-Plus ORM
- SpringDoc OpenAPI 文档

#### Infrastructure
- Docker 支持（准备中）
- Maven 多模块构建
- CI/CD GitHub Actions 配置
- 完整的项目文档

#### Documentation
- API 文档
- 快速测试指南
- 前端错误处理指南
- 业务异常使用指南
- 贡献指南
- 行为准则
- 安全政策

---

## 版本说明

### 版本号格式

遵循 `MAJOR.MINOR.PATCH` 格式：
- **MAJOR**: 不兼容的 API 变更
- **MINOR**: 向后兼容的功能新增
- **PATCH**: 向后兼容的问题修正

### 变更类型标记

- **Added**: 新功能
- **Changed**: 现有功能的变更
- **Deprecated**: 即将移除的功能
- **Removed**: 已移除的功能
- **Fixed**: Bug 修复
- **Security**: 安全相关的修复或改进

---

## 发布流程

### 预发布检查清单

- [ ] 所有测试通过
- [ ] 代码审查完成
- [ ] 文档已更新
- [ ] 变更日志已更新
- [ ] 版本号已更新
- [ ] 依赖漏洞扫描通过
- [ ] 性能测试通过

### 发布步骤

1. 更新版本号（pom.xml）
2. 更新 CHANGELOG.md
3. 创建 Git Tag
4. 构建并发布
5. 部署到生产环境
6. 发布 Release Notes

---

## 历史版本

### [Unreleased] 开发中

此部分包含尚未发布的更改。

### [1.0.0] 2026-05-21

首个稳定版本，包含完整的核心功能。

---

## 贡献者

感谢以下贡献者：

- [@cn718-xcp](https://github.com/cn718-xcp) - 项目创始人和主要开发者

---

## 相关链接

- [GitHub Releases](https://github.com/cn718-xcp/TradeHub/releases)
- [项目文档](README.md)
- [贡献指南](CONTRIBUTING.md)
- [安全政策](SECURITY.md)

---

**注意:** 此变更日志从 1.0.0 版本开始维护。之前的更改记录在 Git 提交历史中。
