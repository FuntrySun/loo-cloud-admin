# Loo-Cloud 项目架构总结

## 项目概述

Loo-Cloud是一个基于Spring Cloud、Spring Cloud Alibaba的企业级微服务后端项目，采用最新的技术栈（Spring Boot 3.2.5、Spring Cloud 2023.0.1、JDK 17+），具备完整的认证鉴权体系和网关功能。

## 技术栈

### 核心框架
- **Spring Boot**: 3.2.5
- **Spring Cloud**: 2023.0.1
- **Spring Cloud Alibaba**: 2023.0.1.0
- **JDK**: 17+

### 微服务组件
- **Nacos**: 2.3.0 (服务注册与配置中心)
- **Spring Cloud Gateway**: 4.1.x (API网关)
- **OpenFeign**: 4.1.x (服务间调用)
- **Sentinel**: 1.8.6 (流量控制、熔断降级)
- **Seata**: 2.0.0 (分布式事务)
- **Spring Cloud LoadBalancer**: 负载均衡

### 数据访问
- **MyBatis-Flex**: 1.9.3 (ORM框架)
- **MySQL**: 8.0+ (关系型数据库)
- **Redis**: 7.0+ (分布式缓存)

### 认证授权
- **Sa-Token**: 1.38.0 (轻量级认证授权框架)
- **BCrypt**: 密码加密

### Web容器
- **Undertow**: 高性能Web容器

### 其他组件
- **Lombok**: 简化Java代码
- **MapStruct**: 对象映射
- **Jackson**: JSON序列化
- **Validation**: 参数校验

## 项目结构

```
loo-cloud/
├── loo-dependencies/                 # 依赖管理BOM
├── loo-common/                       # 通用组件模块
│   ├── loo-common-core/             # 核心组件（统一响应、异常、常量）
│   ├── loo-common-web/              # Web组件（全局异常处理、密码加密）
│   ├── loo-common-mybatis/          # MyBatis配置
│   ├── loo-common-redis/            # Redis配置
│   ├── loo-common-satoken/          # Sa-Token配置
│   ├── loo-common-sentinel/         # Sentinel配置
│   ├── loo-common-seata/            # Seata配置
│   ├── loo-common-log/              # 日志配置
│   └── loo-common-swagger/          # Swagger配置
├── loo-api/                          # API接口模块
│   ├── loo-api-auth/                # 认证服务API
│   ├── loo-api-user/                # 用户服务API
│   └── loo-api-system/              # 系统服务API
└── loo-server/                       # 业务服务模块
    ├── loo-gateway/                 # 网关服务
    ├── loo-auth/                    # 认证服务
    │   ├── loo-auth-api/           # 认证API模块
    │   ├── loo-auth-biz/           # 认证业务模块
    │   └── loo-auth-start/         # 认证启动模块
    ├── loo-user/                    # 用户服务
    │   ├── loo-user-api/           # 用户API模块
    │   ├── loo-user-biz/           # 用户业务模块
    │   └── loo-user-start/         # 用户启动模块
    └── loo-system/                  # 系统服务
        ├── loo-system-api/         # 系统API模块
        ├── loo-system-biz/         # 系统业务模块
        └── loo-system-start/       # 系统启动模块
```

## 架构设计

### 1. 模块化设计

#### 1.1 公共模块（loo-common）
- **loo-common-core**: 核心基础组件
  - 统一响应封装（Result<T>）
  - 统一异常处理（BusinessException）
  - 统一错误码（ResultCode枚举）
  - 常量定义（SecurityConstants等）
  - 工具类（IpUtil等）

- **loo-common-web**: Web通用组件
  - 全局异常处理器（GlobalExceptionHandler）
  - 密码加密配置（BCryptPasswordEncoder）

- **loo-common-mybatis**: MyBatis-Flex配置
  - 自动填充配置
  - 分页插件
  - 审计字段处理

- **loo-common-redis**: Redis配置
  - RedisTemplate配置
  - 缓存工具类

- **loo-common-satoken**: Sa-Token配置
  - Token拦截器
  - 权限校验配置

#### 1.2 API模块（loo-api）
- 定义服务间调用接口（Feign Client）
- 定义DTO（Request、Response）
- 与业务实现解耦

#### 1.3 业务服务模块（loo-server）
每个业务服务采用三层架构：
- **xxx-api**: API接口定义
- **xxx-biz**: 业务逻辑实现（Entity、Mapper、Service、Controller）
- **xxx-start**: 启动模块（Application、配置文件）

