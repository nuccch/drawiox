# DrawioX - 前后端分离架构

基于Drawio开发的带用户管理功能的绘图工具，采用前后端分离架构。

## 项目结构

```
drawiox/
├── drawiox-front/                    # 前端项目（Vue 3 + TypeScript + Vite）
│   ├── src/                          # 源代码
│   │   ├── api/                      # API接口封装
│   │   │   └── modules/              # 各模块API
│   │   ├── components/               # 组件
│   │   │   ├── common/               # 通用组件
│   │   │   ├── drawio/               # Drawio相关组件
│   │   │   ├── file/                 # 文件相关组件
│   │   │   └── user/                 # 用户相关组件
│   │   ├── composables/              # 组合式函数
│   │   ├── layouts/                  # 布局组件
│   │   ├── router/                   # 路由配置
│   │   ├── stores/                   # 状态管理（Pinia）
│   │   ├── types/                    # TypeScript类型定义
│   │   ├── utils/                    # 工具函数
│   │   ├── views/                    # 页面组件
│   │   │   ├── auth/                 # 认证页面（登录/注册）
│   │   │   ├── dashboard/            # 仪表盘
│   │   │   ├── draw/                 # 绘图编辑器
│   │   │   ├── error/                # 错误页面（404/500）
│   │   │   ├── file/                 # 文件管理页面
│   │   │   └── user/                 # 用户管理页面
│   │   ├── App.vue                   # 根组件
│   │   └── main.ts                   # 入口文件
│   ├── public/                       # 静态资源
│   │   └── drawio/                   # Drawio核心文件
│   ├── dist/                         # 构建输出
│   ├── tests/                        # 测试目录
│   │   ├── unit/                     # 单元测试
│   │   └── e2e/                      # 端到端测试
│   ├── package.json                  # 前端依赖
│   ├── vite.config.ts                # Vite配置
│   ├── tsconfig.json                 # TypeScript配置
│   └── uno.config.ts                 # UnoCSS配置
│
├── drawiox-backend/                  # 后端项目（Spring Boot）
│   ├── src/main/java/org/chench/extra/drawiox/
│   │   ├── DrawioXApplication.java   # Spring Boot启动类
│   │   ├── advice/                   # 全局异常处理
│   │   ├── config/                   # 配置类
│   │   │   ├── CorsConfig.java       # CORS跨域配置
│   │   │   ├── MvcConfig.java        # MVC配置
│   │   │   ├── MybatisConfig.java    # MyBatis配置
│   │   │   └── IndexConfig.java      # 首页配置
│   │   ├── constant/                 # 常量定义
│   │   ├── controller/               # REST API控制器
│   │   │   ├── IndexController.java  # API欢迎页
│   │   │   ├── SysUserController.java# 用户管理API
│   │   │   └── DrawFileController.java# 文件管理API
│   │   ├── core/                     # 核心工具类
│   │   ├── entity/                   # 实体类
│   │   ├── exception/                # 自定义异常
│   │   ├── interceptor/              # 认证拦截器
│   │   ├── mapper/                   # MyBatis映射接口
│   │   ├── service/                  # 服务层
│   │   │   └── impl/                 # 服务实现
│   │   ├── util/                     # 工具类
│   │   ├── vo/                       # 返回对象
│   │   └── wrapper/                  # 查询包装器
│   ├── src/main/resources/           # 配置文件
│   │   ├── application.yml           # 主配置文件
│   │   ├── application-dev.yml       # 开发环境配置
│   │   ├── banner.txt                # 启动横幅
│   │   └── logback-config.xml        # 日志配置
│   ├── sql/                          # 数据库脚本
│   │   ├── ddl.sql                   # 建表语句
│   │   └── dml.sql                   # 数据初始化
│   ├── etc/                          # 额外配置
│   │   └── docker/                   # Docker配置
│   └── pom.xml                       # Maven配置
│
├── LICENSE                           # 许可证
└── README.md                         # 项目说明
```

## 技术栈

