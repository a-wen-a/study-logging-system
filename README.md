# Study Logging System / 学习日志系统

[English](#english) | [中文](#中文)

---

## English

A Spring Boot-based study log management system with user registration/login, JWT token authentication, password change, and CRUD for study logs. It also ships with a vanilla HTML/CSS/JS frontend, where login, register, and the main feature page are separate pages.

### Tech Stack

| Category | Technology |
| --- | --- |
| Backend Framework | Spring Boot 4.2.0 |
| JDK | Java 25 |
| Persistence | MyBatis 4.1.0 |
| Database | MySQL |
| Password Hashing | spring-security-crypto (BCrypt) |
| Token | JJWT 0.13.0 (JWT) |
| Validation | spring-boot-starter-validation |
| Utility | Lombok |
| Build Tool | Maven |
| Frontend | Vanilla HTML / CSS / JavaScript (no framework) |

### Features

- User module
  - Register (password hashed with BCrypt before saving)
  - Login (verify password, then issue a JWT valid for 24 hours)
  - Change password
  - Query the current logged-in user
- Study log module
  - Query the current user's log list
  - Add a log
  - Delete a log
  - Update log content
  - Update log date
  - Update both content and date
- Frontend pages
  - Login page `login.html`
  - Register page `register.html`
  - Main page `index.html` (log CRUD + change password)

### Project Structure

```
study-logging-system
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java/com/ilzu/studyloggingsystem
    │   │   ├── StudyLoggingSystemApplication.java   # Application entry point
    │   │   ├── advice
    │   │   │   └── GlobalExceptionHandle.java       # Global exception handler
    │   │   ├── baen                                 # Entities
    │   │   │   ├── DBUser.java
    │   │   │   └── DBStudyLog.java
    │   │   ├── common
    │   │   │   └── R.java                           # Unified response wrapper
    │   │   ├── config
    │   │   │   ├── CorsConfig.java                  # CORS configuration
    │   │   │   ├── PasswordConfig.java              # BCrypt encoder
    │   │   │   └── WebConfig.java                   # Interceptor registration
    │   │   ├── controller
    │   │   │   ├── UserController.java              # User APIs
    │   │   │   └── StudyLogController.java          # Study log APIs
    │   │   ├── dto
    │   │   │   └── UserDTO.java                     # Login / register input
    │   │   ├── exception
    │   │   │   ├── BusinessException.java
    │   │   │   └── BusinessExceptionEnum.java
    │   │   ├── interception
    │   │   │   └── LogInInterceptor.java            # Token validation interceptor
    │   │   ├── mapper
    │   │   │   ├── UserMapper.java
    │   │   │   └── StudyLogMapper.java
    │   │   ├── resover
    │   │   │   └── UserArgumentResolver.java        # Currently unused, safe to delete
    │   │   ├── service
    │   │   │   ├── LogInService.java
    │   │   │   ├── RegistrationService.java
    │   │   │   └── StudyLogService.java
    │   │   ├── util
    │   │   │   └── JwtUtil.java                     # JWT generation / parsing
    │   │   └── vo
    │   │       ├── UserVO.java
    │   │       └── StudyLogVO.java
    │   └── resources
    │       ├── application.properties
    │       ├── mapper
    │       │   ├── UserMapper.xml
    │       │   └── StudyLogMapper.xml
    │       └── static                               # Frontend pages
    │           ├── index.html                       # Main page
    │           ├── login.html                       # Login page
    │           ├── register.html                    # Register page
    │           ├── css
    │           │   └── app.css
    │           └── js
    │               ├── api.js                       # Shared request helper
    │               ├── login.js
    │               ├── register.js
    │               └── index.js
    └── test
        └── java/com/ilzu/studyloggingsystem
```

### Quick Start

#### 1. Requirements

- JDK 25
- Maven 3.6+
- MySQL 5.7+ (8.0 recommended)

#### 2. Initialize the Database

```sql
CREATE DATABASE IF NOT EXISTS `study-logging-system`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `study-logging-system`;

-- User table
CREATE TABLE IF NOT EXISTS `user` (
  `user_id`   INT          NOT NULL AUTO_INCREMENT COMMENT 'User ID',
  `user_name` VARCHAR(64)  NOT NULL                COMMENT 'Username',
  `user_psw`  VARCHAR(128) NOT NULL                COMMENT 'Password (BCrypt hash)',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_user_name` (`user_name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'User table';

-- Study log table
CREATE TABLE IF NOT EXISTS `study_log` (
  `log_id`  INT  NOT NULL AUTO_INCREMENT COMMENT 'Log ID',
  `user_id` INT  NOT NULL                COMMENT 'User ID',
  `date`    DATE NOT NULL                COMMENT 'Study date',
  `logging` TEXT                         COMMENT 'Study content',
  PRIMARY KEY (`log_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'Study log table';
```

#### 3. Configure Environment Variables

The database password and JWT secret in `application.properties` are injected via environment variables:

```properties
spring.datasource.password=${MYSQL_PASSWORD}
jwt.secret=${JWT_SECRET}
jwt.expire=86400000
```

Set these two environment variables before starting:

**Windows (PowerShell / CMD)**

```bat
set MYSQL_PASSWORD=your_db_password
set JWT_SECRET=a_random_string_at_least_32_chars_long
```

**macOS / Linux**

```bash
export MYSQL_PASSWORD=your_db_password
export JWT_SECRET=a_random_string_at_least_32_chars_long
```

> `JWT_SECRET` should be a random string of at least 32 characters (HMAC-SHA256 requires a key of at least 256 bits).

#### 4. Run the Project

```bash
mvn spring-boot:run
```

The service runs at `http://localhost:8080` by default.

#### 5. Open the Frontend

Open in a browser:

```
http://localhost:8080/login.html
```

After a successful login, you will be redirected to `index.html`.

> ⚠️ **Important: static resources must be excluded from the interceptor**
>
> `LogInInterceptor` applies to `/**`. If static resources are not excluded, loading `login.html`, `css/app.css`, `js/*.js` will also return 401 because there is no token, and the pages will not open at all.
>
> Add the static resource paths to `excludePathPatterns` in [WebConfig.java](src/main/java/com/ilzu/studyloggingsystem/config/WebConfig.java):
>
> ```java
> List<String> excludePathPatterns = List.of(
>     "/login", "/register", "/error",
>     "/", "/index.html", "/login.html", "/register.html",
>     "/css/**", "/js/**", "/favicon.ico"
> );
> ```

### Authentication

1. Call `POST /login`. On success, `data` in the response is the JWT token (a string).
2. Every protected endpoint must carry the token in the request header:

```
token: <JWT returned by /login>
```

3. `LogInInterceptor` validates the token and puts `userId` / `username` into request attributes for controllers to use.
4. A missing or invalid token returns `401 Unauthorized`.
5. The token is valid for 24 hours by default (`jwt.expire=86400000` ms).

### API Documentation

Unified response format:

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

`code == 200` means success; any other value means failure, with details in `message`.

#### User APIs

| Method | Path | Parameters | Token required | Description |
| --- | --- | --- | --- | --- |
| POST | `/register` | body: `{username, password}` | No | User registration |
| POST | `/login` | body: `{username, password}` | No | User login; `data` is the JWT |
| POST | `/resetPassword` | body: `{username, password}` | Yes | Change password |
| GET | `/user` | none (user ID taken from token) | Yes | Query the current logged-in user |

#### Study Log APIs

| Method | Path | Parameters | Token required | Description |
| --- | --- | --- | --- | --- |
| GET | `/studyLog` | none (user ID taken from token) | Yes | Query the current user's logs |
| POST | `/studyLog` | body: `{userId, studyLog, studyTime}` | Yes | Add a log |
| DELETE | `/studyLog/{id}` | path: `id` | Yes | Delete a log |
| PUT | `/studyLog/Log` | body: `{id, studyLog}` | Yes | Update log content |
| PUT | `/studyLog/Date` | body: `{id, studyTime}` | Yes | Update log date |
| PUT | `/studyLog/LoggingAndDate` | body: `{id, studyLog, studyTime}` | Yes | Update both content and date |

> Field notes:
> - The log **request body** uses `id / studyLog / studyTime`;
> - The log **response body** (entity) uses `logId / logging / date` — note the naming inconsistency.
> - `studyTime` is a date string in `yyyy-MM-dd` format.

#### Examples

Register:

```bash
curl -X POST "http://localhost:8080/register" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'
```

Login:

```bash
curl -X POST "http://localhost:8080/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'
```

Sample login response:

```json
{
  "code": 200,
  "message": "登录成功",
  "data": "eyJhbGciOiJIUzI1NiJ9..."
}
```

Query the current user with the token:

```bash
curl "http://localhost:8080/user" -H "token: <JWT>"
```

Add a study log:

```bash
curl -X POST "http://localhost:8080/studyLog" \
  -H "Content-Type: application/json" \
  -H "token: <JWT>" \
  -d '{"userId": 1, "studyLog": "Studied 50 words", "studyTime": "2026-12-03"}'
```

### Unified Response `R`

Fields of `R<T>`:

- `code`: business status code
  - `200` success
  - `101` username already in use
  - `301` user does not exist
  - `302` wrong username or password
  - `400` invalid parameters
  - `0` other unexpected errors
- `message`: human-readable message
- `data`: business data

### Known Issues / TODO

- Delete/update log endpoints operate only by `id` and do not verify that the log belongs to the current user (broken access control risk).
- `/resetPassword` looks up the user by the `username` in the body and does not verify it matches the token's user.
- The interceptor returns 401 with an empty body instead of the unified `R` structure.
- The global exception handler catches `Throwable` and returns HTTP 200; error messages may leak internal details.
- `resover/UserArgumentResolver.java` is currently unused and can be deleted.
- Test classes (`DBTest`, `ServiceTest`, `JwtTest`) depend on a real MySQL instance and contain write/delete operations; run them with care.

### License

This project is for learning purposes only.

---

## 中文

一个基于 Spring Boot 的学习日志管理系统，提供用户注册/登录、JWT 令牌认证、密码修改，以及学习日志的增删改查。项目自带一套原生 HTML/CSS/JS 前端页面，登录、注册、功能各自独立成页。

### 技术栈

| 分类 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 4.2.0 |
| JDK | Java 25 |
| 持久层 | MyBatis 4.1.0 |
| 数据库 | MySQL |
| 密码加密 | spring-security-crypto（BCrypt） |
| 令牌 | JJWT 0.13.0（JWT） |
| 参数校验 | spring-boot-starter-validation |
| 工具库 | Lombok |
| 构建工具 | Maven |
| 前端 | 原生 HTML / CSS / JavaScript（无框架） |

### 功能特性

- 用户模块
  - 注册（密码用 BCrypt 加密后入库）
  - 登录（校验密码后签发 JWT，令牌有效期 24 小时）
  - 修改密码
  - 查询当前登录用户信息
- 学习日志模块
  - 查询当前用户的日志列表
  - 新增日志
  - 删除日志
  - 修改日志内容
  - 修改日志日期
  - 同时修改内容与日期
- 前端页面
  - 登录页 `login.html`
  - 注册页 `register.html`
  - 功能主页 `index.html`（日志增删改查 + 修改密码）

### 项目结构

```
study-logging-system
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java/com/ilzu/studyloggingsystem
    │   │   ├── StudyLoggingSystemApplication.java   # 启动类
    │   │   ├── advice
    │   │   │   └── GlobalExceptionHandle.java       # 全局异常处理
    │   │   ├── baen                                 # 实体（Entity）
    │   │   │   ├── DBUser.java
    │   │   │   └── DBStudyLog.java
    │   │   ├── common
    │   │   │   └── R.java                           # 统一返回结果
    │   │   ├── config
    │   │   │   ├── CorsConfig.java                  # 跨域配置
    │   │   │   ├── PasswordConfig.java              # BCrypt 编码器
    │   │   │   └── WebConfig.java                   # 拦截器注册
    │   │   ├── controller
    │   │   │   ├── UserController.java              # 用户相关接口
    │   │   │   └── StudyLogController.java          # 学习日志接口
    │   │   ├── dto
    │   │   │   └── UserDTO.java                     # 登录/注册入参
    │   │   ├── exception
    │   │   │   ├── BusinessException.java
    │   │   │   └── BusinessExceptionEnum.java
    │   │   ├── interception
    │   │   │   └── LogInInterceptor.java            # 令牌校验拦截器
    │   │   ├── mapper
    │   │   │   ├── UserMapper.java
    │   │   │   └── StudyLogMapper.java
    │   │   ├── resover
    │   │   │   └── UserArgumentResolver.java        # 目前未使用，可删除
    │   │   ├── service
    │   │   │   ├── LogInService.java
    │   │   │   ├── RegistrationService.java
    │   │   │   └── StudyLogService.java
    │   │   ├── util
    │   │   │   └── JwtUtil.java                     # JWT 生成与解析
    │   │   └── vo
    │   │       ├── UserVO.java
    │   │       └── StudyLogVO.java
    │   └── resources
    │       ├── application.properties
    │       ├── mapper
    │       │   ├── UserMapper.xml
    │       │   └── StudyLogMapper.xml
    │       └── static                               # 前端页面
    │           ├── index.html                       # 功能主页
    │           ├── login.html                       # 登录页
    │           ├── register.html                    # 注册页
    │           ├── css
    │           │   └── app.css
    │           └── js
    │               ├── api.js                       # 公共请求封装
    │               ├── login.js
    │               ├── register.js
    │               └── index.js
    └── test
        └── java/com/ilzu/studyloggingsystem
```

### 快速开始

#### 1. 环境要求

- JDK 25
- Maven 3.6+
- MySQL 5.7+（建议 8.0）

#### 2. 初始化数据库

```sql
CREATE DATABASE IF NOT EXISTS `study-logging-system`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `study-logging-system`;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `user_id`   INT          NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` VARCHAR(64)  NOT NULL                COMMENT '用户名',
  `user_psw`  VARCHAR(128) NOT NULL                COMMENT '密码（BCrypt 密文）',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_user_name` (`user_name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 学习日志表
CREATE TABLE IF NOT EXISTS `study_log` (
  `log_id`  INT  NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` INT  NOT NULL                COMMENT '用户ID',
  `date`    DATE NOT NULL                COMMENT '学习日期',
  `logging` TEXT                         COMMENT '学习内容',
  PRIMARY KEY (`log_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学习日志表';
```

#### 3. 配置环境变量

`application.properties` 中的数据库密码和 JWT 密钥通过环境变量注入：

```properties
spring.datasource.password=${MYSQL_PASSWORD}
jwt.secret=${JWT_SECRET}
jwt.expire=86400000
```

启动前需要设置这两个环境变量：

**Windows（PowerShell / CMD）**

```bat
set MYSQL_PASSWORD=你的数据库密码
set JWT_SECRET=一段足够长的随机字符串
```

**macOS / Linux**

```bash
export MYSQL_PASSWORD=你的数据库密码
export JWT_SECRET=一段足够长的随机字符串
```

> `JWT_SECRET` 建议使用至少 32 位的随机字符串（HMAC-SHA256 要求密钥长度 ≥ 256 位）。

#### 4. 启动项目

```bash
mvn spring-boot:run
```

启动成功后服务运行在 `http://localhost:8080`。

#### 5. 访问前端页面

浏览器打开：

```
http://localhost:8080/login.html
```

登录成功后会跳转到 `index.html`。

> ⚠️ **重要：拦截器需要放行静态资源**
>
> `LogInInterceptor` 对 `/**` 生效，如果不排除静态资源，加载 `login.html`、`css/app.css`、`js/*.js` 等文件时也会因为没有 token 被返回 401，页面根本打不开。
>
> 请在 [WebConfig.java](src/main/java/com/ilzu/studyloggingsystem/config/WebConfig.java) 的 `excludePathPatterns` 中补上静态资源路径：
>
> ```java
> List<String> excludePathPatterns = List.of(
>     "/login", "/register", "/error",
>     "/", "/index.html", "/login.html", "/register.html",
>     "/css/**", "/js/**", "/favicon.ico"
> );
> ```

### 认证说明

1. 调用 `POST /login` 登录成功，返回结果中的 `data` 就是 JWT 令牌（字符串）。
2. 之后访问所有受保护接口，都要在请求头中携带该令牌：

```
token: <登录返回的 JWT>
```

3. 拦截器 `LogInInterceptor` 会校验令牌，校验通过后把 `userId` 和 `username` 放进 request 属性，供控制器使用。
4. 令牌缺失或非法时返回 `401 Unauthorized`。
5. 令牌默认有效期 24 小时（`jwt.expire=86400000` 毫秒）。

### API 文档

统一返回格式：

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

`code == 200` 表示业务成功，其余为失败；错误信息在 `message` 中。

#### 用户相关

| 方法 | 路径 | 参数 | 是否需要 token | 说明 |
| --- | --- | --- | --- | --- |
| POST | `/register` | body: `{username, password}` | 否 | 用户注册 |
| POST | `/login` | body: `{username, password}` | 否 | 用户登录，`data` 返回 JWT |
| POST | `/resetPassword` | body: `{username, password}` | 是 | 修改密码 |
| GET | `/user` | 无（用户 ID 从 token 取） | 是 | 查询当前登录用户 |

#### 学习日志相关

| 方法 | 路径 | 参数 | 是否需要 token | 说明 |
| --- | --- | --- | --- | --- |
| GET | `/studyLog` | 无（用户 ID 从 token 取） | 是 | 查询当前用户的日志列表 |
| POST | `/studyLog` | body: `{userId, studyLog, studyTime}` | 是 | 新增日志 |
| DELETE | `/studyLog/{id}` | path: `id` | 是 | 删除日志 |
| PUT | `/studyLog/Log` | body: `{id, studyLog}` | 是 | 修改日志内容 |
| PUT | `/studyLog/Date` | body: `{id, studyTime}` | 是 | 修改日志日期 |
| PUT | `/studyLog/LoggingAndDate` | body: `{id, studyLog, studyTime}` | 是 | 同时修改内容与日期 |

> 字段说明：
> - 日志**请求体**用的是 `id / studyLog / studyTime`；
> - 日志**响应体**（实体）字段是 `logId / logging / date`，注意两者命名不一致。
> - `studyTime` 为日期字符串，格式 `yyyy-MM-dd`。

#### 调用示例

注册：

```bash
curl -X POST "http://localhost:8080/register" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'
```

登录：

```bash
curl -X POST "http://localhost:8080/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'
```

登录返回示例：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": "eyJhbGciOiJIUzI1NiJ9..."
}
```

携带 token 查询当前用户：

```bash
curl "http://localhost:8080/user" -H "token: <JWT>"
```

新增学习日志：

```bash
curl -X POST "http://localhost:8080/studyLog" \
  -H "Content-Type: application/json" \
  -H "token: <JWT>" \
  -d '{"userId": 1, "studyLog": "背了 50 个单词", "studyTime": "2026-12-03"}'
```

### 统一返回类 R

`R<T>` 的字段：

- `code`：业务状态码
  - `200` 成功
  - `101` 用户名已被使用
  - `301` 用户不存在
  - `302` 用户名或密码错误
  - `400` 参数错误
  - `0` 其它未预期错误
- `message`：提示信息
- `data`：业务数据

### 已知问题与待优化

- 日志的删除/修改接口只按 `id` 操作，未校验该日志是否属于当前登录用户（存在越权风险）。
- `/resetPassword` 按 body 中的 `username` 查找用户，未校验是否等于当前 token 的用户。
- 拦截器返回 401 时响应体为空，未使用统一的 `R` 结构。
- 全局异常处理捕获 `Throwable` 并返回 HTTP 200，错误信息可能泄露内部细节。
- `resover/UserArgumentResolver.java` 目前未被使用，可以删除。
- 测试类（`DBTest`、`ServiceTest`、`JwtTest`）依赖真实 MySQL 且包含写/删操作，运行前请谨慎。

### 许可证

本项目仅用于学习。