### 2. 认证鉴权架构

#### 2.1 架构流程

```
客户端请求
    ↓
网关（loo-gateway）
    ↓
Sa-Token鉴权过滤器
    ├─ 登录接口 → 放行
    ├─ 登出接口 → 放行
    └─ 其他接口 → 校验Token
        ↓
    Token有效 → 转发到后端服务
    Token无效 → 返回401
        ↓
后端服务（loo-auth、loo-user等）
    ↓
业务处理
    ↓
返回响应
```

#### 2.2 认证服务（loo-auth-service）

**核心功能**：
- 用户登录：验证用户名密码，生成Token
- 用户登出：清除Token会话
- Token刷新：延长Token有效期
- Token验证：验证Token有效性

**关键组件**：
- `AuthService`: 认证业务逻辑
- `AuthController`: 认证接口
- `LoginLog`: 登录日志（审计追踪）

**技术实现**：
- 使用Sa-Token的`StpUtil.login(userId)`生成Token
- Token存储在Redis中
- 使用BCrypt加密密码
- 通过Feign调用用户服务获取用户信息
- 记录登录日志（成功/失败、IP地址）

#### 2.3 网关服务（loo-gateway）

**核心功能**：
- 路由转发：将请求路由到对应的后端服务
- 统一鉴权：所有请求统一在网关进行Token验证
- 日志记录：记录请求响应日志
- 链路追踪：生成和传递TraceId

**全局过滤器**：
1. **TraceIdFilter**（优先级最高）
   - 生成或获取TraceId
   - 传递到下游服务

2. **LogFilter**（优先级次高）
   - 记录请求信息（Method、Path、IP）
   - 记录响应信息（Status、Duration）

3. **AuthFilter**（Sa-Token鉴权）
   - 开放路径：`/api/auth/login`、`/api/auth/logout`
   - 其他路径：必须携带有效Token

**路由配置**：
```yaml
routes:
  - id: loo-auth-service
    uri: lb://loo-auth-service
    predicates:
      - Path=/api/auth/**
  
  - id: loo-user-service
    uri: lb://loo-user-service
    predicates:
      - Path=/api/user/**
```

### 3. 用户服务（loo-user-service）

**核心功能**：
- 用户CRUD操作
- 用户信息查询（根据ID、用户名）
- 用户状态管理（启用/禁用）
- 软删除机制

**关键组件**：
- `User`: 用户实体（包含审计字段）
- `UserMapper`: 数据访问接口
- `UserService`: 用户业务逻辑
- `UserController`: 用户接口
- `UserClient`: Feign客户端（供其他服务调用）

**数据库设计**：
```sql
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    real_name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    gender TINYINT,
    status TINYINT DEFAULT 1,
    remark VARCHAR(500),
    deleted TINYINT DEFAULT 0,
    create_user_id BIGINT,
    create_time DATETIME,
    update_user_id BIGINT,
    update_time DATETIME
);
```

## 核心特性

### 1. 统一响应格式