### 前端
| 分类 | 技术 | 版本 |
|------|------|------|
| 框架 | Vue | 3.4+ |
| 构建工具 | Vite | 5.0+ |
| 类型系统 | TypeScript | 5.3+ |
| UI组件库 | Element Plus | 2.4+ |
| 状态管理 | Pinia | 2.1+ |
| 路由管理 | Vue Router | 4.2+ |
| 网络请求 | Axios | 1.6+ |
| 样式 | UnoCSS + SCSS | 0.58+ |

### 后端
| 分类 | 技术 | 版本 |
|------|------|------|
| 框架 | Spring Boot | 2.7.0 |
| 数据库 | MySQL | 8.0+ |
| ORM | MyBatis Plus | 3.5+ |
| 认证 | Token认证 | 自定义 |
| 跨域 | CORS | Spring内置 |

## 快速开始

### 后端启动

```bash
# 1. 进入后端目录
cd drawiox-backend

# 2. 配置数据库
# 修改 src/main/resources/application-dev.yml
# 配置数据库连接信息（数据库名：drawiox，用户名：root，密码：root）

# 3. 初始化数据库
# 执行 sql/ddl.sql 创建表结构
# 执行 sql/dml.sql 初始化数据

# 4. 启动后端服务
mvn spring-boot:run

# 后端服务运行在 http://localhost:8080
```

### 前端启动

```bash
# 1. 进入前端目录
cd drawiox-front

# 2. 安装依赖
npm install

# 3. 启动开发服务器
npm run dev

# 前端服务运行在 http://localhost:3000
# API请求会自动代理到后端 http://localhost:8080
```

## 生产部署

### 后端部署

```bash
cd drawiox-backend
mvn clean package
java -jar target/DrawioX-1.0.0.jar
```

### 前端部署

```bash
cd drawiox-front
npm run build
# 将dist目录部署到Nginx或CDN
```

### Nginx配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态资源
    location / {
        root /path/to/drawiox-front/dist;
        try_files $uri $uri/ /index.html;
    }

    # API代理到后端
    location /api/ {
        proxy_pass http://localhost:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

## API接口

### 认证相关
| 接口 | 方法 | 描述 |
|------|------|------|
| `/login` | GET | 用户登录 |
| `/logout` | GET | 用户登出 |
| `/user/info` | GET | 获取当前用户信息 |
| `/user/register` | POST | 用户注册 |

### 文件管理
| 接口 | 方法 | 描述 |
|------|------|------|
| `/draw/createId` | GET | 创建文件ID |
| `/draw/get` | GET | 获取文件信息 |
| `/draw/save` | POST | 保存文件 |
| `/draw/list` | POST | 获取文件列表 |
| `/draw/del/{drawId}` | DELETE | 删除文件 |
| `/draw/updateShared` | POST | 更新共享状态 |

### 用户管理
| 接口 | 方法 | 描述 |
|------|------|------|
| `/user/list` | POST | 用户列表（管理员） |
| `/user/enable/{userId}` | POST | 启用用户 |
| `/user/disable/{userId}` | POST | 禁用用户 |

## 认证机制

项目使用基于Token的认证机制：

1. 用户登录成功后，后端生成Token并返回
2. 前端将Token存储在localStorage
3. 后续请求在Header中携带Token：`Authorization: {token}`
4. 后端拦截器验证Token有效性

## 开发说明

### 前端开发规范
- 使用Vue 3 Composition API编写组件
- 使用Pinia进行状态管理
- 使用TypeScript确保类型安全
- API请求统一通过`src/api/modules`下的模块封装
- 组件命名使用PascalCase
- 文件命名使用kebab-case

### 后端开发规范
- 使用Spring Boot注解开发REST API
- 使用MyBatis Plus操作数据库
- 使用拦截器进行权限验证
- 统一返回格式：`{status: 200, msg: "成功", data: {...}}`
- 异常处理统一通过`ExceptionAdvice`处理

## 项目统计

| 项目 | 文件数 | 说明 |
|------|--------|------|
| 前端源码 | ~50个 | Vue组件、API、工具函数等 |
| 前端静态资源 | ~3500个 | Drawio核心文件 |
| 后端源码 | 46个 | Java类文件 |
| 配置文件 | 8个 | 应用配置、日志配置等 |
| 数据库脚本 | 2个 | DDL和DML |

## 许可证

MIT License