# Study Logging System (study-logging-system)

A Spring Boot-based study log management system that provides user registration, login, password reset, user query, and CRUD operations for study logs.

## Tech Stack

| Category             | Technology                     |
| :------------------- | :----------------------------- |
| Backend Framework    | Spring Boot 4.2.0              |
| JDK                  | Java 25                        |
| Persistence Layer    | MyBatis 4.1.0                  |
| Database             | MySQL                          |
| Parameter Validation | spring-boot-starter-validation |
| Utility Library      | Lombok                         |
| Build Tool           | Maven                          |

## Features

- User Module
  - User registration
  - User login
  - Reset password
  - Query user by ID
- Study Log Module
  - Query log list by user
  - Add log
  - Delete log
  - Update log content
  - Update log date
  - Update both log content and date

## Project Structure

text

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
    │   │   ├── controller
    │   │   │   ├── UserController.java              # User APIs
    │   │   │   └── StudyLogController.java          # Study log APIs
    │   │   ├── exception
    │   │   │   ├── BusinessException.java
    │   │   │   └── BusinessExceptionEnum.java
    │   │   ├── mapper
    │   │   │   ├── UserMapper.java
    │   │   │   └── StudyLogMapper.java
    │   │   ├── service
    │   │   │   ├── LogInService.java
    │   │   │   ├── RegistrationService.java
    │   │   │   └── StudyLogService.java
    │   │   └── vo                                   # View Objects (VO)
    │   │       ├── UserVO.java
    │   │       └── StudyLogVO.java
    │   └── resources
    │       ├── application.properties
    │       └── mapper
    │           ├── UserMapper.xml
    │           └── StudyLogMapper.xml
    └── test
        └── java/com/ilzu/studyloggingsystem
```



## Quick Start

### 1. Requirements

- JDK 25
- Maven 3.6+
- MySQL 5.7+ (8.0 recommended)

### 2. Initialize Database

Create the database and tables:

sql

```
CREATE DATABASE IF NOT EXISTS `study-logging-system`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `study-logging-system`;

