# TradeHub Frontend - 二手交易平台前端

<div align="center">

![Vue](https://img.shields.io/badge/Vue-3.x-brightgreen.svg)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-blue.svg)
![Vite](https://img.shields.io/badge/Vite-5.x-purple.svg)
![Element Plus](https://img.shields.io/badge/Element%20Plus-latest-409EFF.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

基于 Vue 3 + TypeScript + Vite 的现代化二手交易平台前端应用

[文档](#-文档) • [快速开始](#-快速开始) • [部署](#-部署) • [贡献](#-贡献指南) • [许可证](#-许可证)

</div>

---

## 📋 目录

- [项目简介](#-项目简介)
- [技术栈](#-技术栈)
- [功能特性](#-功能特性)
- [前置要求](#-前置要求)
- [快速开始](#-快速开始)
- [项目结构](#-项目结构)
- [开发指南](#-开发指南)
- [环境变量](#-环境变量)
- [构建与部署](#-构建与部署)
- [常见问题](#-常见问题)
- [贡献指南](#-贡献指南)
- [许可证](#-许可证)
- [致谢](#-致谢)

---

## 🌟 项目简介

TradeHub Frontend 是 TradeHub 二手交易平台的前端应用，采用现代化的前端技术栈构建。提供用户友好的界面和流畅的交互体验。

**主要特点：**
- 🎨 现代化 UI 设计
- 📱 响应式布局
- ⚡ 快速加载和热更新
- 🔐 JWT 认证集成
- 🛒 完整的购物流程
- 💬 实时互动功能
- 📊 数据可视化

---

## 💻 技术栈

### 核心框架
- **Vue 3**: 渐进式 JavaScript 框架
- **TypeScript**: 类型安全的 JavaScript 超集
- **Vite**: 下一代前端构建工具

### UI 组件库
- **Element Plus**: 基于 Vue 3 的组件库
- **ECharts**: 数据可视化图表库

### 状态管理 & 路由
- **Pinia**: Vue 官方状态管理库
- **Vue Router**: Vue 官方路由

### HTTP 客户端
- **Axios**: 基于 Promise 的 HTTP 客户端

### 工具库
- **js-md5**: MD5 加密库
- **@types/node**: Node.js 类型定义

### 开发工具
- **vue-tsc**: Vue TypeScript 编译器
- **@vitejs/plugin-vue**: Vite Vue 插件

---

## ✨ 功能特性

### 用户模块
- ✅ 用户注册与登录
- ✅ 个人信息管理
- ✅ 密码重置
- ✅ 头像上传

### 商品模块
- ✅ 商品浏览与搜索
- ✅ 商品分类筛选
- ✅ 商品详情查看
- ✅ 商品发布
- ✅ 商品编辑与删除

### 交易模块
- ✅ 购物车管理
- ✅ 订单创建
- ✅ 订单列表查看
- ✅ 订单状态跟踪
- ✅ 物流信息查询

### 互动模块
- ✅ 商品收藏
- ✅ 商品点赞
- ✅ 评论功能
- ✅ 消息通知

### 其他功能
- ✅ 响应式设计
- ✅ 主题切换（计划中）
- ✅ 国际化（计划中）
- ✅ 性能优化

---

## 📋 前置要求

在开始之前，请确保你的系统已安装以下软件：

| 软件 | 版本要求 | 下载地址 |
|------|---------|----------|
| Node.js | 18+ | [Node.js](https://nodejs.org/) |
| npm | 9+ | (随 Node.js 安装) |
| Git | 最新 | [Git](https://git-scm.com/) |

**推荐开发工具：**
- VS Code
- Vue Language Features (Volar) 扩展
- ESLint 扩展
- Prettier 扩展

---

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/cn718-xcp/TradeHub.git
cd TradeHub/secondhand-frontend
```

### 2. 安装依赖

```bash
npm install
```

### 3. 配置环境变量

可参考 [`.env.example`](.env.example)；开发环境默认使用 [`.env.development`](.env.development)（`VITE_API_BASE_URL=/api`，经 Vite 代理到各微服务）。

### 4. 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:5173

### 5. 开始开发

修改 `src/` 目录下的文件，页面会自动热更新。

---

## 📁 项目结构

```
secondhand-frontend/
├── public/                 # 静态资源
│   ├── favicon.ico
│   └── logo.png
├── src/
│   ├── assets/            # 资源文件（图片、样式等）
│   ├── components/        # 公共组件
│   │   ├── common/        # 通用组件
│   │   ├── business/      # 业务组件
│   │   └── layout/        # 布局组件
│   ├── views/             # 页面视图
│   │   ├── home/          # 首页
│   │   ├── product/       # 商品相关页面
│   │   ├── user/          # 用户相关页面
│   │   └── trade/         # 交易相关页面
│   ├── router/            # 路由配置
│   ├── stores/            # Pinia 状态管理
│   ├── services/          # API 服务
│   ├── utils/             # 工具函数
│   ├── types/             # TypeScript 类型定义
│   ├── composables/       # 组合式函数
│   ├── App.vue            # 根组件
│   └── main.ts            # 入口文件
├── .env.development       # 开发环境变量
├── .env.production        # 生产环境变量
├── index.html             # HTML 模板
├── package.json           # 项目依赖
├── tsconfig.json          # TypeScript 配置
├── vite.config.ts         # Vite 配置
└── README.md              # 项目文档
```

---

## 👨‍💻 开发指南

### 代码规范

- 使用 ESLint 进行代码检查
- 使用 Prettier 进行代码格式化
- 遵循 Vue 3 组合式 API 风格
- 使用 TypeScript 类型注解

### 添加新页面

1. 在 `src/views/` 创建页面组件
2. 在 `src/router/index.ts` 添加路由配置
3. 如需状态管理，在 `src/stores/` 创建 store

### 添加新组件

1. 在 `src/components/` 创建组件
2. 使用 `<script setup>` 语法
3. 定义 Props 和 Emits 类型

### API 调用

在 `src/services/` 创建 API 服务：

```typescript
// src/services/product.ts
import axios from 'axios'

export const productApi = {
  getList: (params: any) => axios.get('/products', { params }),
  getById: (id: number) => axios.get(`/products/${id}`),
  create: (data: any) => axios.post('/products', data),
}
```

---

## ⚙️ 环境变量

### 开发环境 (.env.development)

```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_URL=ws://localhost:8080/ws
```

### 生产环境 (.env.production)

```env
VITE_API_BASE_URL=https://api.tradehub.com/api
VITE_WS_URL=wss://api.tradehub.com/ws
```

### 自定义变量

所有以 `VITE_` 开头的环境变量可以在代码中通过 `import.meta.env.VITE_*` 访问。

---

## 📦 构建与部署

### 本地构建

```bash
# 构建生产版本
npm run build

# 预览构建结果
npm run preview
```

构建产物会输出到 `dist/` 目录。

### Docker 部署

创建 `Dockerfile`：

```dockerfile
FROM node:18-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

构建并运行：

```bash
docker build -t tradehub-frontend .
docker run -d -p 80:80 tradehub-frontend
```

### Nginx 配置

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://backend-server:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### Vercel 部署

```bash
# 安装 Vercel CLI
npm i -g vercel

# 部署
vercel
```

---

## ❓ 常见问题

### Q1: 如何修改开发服务器端口？

**A:** 在 `vite.config.ts` 中添加：

```typescript
export default defineConfig({
  server: {
    port: 3000,
  },
})
```

### Q2: 如何解决跨域问题？

**A:** 在 `vite.config.ts` 中配置代理：

```typescript
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
```

### Q3: TypeScript 报错找不到模块？

**A:** 运行以下命令重新生成类型声明：

```bash
npm run build
```

### Q4: 如何启用 HTTPS？

**A:** 在 `vite.config.ts` 中配置：

```typescript
export default defineConfig({
  server: {
    https: true,
  },
})
```

更多问题请查看 [Issues](https://github.com/cn718-xcp/TradeHub/issues)。

---

## 🤝 贡献指南

欢迎为 TradeHub Frontend 做出贡献！请阅读后端的：

- 📖 [贡献指南](../secondhand/CONTRIBUTING.md)
- 📜 [行为准则](../secondhand/CODE_OF_CONDUCT.md)

---

## 📄 许可证

本项目采用 MIT 许可证 - 查看仓库根目录 [LICENSE](../LICENSE) 文件了解详情

---

## 📞 联系方式

- **项目负责人**: cn718-xcp
- **Email**: 18100452718@163.com
- **GitHub Issues**: [创建新 Issue](https://github.com/cn718-xcp/TradeHub/issues)

---

## ⭐ Star History

如果这个项目对你有帮助，请给个 Star ⭐

[![Star History Chart](https://api.star-history.com/svg?repos=cn718-xcp/TradeHub&type=Date)](https://star-history.com/#cn718-xcp/TradeHub&Date)

---

## 🙏 致谢

感谢以下开源项目：

- [Vue.js](https://vuejs.org/)
- [Vite](https://vitejs.dev/)
- [Element Plus](https://element-plus.org/)
- [Pinia](https://pinia.vuejs.org/)
- [Vue Router](https://router.vuejs.org/)
- [ECharts](https://echarts.apache.org/)

---

<div align="center">

Made with ❤️ by cn718-xcp

[回到顶部 ↑](#tradehub-frontend---二手交易平台前端)

</div>