所有接口统一使用`Result<T>`封装响应：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {...},
  "traceId": "abc123",
  "timestamp": 1704038400000
}
```

### 2. 统一异常处理

通过`@RestControllerAdvice`全局捕获异常：
- `BusinessException`: 业务异常
- `MethodArgumentNotValidException`: 参数校验异常
- `Exception`: 系统异常

### 3. 统一错误码

使用枚举定义所有错误码：
- 2xx: 成功
- 4xx: 客户端错误
- 5xx: 服务端错误
- 6xx: 业务错误

### 4. 审计字段

所有实体表包含审计字段：
- `create_user_id`: 创建人ID
- `create_time`: 创建时间
- `update_user_id`: 修改人ID
- `update_time`: 修改时间
- `deleted`: 删除标志（软删除）

### 5. 软删除机制

删除操作不物理删除数据，而是设置`deleted=1`：
- 查询时自动过滤已删除数据
- 保留数据用于审计和恢复

### 6. 密码加密

使用BCrypt加密用户密码：
- 单向加密，无法解密
- 每次加密结果不同（自动加盐）
- 验证时使用`passwordEncoder.matches()`

### 7. Token机制

基于Sa-Token实现：
- Token存储在Redis中
- 默认有效期24小时
- 支持Token刷新
- 支持并发登录控制

### 8. 服务间调用

使用OpenFeign实现服务间调用：
- 声明式HTTP客户端
- 负载均衡
- 熔断降级（结合Sentinel）

## 服务端口分配

| 服务 | 端口 | 说明 |
|-----|------|------|
| loo-gateway | 8080 | 网关服务 |
| loo-user-service | 8081 | 用户服务 |
| loo-auth-service | 8082 | 认证服务 |
| loo-system-service | 8083 | 系统服务（预留） |
| Nacos | 8848 | 服务注册与配置中心 |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存 |

## 数据库设计

### 用户数据库（loo_user）
- `sys_user`: 用户表

### 认证数据库（loo_auth）
- `sys_login_log`: 登录日志表

## 部署架构

### 开发环境
```
单机部署：
- MySQL、Redis、Nacos在本地启动
- 各微服务在IDEA中启动调试
```

### 生产环境
```
集群部署：
- Nacos集群（3节点）
- MySQL主从复制
- Redis集群/哨兵
- 每个微服务多实例（至少2个）
- Nginx负载均衡
```

## 安全特性

1. **密码加密**: BCrypt单向加密
2. **Token机制**: 防止未授权访问
3. **统一鉴权**: 网关统一Token验证
4. **SQL注入防护**: MyBatis-Flex参数化查询
5. **XSS防护**: 输入验证和输出转义
6. **登录日志**: 记录登录行为用于审计
7. **软删除**: 数据逻辑删除，可恢复

## 性能优化

1. **连接池优化**: HikariCP高性能数据库连接池
2. **缓存机制**: Redis缓存热点数据
3. **异步处理**: 登录日志异步记录
4. **负载均衡**: 服务多实例+LoadBalancer
5. **Undertow容器**: 高性能Web容器

## 可扩展性

### 1. 新增服务
在`loo-server`目录下创建新服务，遵循三层架构：
- xxx-api: API定义
- xxx-biz: 业务实现
- xxx-start: 启动模块

### 2. 新增API
在对应服务的Controller中添加接口，自动注册到网关。

### 3. 新增路由
在网关配置文件中添加路由规则。

### 4. 新增过滤器
实现`GlobalFilter`接口，自动生效。

## 已实现功能

✅ 项目骨架搭建（30+个模块）
✅ 统一依赖管理（BOM）
✅ 公共组件（core、web、mybatis、redis、satoken等）
✅ 用户服务（完整CRUD）
✅ 认证服务（登录、登出、Token管理）
✅ 网关服务（路由、鉴权、日志、TraceId）
✅ 数据库初始化脚本
✅ 部署文档
✅ API测试文档

## 待实现功能

⏳ 权限管理（角色、权限、菜单）
⏳ 系统服务（字典、参数配置等）
⏳ Sentinel限流降级规则
⏳ Seata分布式事务
⏳ ELK日志系统集成
⏳ SkyWalking链路追踪
⏳ 单元测试和集成测试
⏳ 前端管理系统

## 快速开始

### 1. 环境准备
- 安装JDK 17+
- 安装Maven 3.8+
- 安装MySQL 8.0+
- 安装Redis 7.0+
- 安装Nacos 2.3.0+

### 2. 数据库初始化
```bash
mysql -u root -p < scripts/sql/loo_user.sql
mysql -u root -p < scripts/sql/loo_auth.sql
```

### 3. 启动中间件
```bash
# 启动Redis
redis-server

# 启动Nacos
cd nacos/bin
sh startup.sh -m standalone
```

### 4. 启动服务
```bash
# 编译项目
mvn clean install -DskipTests

# 启动用户服务
cd loo-server/loo-user/loo-user-start
mvn spring-boot:run

# 启动认证服务
cd loo-server/loo-auth/loo-auth-start
mvn spring-boot:run

# 启动网关服务
cd loo-server/loo-gateway
mvn spring-boot:run
```

### 5. 测试接口
```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 查询用户（需要Token）
curl -X GET http://localhost:8080/api/user/1 \
  -H "Authorization: Bearer {token}"
```

## 文档索引

- [README.md](../README.md): 项目介绍
- [DEPLOYMENT.md](DEPLOYMENT.md): 部署与测试指南
- [API_TEST.md](API_TEST.md): API测试用例集
- [ARCHITECTURE.md](ARCHITECTURE.md): 架构总结（本文档）

## 贡献指南

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

## 许可证

本项目采用 MIT 许可证。

## 联系方式

- 项目主页: https://github.com/xxx/loo-cloud
- 问题反馈: https://github.com/xxx/loo-cloud/issues

---

**Loo-Cloud** - 企业级微服务后端项目
