java -version
java -version
# 高校行政事务中心管理系统 - 后端服务

基于 Spring Boot 3.2 + MyBatis-Plus 的后端服务。

## 技术栈

- **Spring Boot 3.2** - 核心框架
- **Spring Security** - 认证授权
- **MyBatis-Plus 3.5** - ORM框架
- **MySQL 8.0** - 数据库
- **Redis** - 缓存
- **JWT** - Token认证
- **Swagger/OpenAPI** - API文档

## 项目结构

```
server/
├── src/main/java/com/college/affairs/
│   ├── config/          # 配置类
│   ├── controller/      # 控制器
│   ├── service/         # 服务接口
│   │   └── impl/        # 服务实现
│   ├── mapper/          # MyBatis Mapper
│   ├── entity/          # 实体类
│   ├── dto/             # 数据传输对象
│   ├── vo/              # 视图对象
│   ├── common/          # 公共类
│   ├── security/        # 安全相关
│   └── util/            # 工具类
├── src/main/resources/
│   ├── application.yml  # 配置文件
│   └── db/
│       └── init.sql     # 数据库初始化脚本
└── pom.xml
```

## 快速开始

### 1. 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.9+

### 2. 数据库初始化

```bash
mysql -u root -p < src/main/resources/db/init.sql
```

### 3. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/affairshub?useUnicode=true&characterEncoding=utf8
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

### 4. 编译运行

```bash
cd server
mvn clean install
mvn spring-boot:run
```

### 5. 访问API文档

- Swagger UI: http://localhost:8080/api/swagger-ui.html
- API Docs: http://localhost:8080/api/v3/api-docs

## 演示账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 超级管理员 |
| zhang_admin | 123456 | 行政人员 |
| li_it | 123456 | IT运维 |
| wang_log | 123456 | 后勤人员 |
| chen_teacher | 123456 | 教师 |
| liu_student | 123456 | 学生 |

## API接口

### 认证模块 `/auth`
- POST `/auth/login` - 用户登录
- POST `/auth/logout` - 用户登出
- GET `/auth/userinfo` - 获取用户信息
- POST `/auth/change-password` - 修改密码

### 工单模块 `/work-order`
- POST `/work-order/create` - 创建工单
- GET `/work-order/my-list` - 我的工单列表
- GET `/work-order/{id}` - 工单详情
- PUT `/work-order/cancel` - 取消工单
- PUT `/work-order/review` - 评价工单

### 处理模块 `/handle`
- GET `/handle/pending` - 待办工单
- GET `/handle/handled` - 已办工单
- PUT `/handle/accept` - 受理工单
- PUT `/handle/reject` - 拒绝工单
- PUT `/handle/process` - 处理工单
- PUT `/handle/complete` - 完成工单
- PUT `/handle/transfer` - 转交工单

### 消息模块 `/message`
- GET `/message/list` - 消息列表
- GET `/message/unread-count` - 未读数
- PUT `/message/read/{id}` - 标记已读
- PUT `/message/read-all` - 全部已读

### 管理模块 `/admin`
- `/admin/user` - 用户管理
- `/admin/department` - 部门管理
- `/admin/role` - 角色管理
- `/admin/form-type` - 表单类型管理
- `/admin/work-order` - 工单管理
- `/admin/announcement` - 公告管理

## License

MIT
