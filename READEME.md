# Fullstack Admin 管理系统

> 基于 Vue3 + FastAPI 的前后端分离后台管理系统

---

## 📦 技术栈

### 前端 (`web/`)

| 技术 | 版本 | 说明 |
|------|------|------|
| node | 20.14.0 | -------- |
| Vue | ^3.4.21 | 渐进式前端框架 |
| Vite | ^5.2.0 | 构建工具 / 开发服务器 |
| TypeScript | ^5.2.2 | 类型安全 |
| Element Plus | ^2.6.3 | UI 组件库 |
| Vue Router | ^4.3.0 | 前端路由 |
| Pinia | ^2.1.7 | 状态管理 |
| pinia-plugin-persistedstate | ^3.2.1 | Pinia 持久化（localStorage） |
| Axios | ^1.6.8 | HTTP 请求封装 |
| Sass | ^1.75.0 | CSS 预处理器 |
| unplugin-auto-import | ^0.17.5 | API 自动导入 |
| unplugin-vue-components | ^0.27.0 | 组件自动注册 |

### 后端 (`server/`)

| 技术 | 版本 | 说明 |
|------|------|------|
| Python | 3.9.x | 运行环境（须 3.9，有预编译 wheel） |
| FastAPI | 0.111.0 | Web 框架 |
| Uvicorn | 0.29.0 | ASGI 服务器 |
| SQLAlchemy | 2.0.30 | ORM |
| PyMySQL | 1.1.1 | MySQL 驱动 |
| Alembic | 1.13.1 | 数据库迁移 |
| greenlet | 2.0.2 | 协程支持（须用预编译包） |
| python-jose | 3.3.0 | JWT 生成/验证 |
| passlib | 1.7.4 | 密码哈希 |
| bcrypt | 3.2.2 | bcrypt 算法（⚠️ 须 <4.0，否则与 passlib 不兼容） |
| pydantic-settings | 2.2.1 | 配置管理 |
| python-dotenv | 1.0.1 | .env 文件读取 |

### 数据库 & 工具

| 工具 | 版本要求 | 说明 |
|------|---------|------|
| MySQL | 5.7+ / 8.0+ | 关系型数据库 |
| Node.js | 18+ | 前端运行环境 |
| pnpm | 8+ | 前端包管理器 |

---

## 📁 项目结构

```
fullstack/
├── web/                        # 前端项目
│   ├── src/
│   │   ├── api/                # 接口封装（auth.ts, user.ts...）
│   │   ├── stores/             # Pinia 状态（user.ts）
│   │   ├── router/             # 路由配置
│   │   ├── views/              # 页面组件（login/...）
│   │   ├── utils/              # 工具函数（request.ts Axios 封装）
│   │   └── styles/             # 全局样式 / SCSS 变量
│   ├── vite.config.ts          # Vite 配置（含开发代理）
│   └── package.json
│
├── server/                     # 后端项目
│   ├── app/
│   │   ├── api/v1/             # 路由（auth.py, users.py）
│   │   ├── core/               # 核心模块（config, database, security, deps, response）
│   │   ├── crud/               # 数据库操作
│   │   ├── models/             # SQLAlchemy 模型（sys_user）
│   │   ├── schemas/            # Pydantic Schema（请求/响应体）
│   │   └── main.py             # FastAPI 应用入口
│   ├── init_db.py              # 数据库初始化脚本
│   ├── requirements.txt        # Python 依赖
│   └── .venv/                  # Python 虚拟环境（本地，不提交）
│
├── .gitignore                  # Git 忽略配置
└── READEME.md                  # 本文件
```

---

## ⚙️ 环境配置

### 数据库默认配置（`server/app/core/config.py`）

```
DB_HOST     = localhost
DB_PORT     = 3306
DB_USER     = root
DB_PASSWORD = 123456
DB_NAME     = admin_db
```

> 如需修改，在 `server/` 目录下创建 `.env` 文件覆盖默认值：
> ```env
> DB_HOST=localhost
> DB_PORT=3306
> DB_USER=root
> DB_PASSWORD=你的密码
> DB_NAME=admin_db
> ```

