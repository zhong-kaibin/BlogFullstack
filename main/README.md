# Spring Boot 3 用户管理模块

基于 Spring Boot 3 搭建的用户管理模块，提供完整的增删改查功能。

## 技术栈

- **Spring Boot 3.2.1**
- **Spring Data JPA** - 数据持久层
- **Spring Web** - RESTful API
- **Spring Validation** - 参数校验
- **MySQL** - 数据库
- **Lombok** - 简化代码

## 项目结构

```
main/
├── src/main/java/com/example/usermanagement/
│   ├── UserManagementApplication.java    # 主启动类
│   ├── entity/
│   │   └── User.java                     # 用户实体
│   ├── dto/
│   │   ├── UserDTO.java                  # 用户数据传输对象
│   │   └── ApiResponse.java              # 统一响应格式
│   ├── repository/
│   │   └── UserRepository.java           # 数据访问层
│   ├── service/
│   │   └── UserService.java              # 业务逻辑层
│   └── controller/
│       ├── UserController.java           # 用户控制器
│       └── GlobalExceptionHandler.java   # 全局异常处理
└── src/main/resources/
    └── application.yml                   # 配置文件
```

## 数据库配置

1. 确保 MySQL 服务已启动
2. 创建数据库：
```sql
CREATE DATABASE user_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. 修改 `application.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/user_management
    username: root
    password: your_password
```

## 运行项目

### 方式一：使用启动脚本（推荐）

```bash
# Windows 双击运行
start.bat

# 或命令行运行
.\mvnw.cmd spring-boot:run
```

### 方式二：使用 Maven（需安装）

```bash
cd main
mvn spring-boot:run
```

### 方式三：使用 IDE

运行 `UserManagementApplication.java` 主类

### 前置要求

- JDK 17+（设置 `JAVA_HOME` 环境变量）
- MySQL 8.0+

## API 接口

### 1. 获取所有用户
```http
GET /api/users
```

### 2. 根据 ID 获取用户
```http
GET /api/users/{id}
```

### 3. 根据用户名获取用户
```http
GET /api/users/username/{username}
```

### 4. 创建用户
```http
POST /api/users
Content-Type: application/json

{
  "username": "zhangsan",
  "password": "123456",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "nickname": "张三",
  "status": 1
}
```

### 5. 更新用户
```http
PUT /api/users/{id}
Content-Type: application/json

{
  "username": "zhangsan",
  "password": "newpassword",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "nickname": "张三丰",
  "status": 1
}
```

### 6. 删除用户
```http
DELETE /api/users/{id}
```

### 7. 根据状态查询用户
```http
GET /api/users/status/{status}
```

### 8. 搜索用户
```http
GET /api/users/search?keyword=张三
```

## 响应格式

所有接口统一返回以下格式：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

## 数据表结构

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    nickname VARCHAR(50),
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL
);
```

## 功能特性

- ✅ 用户增删改查
- ✅ 参数校验（@Valid）
- ✅ 统一响应格式
- ✅ 全局异常处理
- ✅ 跨域支持
- ✅ 自动建表（JPA ddl-auto: update）
- ✅ 关键字搜索
- ✅ 状态筛选

## 注意事项

1. 首次运行会自动创建 `users` 表
2. 密码未加密，生产环境需集成 Spring Security
3. 默认端口 8080，可在 `application.yml` 中修改
