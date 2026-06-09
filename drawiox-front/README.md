# Vue 3 + TypeScript + Vite

This template should help get you started developing with Vue 3 and TypeScript in Vite.

## Recommended IDE Setup

- [VS Code](https://code.visualstudio.com/) + [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (and disable Vetur) + [TypeScript Vue Plugin (Volar)](https://marketplace.visualstudio.com/items?itemName=Vue.vscode-typescript-vue-plugin).

## Type Support for `.vue` Imports in TS

TypeScript cannot handle type information for `.vue` imports by default, so we replace the `tsc` CLI with `vue-tsc` for type checking. In editors, we need the [TypeScript Vue Plugin (Volar)](https://marketplace.visualstudio.com/items?itemName=Vue.vscode-typescript-vue-plugin) to make the TypeScript language service aware of `.vue` types.

## Project Setup

```sh
npm install
```

### Compile and Hot-Reload for Development

```sh
npm run dev
```

### Type-Check, Compile and Minify for Production

```sh
npm run build
```

### Run Unit Tests with [Vitest](https://vitest.dev/)

```sh
npm run test:unit
```

## DrawioX Vue3 版本

基于Vue3 + TypeScript + Vite + Element Plus构建的现代化在线绘图工具。

### 技术栈

- Vue 3.4+ (Composition API)
- TypeScript 5.3+
- Vite 5.0+
- Element Plus 2.4+
- Vue Router 4.2+
- Pinia 2.1+
- Axios 1.6+
- UnoCSS 0.58+

### 主要功能

- 用户认证系统
- 文件管理系统
- Drawio绘图编辑器集成
- 用户权限管理
- 文件共享功能

### 开发指南

#### 项目结构

```
src/
├── api/           # API接口
├── assets/        # 静态资源
├── components/    # 公共组件
├── composables/   # 组合式函数
├── layouts/       # 布局组件
├── router/        # 路由配置
├── stores/        # 状态管理
├── types/         # 类型定义
├── utils/         # 工具函数
└── views/         # 页面组件
```

#### 开发命令

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 代码检查
npm run lint

# 代码格式化
npm run format
```

### 注意事项

1. 确保后端API服务正常运行在 http://localhost:8080
2. Drawio核心文件需要放置在 public/drawio/ 目录下
3. 开发环境代理配置在 vite.config.ts 中

### 许可证

ISC