-- User table
CREATE TABLE IF NOT EXISTS `user` (
  `user_id`   INT          NOT NULL AUTO_INCREMENT COMMENT 'User ID',
  `user_name` VARCHAR(64)  NOT NULL                COMMENT 'Username',
  `user_psw`  VARCHAR(128) NOT NULL                COMMENT 'Password',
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



### 3. Configure Database

Edit `src/main/resources/application.properties` and replace it with your own database credentials:

properties

```
spring.datasource.url=jdbc:mysql://localhost:3306/study-logging-system
spring.datasource.username=root
spring.datasource.password=your_password
```



### 4. Start the Project

bash

```
mvn spring-boot:run
```



After successful startup, the service runs at `http://localhost:8080` by default.

## API Documentation

Unified response format:

json

```
{
  "code": 200,
  "message": "success",
  "data": null
}
```



`code == 200` indicates business success; otherwise, it indicates failure. Error information is provided in `message`.

### User APIs

| Method | Path             | Parameters                           | Description       |
| :----- | :--------------- | :----------------------------------- | :---------------- |
| POST   | `/register`      | query: `username`, `password`        | User registration |
| POST   | `/login`         | query: `username`, `password`        | User login        |
| POST   | `/resetPassword` | body: `{userId, username, password}` | Reset password    |
| GET    | `/user/{id}`     | path: `id`                           | Query user by ID  |

### Study Log APIs

| Method | Path                       | Parameters                            | Description                  |
| :----- | :------------------------- | :------------------------------------ | :--------------------------- |
| GET    | `/studyLog/{userid}`       | path: `userid`                        | Query the log list of a user |
| POST   | `/studyLog`                | body: `{userId, studyLog, studyTime}` | Add a log                    |
| DELETE | `/studyLog/{id}`           | path: `id`                            | Delete a log                 |
| PUT    | `/studyLog/Log`            | body: `{id, studyLog}`                | Update log content           |
| PUT    | `/studyLog/Date`           | body: `{id, studyTime}`               | Update log date              |
| PUT    | `/studyLog/LoggingAndDate` | body: `{id, studyLog, studyTime}`     | Update both content and date |

> Note: The request body (VO) fields for study logs are `id / studyLog / studyTime`, while the response body (entity) fields are `logId / logging / date`. Note the naming inconsistency between the two.

### Examples

Register:

bash

```
curl -X POST "http://localhost:8080/register?username=zhangsan&password=123456"
```



Login:

bash

```
curl -X POST "http://localhost:8080/login?username=zhangsan&password=123456"
```



Add a study log:

bash

```
curl -X POST "http://localhost:8080/studyLog" \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "studyLog": "Memorized 50 words", "studyTime": "2026-11-27"}'
```



Query study logs:

bash

```
curl "http://localhost:8080/studyLog/1"
```



## Unified Response Class R

`R<T>` is used for unified API responses and contains the following fields:

- `code`: business status code (`200` success; `101` username already in use; `301` user does not exist; `302` password mismatch; `400` invalid parameter)
- `message`: prompt message
- `data`: business data (can be empty)

## Known Issues and TODO

- Passwords are currently stored in plaintext. Encryption (e.g., BCrypt) is recommended.
- The register/login APIs use `@RequestParam`, which is inconsistent with the JSON body style of other APIs. It is recommended to unify them.
- `GET /user/{id}` returns user information including the password field, which is a security risk.
- Some parameter validations (`@Valid`, `@NotBlank`) are not actually effective.
- The global exception handler catches too broadly (`Throwable`), and all exceptions return HTTP 200.

## License

This project is for learning purposes only.

------

# 学习日志系统（study-logging-system）

一个基于 Spring Boot 的学习日志管理系统，提供用户注册、登录、密码重置、用户查询，以及学习日志的增删改查功能。

## 技术栈

| 分类     | 技术                           |
| :------- | :----------------------------- |
| 后端框架 | Spring Boot 4.2.0              |
| JDK      | Java 25                        |
| 持久层   | MyBatis 4.1.0                  |
| 数据库   | MySQL                          |
| 参数校验 | spring-boot-starter-validation |
| 工具库   | Lombok                         |
| 构建工具 | Maven                          |

## 功能特性

- 用户模块
  - 用户注册
  - 用户登录
  - 重置密码
  - 按 ID 查询用户
- 学习日志模块
  - 按用户查询日志列表
  - 新增日志
  - 删除日志
  - 修改日志内容
  - 修改日志日期
  - 同时修改日志内容与日期

## 项目结构

text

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
    │   │   │   └── R.java                           # 统一返回结果封装
    │   │   ├── controller
    │   │   │   ├── UserController.java              # 用户相关接口
    │   │   │   └── StudyLogController.java          # 学习日志相关接口
    │   │   ├── exception
    │   │   │   ├── BusinessException.java
    │   │   │   └── BusinessExceptionEnum.java
    │   │   ├── mapper
    │   │   │   ├── UserMapper.java
    │   │   │   └── StudyLogMapper.java
    │   │   ├── service
    │   │   │   ├── LogInService.java
    │   │   │   ├── RegistrationService.java
    │   │   │   └── StudyLogService.java
    │   │   └── vo                                   # 视图对象（VO）
    │   │       ├── UserVO.java
    │   │       └── StudyLogVO.java
    │   └── resources
    │       ├── application.properties
    │       └── mapper
    │           ├── UserMapper.xml
    │           └── StudyLogMapper.xml
    └── test
        └── java/com/ilzu/studyloggingsystem
```



## 快速开始

### 1. 环境要求

- JDK 25
- Maven 3.6+
- MySQL 5.7+（建议 8.0）

### 2. 初始化数据库

创建数据库和表：

sql

```
CREATE DATABASE IF NOT EXISTS `study-logging-system`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `study-logging-system`;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `user_id`   INT          NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` VARCHAR(64)  NOT NULL                COMMENT '用户名',
  `user_psw`  VARCHAR(128) NOT NULL                COMMENT '密码',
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



### 3. 修改数据库配置

编辑 `src/main/resources/application.properties`，改成你自己的数据库账号密码：

properties

```
spring.datasource.url=jdbc:mysql://localhost:3306/study-logging-system
spring.datasource.username=root
spring.datasource.password=你的密码
```



### 4. 启动项目

bash

```
mvn spring-boot:run
```



启动成功后，服务默认运行在 `http://localhost:8080`。

## API 接口文档

统一返回格式：

json

```
{
  "code": 200,
  "message": "success",
  "data": null
}
```



`code == 200` 表示业务成功，其余为失败；错误信息在 `message` 中。

### 用户相关

| 方法 | 路径             | 参数                                 | 说明           |
| :--- | :--------------- | :----------------------------------- | :------------- |
| POST | `/register`      | query: `username`, `password`        | 用户注册       |
| POST | `/login`         | query: `username`, `password`        | 用户登录       |
| POST | `/resetPassword` | body: `{userId, username, password}` | 重置密码       |
| GET  | `/user/{id}`     | path: `id`                           | 按 ID 查询用户 |

### 学习日志相关

| 方法   | 路径                       | 参数                                  | 说明                 |
| :----- | :------------------------- | :------------------------------------ | :------------------- |
| GET    | `/studyLog/{userid}`       | path: `userid`                        | 查询某用户的日志列表 |
| POST   | `/studyLog`                | body: `{userId, studyLog, studyTime}` | 新增日志             |
| DELETE | `/studyLog/{id}`           | path: `id`                            | 删除日志             |
| PUT    | `/studyLog/Log`            | body: `{id, studyLog}`                | 修改日志内容         |
| PUT    | `/studyLog/Date`           | body: `{id, studyTime}`               | 修改日志日期         |
| PUT    | `/studyLog/LoggingAndDate` | body: `{id, studyLog, studyTime}`     | 同时修改内容与日期   |

> 说明：日志请求体（VO）字段为 `id / studyLog / studyTime`，响应体（实体）字段为 `logId / logging / date`，注意两者命名不一致。

### 调用示例

注册：

bash

```
curl -X POST "http://localhost:8080/register?username=zhangsan&password=123456"
```



登录：

bash

```
curl -X POST "http://localhost:8080/login?username=zhangsan&password=123456"
```



新增学习日志：

bash

```
curl -X POST "http://localhost:8080/studyLog" \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "studyLog": "背了 50 个单词", "studyTime": "2026-11-27"}'
```



查询学习日志：

bash

```
curl "http://localhost:8080/studyLog/1"
```



## 统一返回类 R

`R<T>` 用于统一接口返回，字段如下：

- `code`：业务状态码（`200` 成功；`101` 用户名已被使用；`301` 用户不存在；`302` 密码不匹配；`400` 参数错误）
- `message`：提示信息
- `data`：业务数据（可为空）

## 已知问题与待优化

- 密码目前为明文存储，建议接入加密（如 BCrypt）。
- 注册/登录接口使用 `@RequestParam`，与其余接口的 JSON body 风格不一致，建议统一。
- `GET /user/{id}` 返回的用户信息中包含密码字段，存在安全隐患。
- 部分参数校验（`@Valid`、`@NotBlank`）未真正生效。
- 全局异常处理捕获范围过宽（`Throwable`），且所有异常均返回 HTTP 200。

## 许可证

本项目仅用于学习。