# 贡献指南 (Contributing Guide)

首先，感谢你考虑为 TradeHub 项目做出贡献！

## 📋 行为准则

本项目采用 [行为准则](CODE_OF_CONDUCT.md)。参与此项目即表示你同意遵守该准则。

## 🚀 如何开始

### 1. 环境准备

- JDK 17 或更高版本
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Nacos Server 2.x

### 2. Fork 和克隆

```bash
# 1. Fork 本仓库
# 2. 克隆你的 fork
git clone https://github.com/your-username/TradeHub.git
cd TradeHub

# 3. 添加上游远程仓库
git remote add upstream https://github.com/cn718-xcp/TradeHub.git

# 4. 保持同步
git fetch upstream
git merge upstream/main
```

### 3. 安装依赖

```bash
mvn clean install
```

## 🛠️ 开发流程

### 分支策略

我们使用以下分支模型：

- `main`: 生产环境稳定版本
- `develop`: 开发分支，包含最新功能
- `feature/*`: 新功能分支
- `bugfix/*`: Bug 修复分支
- `hotfix/*`: 紧急修复分支

### 提交信息规范

我们使用语义化提交信息格式：

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type 类型：**
- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档更新
- `style`: 代码格式（不影响代码运行）
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建过程或辅助工具变动

**示例：**
```
feat(user-service): 添加用户注册验证

- 添加邮箱格式验证
- 添加密码强度检查
- 添加手机号验证

Closes #123
```

### 代码风格

- 遵循 [阿里巴巴 Java 开发手册](https://github.com/alibaba/p3c)
- 使用 4 个空格缩进
- 类名使用 PascalCase
- 方法和变量使用 camelCase
- 常量使用 UPPER_SNAKE_CASE

### 编写测试

为新功能编写单元测试：

```bash
# 运行所有测试
mvn test

# 运行特定模块测试
cd 03-service/user-service
mvn test
```

## 📤 提交 Pull Request

### 步骤

1. **创建分支**
   ```bash
   git checkout -b feat/your-feature-name
   ```

2. **进行修改**
   - 确保代码符合规范
   - 添加必要的测试
   - 更新相关文档

3. **提交更改**
   ```bash
   git add .
   git commit -m "feat: add your feature"
   ```

4. **推送到 GitHub**
   ```bash
   git push origin feat/your-feature-name
   ```

5. **创建 Pull Request**
   - 在 GitHub 上点击 "Compare & pull request"
   - 填写 PR 描述
   - 关联相关的 Issue

### PR 描述模板

```markdown
## 描述
简要描述这个 PR 做了什么改动

## 类型
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## 测试
描述你是如何测试这些改动的

## 截图（如果适用）
添加截图以帮助理解改动

## 相关 Issue
Closes #123
```

## 🔍 Code Review 流程

1. 至少需要一位维护者审核
2. 所有 CI 检查必须通过
3. 解决所有评论和建议
4. 获得批准后合并

## 📝 常见问题

### Q: 我的 PR 多久会被审核？
A: 我们尽量在 48 小时内回复，复杂功能可能需要更长时间。

### Q: 如何保持我的分支与主分支同步？
```bash
git fetch upstream
git rebase upstream/main
git push origin your-branch -f
```

### Q: 可以一次提交多个功能吗？
A: 不建议。每个 PR 应该专注于一个功能或修复。

## 🐛 报告 Bug

### Bug 报告模板

```markdown
**描述 Bug**
清晰简洁地描述 bug

**复现步骤**
1. Go to '...'
2. Click on '....'
3. Scroll down to '....'
4. See error

**期望行为**
清晰简洁地描述期望发生什么

**截图**
如果适用，添加截图

**环境信息**
- OS: [e.g. Windows 11]
- JDK: [e.g. 17.0.1]
- Database: [e.g. MySQL 8.0]

**其他信息**
添加任何其他上下文
```

## 💡 建议新功能

### Feature Request 模板

```markdown
**问题描述**
这个功能解决了什么问题？

**解决方案**
描述你想要的解决方案

**替代方案**
描述你考虑过的替代方案

**其他信息**
添加任何其他上下文或截图
```

## 📚 资源

- [项目文档](README.md)
- [API 文档](API_DOCUMENTATION.md)
- [开发指南](QUICK_TEST_GUIDE.md)

## 📞 联系方式

- GitHub Issues: [创建新 Issue](https://github.com/cn718-xcp/TradeHub/issues)
- Email: 18100452718@163.com

## 🎉 致谢

感谢所有为 TradeHub 做出贡献的开发者！

---

再次感谢你的贡献！🙏
