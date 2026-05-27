# HW5 改动说明

## 1. pom.xml — JDBC → JPA
- `spring-boot-starter-data-jdbc` 替换为 `spring-boot-starter-data-jpa`
- 删除 `spring-boot-starter-data-jdbc-test`（不再需要）

## 2. application.properties — JPA 配置
- 删除 `spring.data.jdbc.repositories.enabled=true`
- 新增 JPA 配置：`ddl-auto=validate`、`show-sql=true`、Hibernate dialect

## 3. Entity 注解迁移（5 个文件）
所有 Entity（Book、User、CartItem、Order、OrderItem）：
- `org.springframework.data.annotation.Id` → `jakarta.persistence.Id`
- `org.springframework.data.relational.core.mapping.Table` → `jakarta.persistence.Table`
- 新增 `@Entity`、`@GeneratedValue(strategy = GenerationType.IDENTITY)`

## 4. 新建 dto 包（4 个文件）
- `BookDTO` — 书籍数据传输对象（含 Entity → DTO 转换方法）
- `UserDTO` — 用户数据传输对象（不含 password）
- `UserRegisterRequest` — 注册请求参数封装
- `UserLoginRequest` — 登录请求参数封装

## 5. Service 层 — DTO 转换
- `BookService` / `BookServiceImpl`：返回 `BookDTO` 替代 `Book`
- `UserService` / `UserServiceImpl`：接收 `UserRegisterRequest`，返回 `UserDTO`

## 6. Controller 层 — 使用 DTO
- `UserController`：register/login/me 使用 DTO
- `CartController`：Session 读取改为 `UserDTO`（修复类型转换错误）
- `OrderController`：Session 读取改为 `UserDTO`（修复类型转换错误）