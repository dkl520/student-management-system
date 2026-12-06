# 学生管理系统 / Student Management System

[中文](#中文说明) | [English](#english-documentation)

---

## 中文说明

### 项目简介
学生管理系统（Student Management System）是一个基于 **Spring Boot**、**Spring Data JPA** 和 **H2** 构建的现代化后端 RESTful API 服务。系统采用分层架构设计，集成了 **DTO（Data Transfer Object）** 模式，实现表现层与持久化实体的解耦，提供安全、高效、易扩展的学生信息管理能力。

### 核心特性
- **RESTful API 规范**：提供标准的 CRUD 接口，支持学生的创建、查询、更新与删除。
- **Student-Course 多对多关系**：学生可选多门课程，课程也可关联多名学生；关系默认为 `LAZY`，关系接口使用 `@EntityGraph` 按需加载，避免不必要的关联查询。
- **DTO 架构设计**：通过 `StudentDto` 与 `StudentMapper` 实现 API 交互契约与数据库实体解耦，避免批量赋值漏洞（Over-Posting）并提高扩展性。
- **Spring Data JPA 持久化**：依托 JpaRepository 实现高效的数据访问与自动表结构更新（Hibernate `ddl-auto=update`）。
- **完善的单元测试**：针对 Controller、Service、Mapper 均编写了自动化单元测试（基于 JUnit 5 与 Mockito）。

### 技术栈
- **核心框架**：Spring Boot
- **持久层**：Spring Data JPA (Hibernate)
- **数据库**：H2（文件模式）
- **代码简化**：Lombok
- **构建工具**：Maven (Java 17)
- **测试框架**：JUnit 5, Mockito, Spring Boot Test

### 项目结构
```text
src/main/java/org/project/student_management_system/
├── controller/       # 控制器层 (RESTful API 接口定义)
│   └── StudentController.java
├── service/          # 业务逻辑层
│   └── StudentService.java
├── repository/       # 数据访问层 (Spring Data JPA Repository)
│   └── StudentRepository.java
├── entity/           # 数据库持久化实体
│   └── Student.java
├── dto/              # 数据传输对象 (请求入参与响应出参)
│   └── StudentDto.java
├── mapper/           # Entity 与 DTO 相互转换映射器
│   └── StudentMapper.java
└── StudentManagementSystemApplication.java # 应用启动入口
```

### API 接口列表

基础路径：`/api/v1/students`

| 请求方法 | 路径 | 描述 | 请求体 | 响应状态码 |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/students/create` | 创建新学生信息 | `StudentDto` (JSON) | `201 Created` |
| `GET` | `/api/v1/students` | 获取所有学生列表 | 无 | `200 OK` |
| `GET` | `/api/v1/students/{id}` | 根据 ID 获取单个学生详情 | 无 | `200 OK` |
| `GET` | `/api/v1/students/query-examples/n-plus-one` | N+1 查询教学对照 | 无 | `200 OK` |
| `GET` | `/api/v1/students/query-examples/join-fetch` | 使用 JOIN FETCH 查询学生和课程 | 无 | `200 OK` |
| `GET` | `/api/v1/students/query-examples/entity-graph` | 使用 EntityGraph 预加载课程 | 无 | `200 OK` |
| `GET` | `/api/v1/students/query-examples/dto-projection` | 只返回学生和课程所需字段 | 无 | `200 OK` |
| `PUT` | `/api/v1/students/{id}` | 根据 ID 更新学生信息 | `StudentDto` (JSON) | `200 OK` |
| `DELETE` | `/api/v1/students/{id}` | 根据 ID 删除学生 | 无 | `204 No Content` |
| `GET` | `/api/v1/students/{id}/courses` | 查询学生选修的课程 | 无 | `200 OK` |
| `POST` | `/api/v1/students/{studentId}/courses/{courseId}` | 为学生选课（重复请求幂等） | 无 | `204 No Content` |
| `DELETE` | `/api/v1/students/{studentId}/courses/{courseId}` | 学生退课 | 无 | `204 No Content` |

课程接口基础路径：`/api/v1/courses`，支持 `POST`、`GET`、`GET /{id}`、`PUT /{id}`、`DELETE /{id}` 课程 CRUD；`GET /{id}/students` 查询课程学生名单。选课关联存储在 `student_courses` 连接表中。

查询优化示例：
- `GET /api/v1/students/query-examples/n-plus-one` 先查询学生，再逐个访问其懒加载课程集合，作为 **N+1 问题**的教学对照；这是刻意保留的低效示例，不建议用于生产查询。
- `GET /api/v1/students/query-examples/join-fetch` 使用 JPQL `LEFT JOIN FETCH` 在同一次查询加载学生和课程。
- `GET /api/v1/students/query-examples/entity-graph` 使用 `@EntityGraph` 声明需要预加载的 `courses` 关联。
- `GET /api/v1/courses/query-examples/batch-fetching` 遍历课程的懒加载学生集合；`Course.students` 使用 `@BatchSize(size = 20)`，Hibernate 将多个集合加载合并为批量查询。
- `GET /api/v1/students/query-examples/dto-projection` 使用 JPQL 构造 DTO，只选取学生和课程字段；每行代表一个学生-课程组合，没有课程的学生仍会返回，课程字段为 `null`。

以上接口均为读取示例，可通过 `spring.jpa.show-sql=true` 查看 SQL；N+1 示例会出现学生列表查询后按学生逐条查询课程，批量抓取则按批次查询关联集合。

查询、更新或删除不存在的学生时返回 `404 Not Found`，响应示例：
```json
{"status": 404, "message": "Student not found with ID: 42"}
```
学生列表为空时仍返回 `200 OK` 和空数组；无效 ID 或格式错误的 JSON 由框架返回 `400 Bad Request`。

#### 数据传输对象示例 (StudentDto JSON)
```json
{
  "id": 1,
  "firstName": "三",
  "lastName": "张",
  "email": "zhangsan@example.com",
  "major": "计算机科学与技术"
}
```

### 快速开始

#### 1. 环境准备
- Java 17+
- Maven 3.8+ (或使用项目内置的 `./mvnw`)

#### 2. 数据库配置
无需安装数据库服务。默认在当前工作目录的 `./data/student_db.mv.db` 创建 H2 数据库；可用环境变量 `H2_DB_PATH` 修改文件路径（不含 `.mv.db` 后缀），并通过 `H2_DB_USERNAME`、`H2_DB_PASSWORD` 设置凭据。已有 MySQL 数据不会自动迁移，需单独导出、转换并导入 H2，并验证数据和表结构。

#### 3. 构建与运行
```bash
# 编译并打包
./mvnw clean package

# 运行测试
./mvnw test

# 启动应用程序
./mvnw spring-boot:run
```

#### 4. Docker 和 ECS
先执行 `./mvnw clean package`，再构建镜像：`docker build -t student-management-system .`。容器默认将数据库保存在 `/app/data`，本地可用 `docker run -p 8080:8080 -v student-data:/app/data student-management-system` 运行。

ECS 容器可写层及任务临时存储会在任务停止或替换时丢失；镜像不保存运行时写入的数据。需要持久数据时，请为 `/app/data` 配置持久卷（例如 EFS，并确认权限和费用），并做好备份。嵌入式 H2 不是共享数据库服务：同一数据库文件只能由一个应用进程使用，不要让多个 ECS 任务同时访问同一个文件；多副本或高可用场景应使用外部数据库。不要将生产凭据写进镜像，使用 ECS Secrets 注入。

---

## English Documentation

### Introduction
**Student Management System** is a modern RESTful API backend service built with **Spring Boot**, **Spring Data JPA**, and **H2**. It adopts a layered architecture decoupled with the **DTO (Data Transfer Object)** pattern to ensure high security, maintainability, and scalability for managing student records.

### Key Features
- **RESTful API Standards**: Standard CRUD endpoints for creating, retrieving, updating, and deleting student records.
- **Student-Course Many-to-Many**: Students can enroll in multiple courses and courses can contain multiple students; associations use `LAZY` by default and relationship endpoints fetch them on demand with `@EntityGraph`.
- **DTO Pattern Architecture**: Decouples external API contracts from internal database entities via `StudentDto` and `StudentMapper`, preventing over-posting vulnerabilities and simplifying schema evolution.
- **Spring Data JPA**: Efficient persistence management with automatic table creation/updates using Hibernate (`ddl-auto=update`).
- **Comprehensive Unit Tests**: High test coverage across Controller, Service, and Mapper layers powered by JUnit 5 and Mockito.

### Tech Stack
- **Framework**: Spring Boot
- **Persistence**: Spring Data JPA (Hibernate)
- **Database**: H2 (file mode)
- **Boilerplate Reduction**: Project Lombok
- **Build Tool**: Maven (Java 17)
- **Testing**: JUnit 5, Mockito, Spring Boot Test

### Project Architecture
```text
src/main/java/org/project/student_management_system/
├── controller/       # Controller Layer (REST API Endpoints)
│   └── StudentController.java
├── service/          # Business Logic Layer
│   └── StudentService.java
├── repository/       # Data Access Layer (Spring Data JPA)
│   └── StudentRepository.java
├── entity/           # JPA Persistence Entities
│   └── Student.java
├── dto/              # Data Transfer Objects (Request/Response models)
│   └── StudentDto.java
├── mapper/           # Object mapping between Entity and DTO
│   └── StudentMapper.java
└── StudentManagementSystemApplication.java # Application Entry Point
```

### API Endpoints

Base URL: `/api/v1/students`

| Method | Endpoint | Description | Request Body | Response Status |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/students/create` | Create a new student | `StudentDto` (JSON) | `201 Created` |
| `GET` | `/api/v1/students` | Get all students | None | `200 OK` |
| `GET` | `/api/v1/students/{id}` | Get student by ID | None | `200 OK` |
| `GET` | `/api/v1/students/query-examples/n-plus-one` | N+1 query teaching example | None | `200 OK` |
| `GET` | `/api/v1/students/query-examples/join-fetch` | Load students and courses with JOIN FETCH | None | `200 OK` |
| `GET` | `/api/v1/students/query-examples/entity-graph` | Preload courses with EntityGraph | None | `200 OK` |
| `GET` | `/api/v1/students/query-examples/dto-projection` | Return only the required student/course fields | None | `200 OK` |
| `PUT` | `/api/v1/students/{id}` | Update student by ID | `StudentDto` (JSON) | `200 OK` |
| `DELETE` | `/api/v1/students/{id}` | Delete student by ID | None | `204 No Content` |
| `GET` | `/api/v1/students/{id}/courses` | Get a student's courses | None | `200 OK` |
| `POST` | `/api/v1/students/{studentId}/courses/{courseId}` | Enroll a student (idempotent) | None | `204 No Content` |
| `DELETE` | `/api/v1/students/{studentId}/courses/{courseId}` | Withdraw a student | None | `204 No Content` |

Course endpoints use `/api/v1/courses` and support `POST`, `GET`, `GET /{id}`, `PUT /{id}`, and `DELETE /{id}` for CRUD; `GET /{id}/students` returns a course roster. The join table is `student_courses`.

Query optimization examples:
- `GET /api/v1/students/query-examples/n-plus-one` loads students first and then touches each lazy course collection, intentionally demonstrating the **N+1 problem**; it is not intended for production use.
- `GET /api/v1/students/query-examples/join-fetch` uses JPQL `LEFT JOIN FETCH` to load students and courses in one query.
- `GET /api/v1/students/query-examples/entity-graph` declares the `courses` association for eager loading with `@EntityGraph`.
- `GET /api/v1/courses/query-examples/batch-fetching` accesses lazy student collections with `@BatchSize(size = 20)`, allowing Hibernate to load multiple collections in a batch.
- `GET /api/v1/students/query-examples/dto-projection` uses a JPQL DTO constructor projection to select only required student/course fields. Each row represents a student-course pair; students without courses are retained with `null` course fields.

These are read-only examples. Enable `spring.jpa.show-sql=true` to compare the SQL: the N+1 endpoint issues a course query per student, while batch fetching groups collection loads.

Reading, updating, or deleting a missing student returns `404 Not Found`, for example:
```json
{"status": 404, "message": "Student not found with ID: 42"}
```
An empty student list still returns `200 OK` with an empty array. Invalid IDs and malformed JSON return `400 Bad Request` from the framework.

#### Data Transfer Object Example (StudentDto JSON)
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "major": "Computer Science"
}
```

### Quick Start

#### 1. Prerequisites
- Java 17 or higher
- Maven 3.8+ (or use the included `./mvnw` wrapper)

#### 2. Database Setup
No database server is required. H2 creates `./data/student_db.mv.db` relative to the working directory. Set `H2_DB_PATH` to change the path (without the `.mv.db` suffix), and use `H2_DB_USERNAME` and `H2_DB_PASSWORD` for credentials. Existing MySQL data is not migrated automatically; export, transform and import it separately, then verify the data and schema.

#### 3. Build & Run
```bash
# Build the project
./mvnw clean package

# Run unit tests
./mvnw test

# Start the application
./mvnw spring-boot:run
```

#### 4. Docker and ECS
Run `./mvnw clean package`, then build with `docker build -t student-management-system .`. The database is stored in `/app/data` in the container; for local persistence use `docker run -p 8080:8080 -v student-data:/app/data student-management-system`.

The ECS container writable layer and task ephemeral storage are lost when a task stops or is replaced; the image does not retain runtime data. For persistence, mount durable storage at `/app/data` (such as EFS, accounting for permissions and cost) and maintain backups. Embedded H2 is not a shared database service: only one application process may access a database file; do not run multiple ECS tasks against the same file. Use an external database for multiple replicas or high availability. Inject production credentials using ECS Secrets rather than putting them in the image.