### API 路由规则

- 后端路由前缀：`/api/v1/...`
- 前端开发代理：`/api/*` → `http://localhost:8080/api/*`（Vite proxy 透传，不 strip 路径）
- 跨域允许源：`http://localhost:5173`、`http://127.0.0.1:5173`

---

## 🚀 运行步骤

### 第一次运行（初始化）

#### 1. 启动 MySQL

确保 MySQL 服务已启动，数据库会由初始化脚本自动创建，**无需手动建库**。

#### 2. 初始化后端虚拟环境

```powershell
# 进入后端目录
cd fullstack/server

# 创建虚拟环境（只需一次）
python -m venv .venv

# 激活虚拟环境（Windows PowerShell）
.\.venv\Scripts\Activate.ps1

# 升级 pip
python -m pip install --upgrade pip

# 安装依赖（greenlet 须用预编译包，否则在 Python 3.9 / Windows 下编译失败）
pip install greenlet==2.0.2 --only-binary=greenlet
pip install -r requirements.txt
```

#### 3. 初始化数据库 & 创建管理员账号

```powershell
# 在 server/ 目录下执行（虚拟环境已激活）
python init_db.py
```

> 执行成功后会输出：
> ```
> ✅ 数据库 [admin_db] 就绪
> ✅ 数据库表创建完成
> ✅ 超级管理员创建成功: id=1, username=admin
> 🎉 初始化完成！默认账号: admin / Admin@123
> ```

#### 4. 安装前端依赖

```powershell
# 进入前端目录
cd fullstack/web

# 安装依赖
pnpm install
```

---

### 日常启动

#### 启动后端（终端 1）

```powershell
cd fullstack/server
.\.venv\Scripts\uvicorn.exe app.main:app --reload --host 0.0.0.0 --port 8080
```

后端地址：http://localhost:8080
Swagger 文档：http://localhost:8080/docs

#### 启动前端（终端 2）

```powershell
cd fullstack/web
pnpm dev
```

前端地址：http://localhost:5173

---

## 🔑 默认账号

| 字段 | 值 |
|------|-----|
| 用户名 | `admin` |
| 密码 | `Admin@123` |
| 角色 | 超级管理员 |

---

## 🔌 接口说明

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/v1/auth/login` | 用户登录，返回 JWT Token |
| POST | `/api/v1/auth/logout` | 用户登出 |
| GET | `/api/v1/auth/userinfo` | 获取当前用户信息（需 Token） |
| GET | `/api/v1/users` | 用户列表（需 Token） |
| POST | `/api/v1/users` | 创建用户（需 Token） |
| PUT | `/api/v1/users/{id}` | 更新用户（需 Token） |
| DELETE | `/api/v1/users/{id}` | 删除用户（需 Token） |

> Token 使用方式：请求头加 `Authorization: Bearer <token>`

---

## ⚠️ 已知问题 & 解决方案

### 1. greenlet 编译失败（Windows + Python 3.9）

**症状：** `pip install sqlalchemy` 时 greenlet 报 C++ 编译错误

**解决：**
```powershell
pip install greenlet==2.0.2 --only-binary=greenlet
```

### 2. bcrypt 与 passlib 不兼容

**症状：** `ValueError: password cannot be longer than 72 bytes` 或 `(trapped) error reading bcrypt version`

**原因：** bcrypt >= 4.0 移除了 `__about__` 模块，passlib 1.7.4 依赖该模块

**解决：** `requirements.txt` 已固定 `bcrypt==3.2.2`，重新安装依赖即可

### 3. 数据库不存在

**症状：** `(1049, "Unknown database 'admin_db'")`

**解决：** 运行 `python init_db.py`，脚本会自动创建数据库

---

## 📝 统一响应格式

后端所有接口返回统一格式：

```json
{
  "code": 0,          // 0 = 成功，非 0 = 失败
  "message": "success",
  "data": {}          // 实际数据
}
```

前端 Axios 响应拦截器已自动解包 `data` 字段，业务代码直接使用返回值即可。