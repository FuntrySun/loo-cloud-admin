# 企业级微服务后端架构设计

## 1. 项目概述

### 1.1 项目定位
构建一个基于 Spring Cloud、Spring Cloud Alibaba 生态的企业级微服务后端平台，提供通用业务中台能力，包括认证中心、用户中心、系统管理等基础服务，支撑企业级应用快速开发。

### 1.2 核心技术栈

| 技术分类 | 技术选型 | 版本范围 | 用途说明 |
|---------|---------|---------|---------||
| 基础框架 | Spring Boot | 3.2.x | 微服务基础框架 |
| 微服务框架 | Spring Cloud | 2023.0.x | 微服务组件集成 |
| 阿里巴巴微服务 | Spring Cloud Alibaba | 2023.0.1.0 | Alibaba微服务套件 |
| JDK版本 | OpenJDK / Oracle JDK | 17+ | Java运行环境 |
| 注册与配置中心 | Nacos | 2.3.x | 服务注册发现、配置管理 |
| API网关 | Spring Cloud Gateway + Sentinel | 4.1.x + 1.8.x | 统一网关、流量控制 |
| 负载均衡 | Spring Cloud LoadBalancer | 4.1.x | 客户端负载均衡 |
| 服务调用 | OpenFeign | 4.1.x | 声明式HTTP客户端 |
| 流量控制 | Sentinel | 1.8.x | 熔断降级、限流 |
| 分布式事务 | Seata | 2.0.x | 分布式事务协调 |
| ORM框架 | MyBatis-Flex | 1.9.x | 灵活的MyBatis增强 |
| 权限认证 | Sa-Token | 1.38.x | 轻量级认证授权 |
| Web容器 | Undertow | - | 高性能非阻塞容器 |
| 开发脚手架 | continew-starter | 最新版 | 通用能力封装 |
| 数据库 | MySQL | 8.0+ | 主数据存储 |
| 缓存中间件 | Redis | 7.x | 分布式缓存、会话存储 |
| 消息队列 | RocketMQ | 5.x | 异步消息、事件驱动 |
| 链路追踪 | SkyWalking | 9.x | 分布式链路追踪 |
| 监控体系 | Prometheus + Grafana | - | 指标采集与可视化 |

### 1.3 设计原则
- **高内聚低耦合**: 服务按业务域划分，职责单一，通过定义良好的接口交互
- **依赖合理性**: 统一父POM管理版本，避免传递依赖冲突，最小化依赖范围
- **可扩展性**: 服务可独立水平扩展，模块化设计便于功能迭代
- **高可用性**: 完善的容错、降级、限流、熔断机制
- **安全性**: 统一认证授权、数据加密、接口鉴权、敏感信息脱敏

## 2. 架构设计

### 2.1 总体架构视图

```mermaid
graph TB
    Client[客户端/前端应用]
    
    subgraph 网关层
        Gateway[API Gateway<br/>Spring Cloud Gateway + Sentinel]
    end
    
    subgraph 基础设施服务
        Nacos[Nacos Server<br/>注册中心 + 配置中心]
        Seata[Seata Server<br/>分布式事务协调器]
        Sentinel_Dashboard[Sentinel Dashboard<br/>流控规则管理]
    end
    
    subgraph 核心业务服务层
        AuthService[认证中心服务<br/>loo-auth-service]
        UserService[用户中心服务<br/>loo-user-service]
        SystemService[系统管理服务<br/>loo-system-service]
    end
    
    subgraph 中间件层
        MySQL[(MySQL<br/>业务数据库)]
        Redis[(Redis<br/>缓存/会话)]
        RocketMQ[RocketMQ<br/>消息队列]
    end
    
    subgraph 可观测性
        SkyWalking[SkyWalking<br/>链路追踪]
        Prometheus[Prometheus + Grafana<br/>监控告警]
    end
    
    Client --> Gateway
    Gateway --> AuthService
    Gateway --> UserService
    Gateway --> SystemService
    
    Gateway -.注册与发现.-> Nacos
    AuthService -.注册与配置.-> Nacos
    UserService -.注册与配置.-> Nacos
    SystemService -.注册与配置.-> Nacos
    
    Gateway -.流量控制.-> Sentinel_Dashboard
    AuthService -.流量控制.-> Sentinel_Dashboard
    UserService -.流量控制.-> Sentinel_Dashboard
    SystemService -.流量控制.-> Sentinel_Dashboard
    
    AuthService -.分布式事务.-> Seata
    UserService -.分布式事务.-> Seata
    SystemService -.分布式事务.-> Seata
    
    AuthService --> MySQL
    UserService --> MySQL
    SystemService --> MySQL
    
    AuthService --> Redis
    UserService --> Redis
    SystemService --> Redis
    
    AuthService --> RocketMQ
    UserService --> RocketMQ
    SystemService --> RocketMQ
    
    Gateway -.链路上报.-> SkyWalking
    AuthService -.链路上报.-> SkyWalking
    UserService -.链路上报.-> SkyWalking
    SystemService -.链路上报.-> SkyWalking
    
    Gateway -.指标采集.-> Prometheus
    AuthService -.指标采集.-> Prometheus
    UserService -.指标采集.-> Prometheus
    SystemService -.指标采集.-> Prometheus
```

### 2.2 架构分层说明

| 层级 | 职责 | 组件 |
|-----|------|------|
| 接入层 | 统一流量入口、路由转发、协议转换、全局鉴权、限流熔断 | Spring Cloud Gateway + Sentinel |
| 服务层 | 业务逻辑实现、领域模型封装、服务间协作 | 各微服务模块 |
| 数据层 | 数据持久化、缓存管理、消息传递 | MySQL、Redis、RocketMQ |
| 基础设施层 | 服务治理、配置管理、事务协调 | Nacos、Seata、Sentinel |
| 可观测层 | 监控、链路追踪、日志聚合、告警 | SkyWalking、Prometheus、Grafana、ELK |

## 3. 项目结构设计

### 3.1 项目模块组织

```
loo-cloud/
├── loo-dependencies/                          # 统一依赖版本管理 BOM
├── loo-common/                                # 公共模块父目录
│   ├── loo-common-core/                       # 核心通用组件(工具类、常量、异常)
│   ├── loo-common-web/                        # Web通用组件(过滤器、拦截器、响应封装)
│   ├── loo-common-mybatis/                    # MyBatis-Flex通用配置与增强
│   ├── loo-common-redis/                      # Redis通用配置与工具
│   ├── loo-common-satoken/                    # Sa-Token通用配置
│   ├── loo-common-sentinel/                   # Sentinel通用配置
│   ├── loo-common-seata/                      # Seata通用配置
│   ├── loo-common-log/                        # 日志通用配置(链路ID、脱敏)
│   └── loo-common-swagger/                    # 接口文档聚合配置
├── loo-api/                                   # 服务接口定义父目录
│   ├── loo-api-auth/                          # 认证中心API接口与DTO
│   ├── loo-api-user/                          # 用户中心API接口与DTO
│   └── loo-api-system/                        # 系统管理API接口与DTO
├── loo-gateway/                               # API网关服务
├── loo-auth/                                  # 认证中心服务
│   ├── loo-auth-api/                          # 对外API模块
│   ├── loo-auth-biz/                          # 业务逻辑模块
│   └── loo-auth-start/                        # 启动模块
├── loo-user/                                  # 用户中心服务
│   ├── loo-user-api/                          # 对外API模块
│   ├── loo-user-biz/                          # 业务逻辑模块
│   └── loo-user-start/                        # 启动模块
├── loo-system/                                # 系统管理服务
│   ├── loo-system-api/                        # 对外API模块
│   ├── loo-system-biz/                        # 业务逻辑模块
│   └── loo-system-start/                      # 启动模块
├── docs/                                      # 项目文档
├── scripts/                                   # 部署脚本、SQL脚本
└── pom.xml                                    # 根POM
```

### 3.2 模块职责说明

| 模块 | 类型 | 职责 |
|-----|------|------|
| loo-dependencies | BOM | 统一管理所有第三方依赖版本，避免版本冲突 |
| loo-common-* | 基础组件 | 封装通用能力，各业务服务按需引用，减少重复代码 |
| loo-api-* | 接口定义 | 定义服务对外暴露的Feign接口、DTO、常量，供其他服务引用 |
| loo-gateway | 网关服务 | 统一流量入口、路由、鉴权、限流、日志记录 |
| loo-auth | 认证服务 | 用户登录、Token管理、SSO、OAuth2、权限验证 |
| loo-user | 用户服务 | 用户信息管理、用户档案、用户关系 |
| loo-system | 系统服务 | 组织架构、角色权限、菜单资源、字典配置、操作日志 |

### 3.3 单个微服务内部结构(以loo-user为例)

```
loo-user/
├── loo-user-api/                              # API接口模块
│   ├── src/main/java/
│   │   └── com/loo/user/api/
│   │       ├── client/                        # Feign客户端接口定义
│   │       ├── dto/                           # 数据传输对象
│   │       │   ├── request/                   # 请求DTO
│   │       │   └── response/                  # 响应DTO
│   │       ├── enums/                         # 枚举定义
│   │       └── constant/                      # 常量定义
│   └── pom.xml
├── loo-user-biz/                              # 业务逻辑模块
│   ├── src/main/java/
│   │   └── com/loo/user/biz/
│   │       ├── controller/                    # 控制器层(接收请求)
│   │       ├── service/                       # 服务层(业务逻辑)
│   │       │   ├── impl/                      # 服务实现
│   │       │   └── UserService.java           # 服务接口
│   │       ├── manager/                       # 通用业务处理层(可选,复杂业务编排)
│   │       ├── mapper/                        # 数据访问层(MyBatis-Flex)
│   │       ├── entity/                        # 实体类(对应数据库表)
│   │       ├── convert/                       # 对象转换器(MapStruct)
│   │       ├── listener/                      # 消息监听器
│   │       └── config/                        # 模块配置类
│   ├── src/main/resources/
│   │   └── mapper/                            # MyBatis XML(如需要)
│   └── pom.xml
└── loo-user-start/                            # 启动模块
    ├── src/main/java/
    │   └── com/loo/user/
    │       └── UserApplication.java           # 启动类
    ├── src/main/resources/
    │   ├── application.yml                    # 本地配置
    │   ├── bootstrap.yml                      # 引导配置(Nacos配置)
    │   └── logback-spring.xml                 # 日志配置
    └── pom.xml
```

### 3.4 分层架构说明

```mermaid
graph TB
    subgraph 单个微服务内部分层
        Controller[Controller层<br/>接口暴露、参数校验]
        Service[Service层<br/>业务逻辑、事务控制]
        Manager[Manager层<br/>通用业务处理、服务编排]
        Mapper[Mapper层<br/>数据访问]
        Entity[Entity层<br/>实体模型]
        
        Controller --> Service
        Service --> Manager
        Service --> Mapper
        Manager --> Mapper
        Mapper --> Entity
    end
    
    FeignClient[其他服务通过Feign调用] -.-> Controller
    Controller -.响应DTO.-> FeignClient
```

**分层职责**:
- **Controller层**: 接收HTTP请求，参数校验，调用Service层，封装响应
- **Service层**: 业务逻辑实现，事务管理，调用Mapper或Manager
- **Manager层**(可选): 复杂业务编排，多Mapper组合，通用业务处理，避免Service层过于臃肿
- **Mapper层**: 数据访问，执行数据库操作，使用MyBatis-Flex
- **Entity层**: 实体模型，对应数据库表结构

## 4. 核心服务设计

### 4.1 API网关服务(loo-gateway)

**职责**:
- 统一流量入口，路由转发到各微服务
- 全局身份认证与鉴权(集成Sa-Token)
- 接口级限流、熔断降级(集成Sentinel)
- 统一日志记录(请求日志、审计日志)
- 跨域处理、协议转换
- 灰度发布、流量染色

**关键功能模块**:

| 功能模块 | 实现方式 | 说明 |
|---------|---------|------|
| 动态路由 | Nacos配置中心 | 路由规则配置在Nacos，支持动态刷新 |
| 全局鉴权 | GlobalFilter + Sa-Token | 验证Token有效性，白名单配置 |
| 限流控制 | Sentinel Gateway适配器 | 基于QPS、并发数限流 |
| 日志记录 | WebFilter | 记录请求响应日志，生成TraceId |
| 异常处理 | 全局异常处理器 | 统一异常响应格式 |
| 跨域处理 | CorsWebFilter | 配置允许的域名、方法、头部 |

**路由配置示例**(存储在Nacos):

| 路由ID | 路径规则 | 目标服务 | 是否鉴权 |
|-------|---------|---------|---------|
| auth-route | /api/auth/** | loo-auth-service | 部分接口免鉴权 |
| user-route | /api/user/** | loo-user-service | 全部鉴权 |
| system-route | /api/system/** | loo-system-service | 全部鉴权 |

### 4.2 认证中心服务(loo-auth)

**职责**:
- 用户登录认证(账号密码、手机号、第三方登录)
- Token生成、刷新、注销
- 单点登录(SSO)支持
- OAuth2授权服务
- 权限验证接口(提供给网关调用)
- 登录日志记录

**核心数据模型**:

| 实体 | 主要字段 | 说明 |
|-----|---------|------|
| 用户凭证 | 用户ID、登录方式、凭证(密码/手机号) | 存储多种登录凭证 |
| Token会话 | Token、用户ID、过期时间、设备信息 | 会话管理，支持多端登录控制 |
| 登录日志 | 用户ID、登录时间、IP、设备、结果 | 审计追踪 |

**关键流程**:

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant Gateway as API网关
    participant Auth as 认证中心
    participant Redis as Redis
    participant User as 用户中心
    
    Client->>Gateway: 登录请求(用户名+密码)
    Gateway->>Auth: 转发登录请求
    Auth->>User: 通过Feign查询用户信息
    User-->>Auth: 返回用户信息
    Auth->>Auth: 验证密码、检查用户状态
    Auth->>Redis: 生成Token并缓存会话
    Auth->>Auth: 记录登录日志
    Auth-->>Gateway: 返回Token和用户基本信息
    Gateway-->>Client: 返回登录成功响应
    
    Note over Client,Redis: 后续请求携带Token
    
    Client->>Gateway: 业务请求(Header携带Token)
    Gateway->>Redis: 验证Token有效性
    Redis-->>Gateway: 返回会话信息
    Gateway->>User: 转发到目标服务
    User-->>Gateway: 返回业务数据
    Gateway-->>Client: 返回响应
```

**接口清单**:

| 接口路径 | 方法 | 功能 | 是否鉴权 |
|---------|-----|------|---------|
| /api/auth/login | POST | 用户登录 | 否 |
| /api/auth/logout | POST | 用户登出 | 是 |
| /api/auth/refresh | POST | 刷新Token | 是 |
| /api/auth/verify | POST | 验证Token(内部调用) | 否 |
| /api/auth/captcha | GET | 获取验证码 | 否 |

### 4.3 用户中心服务(loo-user)

**职责**:
- 用户基本信息管理(CRUD)
- 用户档案管理(扩展信息)
- 用户状态管理(启用、禁用、锁定)
- 用户查询服务(提供给其他服务调用)
- 用户导入导出
- 用户标签管理

**核心数据模型**:

| 实体 | 主要字段 | 说明 |
|-----|---------|------|
| 用户基础信息 | 用户ID、用户名、昵称、手机号、邮箱、状态、创建时间 | 核心用户信息 |
| 用户档案 | 用户ID、真实姓名、身份证号、性别、生日、地址 | 扩展信息，按需加载 |
| 用户标签关联 | 用户ID、标签ID | 用户分组标签 |

**关键功能**:

| 功能 | 说明 | 实现要点 |
|-----|------|---------|
| 用户信息管理 | 增删改查用户信息 | 敏感信息脱敏、数据校验 |
| 用户状态管理 | 启用、禁用、锁定用户 | 状态变更需发送事件通知认证中心 |
| 批量导入 | Excel导入用户 | 异步处理、数据校验、结果通知 |
| 用户查询接口 | 提供Feign接口供其他服务调用 | 缓存热点数据、防止缓存穿透 |

**对外Feign接口**(loo-user-api):

| 接口方法 | 功能 | 调用方 |
|---------|------|--------|
| getUserById | 根据ID查询用户 | 认证中心、系统服务 |
| getUserByUsername | 根据用户名查询用户 | 认证中心 |
| batchGetUsers | 批量查询用户 | 系统服务 |
| updateUserStatus | 更新用户状态 | 系统服务 |

### 4.4 系统管理服务(loo-system)

**职责**:
- 组织架构管理(部门、岗位)
- 角色权限管理(角色、菜单、资源、权限分配)
- 菜单资源管理(菜单树、按钮权限)
- 数据字典管理
- 系统参数配置
- 操作日志管理
- 定时任务管理

**核心数据模型**:

| 实体 | 主要字段 | 说明 |
|-----|---------|------|
| 部门 | 部门ID、部门名称、父部门ID、排序、状态 | 树形结构 |
| 角色 | 角色ID、角色名称、角色编码、数据权限范围 | RBAC模型 |
| 菜单资源 | 菜单ID、菜单名称、父菜单ID、类型、权限标识、路由 | 树形结构，类型分菜单/按钮 |
| 用户角色关联 | 用户ID、角色ID | 多对多关联 |
| 角色菜单关联 | 角色ID、菜单ID | 多对多关联 |
| 数据字典 | 字典类型、字典键、字典值、排序 | 系统配置项 |
| 操作日志 | 操作人、操作时间、操作模块、操作类型、IP、请求参数、响应结果 | 审计日志 |

**权限模型设计**(RBAC):

```mermaid
graph LR
    User[用户] -->|n:n| Role[角色]
    Role -->|n:n| Menu[菜单资源]
    User -->|1:n| Dept[部门]
    Role -->|1:1| DataScope[数据权限范围]
    
    DataScope -.定义.-> Rule1[全部数据]
    DataScope -.定义.-> Rule2[本部门数据]
    DataScope -.定义.-> Rule3[本部门及下级数据]
    DataScope -.定义.-> Rule4[仅本人数据]
    DataScope -.定义.-> Rule5[自定义部门数据]
```

**权限验证流程**:

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant Gateway as API网关
    participant System as 系统服务
    participant Redis as Redis缓存
    
    Client->>Gateway: 请求(携带Token)
    Gateway->>Gateway: 从Token获取用户ID
    Gateway->>Redis: 查询用户权限缓存
    
    alt 缓存命中
        Redis-->>Gateway: 返回权限列表
    else 缓存未命中
        Gateway->>System: 通过Feign查询用户权限
        System->>System: 查询用户角色、角色菜单
        System-->>Gateway: 返回权限列表
        Gateway->>Redis: 缓存权限数据(30分钟)
    end
    
    Gateway->>Gateway: 验证是否有接口权限
    
    alt 有权限
        Gateway->>System: 转发请求
        System-->>Gateway: 返回业务数据
        Gateway-->>Client: 返回响应
    else 无权限
        Gateway-->>Client: 返回403无权限
    end
```

## 5. 依赖管理设计

### 5.1 依赖管理原则

| 原则 | 说明 |
|-----|------|
| 统一版本管理 | 通过loo-dependencies BOM统一管理所有依赖版本 |
| 版本兼容性 | 确保Spring Cloud、Spring Cloud Alibaba、Spring Boot版本匹配 |
| 最小依赖范围 | 公共模块只提供编译时依赖，不传递运行时依赖 |
| 依赖隔离 | 各服务只引入必需的依赖，避免依赖污染 |
| 依赖排除 | 明确排除冲突的传递依赖 |

### 5.2 版本兼容矩阵

| 组件 | 版本 | 说明 |
|-----|------|------|
| JDK | 17+ | Java开发工具包(推荐JDK 17或21 LTS) |
| Spring Boot | 3.2.x (推荐3.2.5+) | 基础框架 |
| Spring Cloud | 2023.0.x (推荐2023.0.1+) | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.1.0 | 与Spring Cloud 2023.0.x版本对应 |
| Nacos Client | 2.3.x | 与Nacos Server 2.3.x兼容 |
| Sentinel | 1.8.6+ | 流量控制 |
| Seata | 2.0.0 | 分布式事务(支持Spring Boot 3.x) |
| MyBatis-Flex | 1.9.x | ORM框架(支持Spring Boot 3.x) |
| Sa-Token | 1.38.0 | 权限认证(支持Spring Boot 3.x) |
| continew-starter | 2.x+ | 根据实际版本调整(确保支持Spring Boot 3.2) |
| HikariCP | 5.1.0 | 数据库连接池(Spring Boot默认) |
| Undertow | 2.3.x | Web容器(Spring Boot自带) |
| Jakarta EE | 10+ | Jakarta命名空间(替代javax) |

### 5.3 loo-dependencies BOM结构

**职责**: 统一管理所有第三方依赖和内部模块版本

**管理范围**:
- Spring全家桶版本
- 中间件客户端版本(Nacos、Sentinel、Seata、RocketMQ)
- 工具库版本(Hutool、Guava、MapStruct、Lombok)
- 内部公共模块版本

**使用方式**: 各模块pom.xml继承或引入loo-dependencies，无需指定版本号

### 5.4 公共模块依赖设计

| 公共模块 | 核心依赖 | 作用域 | 说明 |
|---------|---------|--------|------|
| loo-common-core | Hutool、Jackson、Validation | provided | 核心工具类，不传递依赖 |
| loo-common-web | Spring Web、Servlet API | provided | Web通用能力 |
| loo-common-mybatis | MyBatis-Flex、HikariCP | compile | 数据库配置 |
| loo-common-redis | Spring Data Redis、Redisson | compile | Redis配置 |
| loo-common-satoken | Sa-Token、Sa-Token整合包 | compile | 认证配置 |
| loo-common-sentinel | Sentinel、Sentinel整合包 | compile | 流控配置 |
| loo-common-seata | Seata、Seata整合包 | compile | 分布式事务配置 |
| loo-common-log | Logback、Logstash Encoder | compile | 日志配置 |

### 5.5 业务服务依赖结构(以loo-user为例)

**loo-user-api依赖**:
- loo-common-core (仅DTO、枚举定义需要)
- Spring Cloud OpenFeign (Feign接口定义)
- Validation API (参数校验注解)

**loo-user-biz依赖**:
- loo-user-api
- loo-common-web
- loo-common-mybatis
- loo-common-redis
- loo-common-satoken
- loo-common-sentinel
- loo-common-log
- 其他服务的API模块(如需调用)

**loo-user-start依赖**:
- loo-user-biz
- Spring Boot Starter Undertow
- Spring Cloud Nacos Discovery
- Spring Cloud Nacos Config
- Spring Cloud LoadBalancer
- SkyWalking Agent(运行时)

## 6. 配置管理设计

### 6.1 配置分层策略

| 配置层级 | 配置位置 | 内容 | 优先级 |
|---------|---------|------|--------|
| 默认配置 | bootstrap.yml(本地) | Nacos连接信息、服务名称、环境标识 | 低 |
| 共享配置 | Nacos共享配置 | 通用配置(数据库连接池、Redis、RocketMQ) | 中 |
| 服务配置 | Nacos服务配置 | 服务特有配置(数据库地址、业务参数) | 高 |
| 环境配置 | Nacos环境配置 | 环境相关配置(dev/test/prod) | 最高 |

### 6.2 Nacos配置中心配置清单

**命名规则**: `${服务名}-${环境}.${配置格式}`

| 配置文件 | 类型 | 内容 | 适用服务 |
|---------|-----|------|---------|
| application-common.yml | 共享配置 | 通用组件配置(日志、Jackson、Sentinel) | 全部服务 |
| mysql-common.yml | 共享配置 | MySQL连接池通用配置 | 需要MySQL的服务 |
| redis-common.yml | 共享配置 | Redis通用配置 | 需要Redis的服务 |
| rocketmq-common.yml | 共享配置 | RocketMQ通用配置 | 需要MQ的服务 |
| loo-gateway-dev.yml | 服务配置 | 网关路由、限流规则 | loo-gateway |
| loo-auth-dev.yml | 服务配置 | 认证服务配置(数据库、Redis、Sa-Token) | loo-auth |
| loo-user-dev.yml | 服务配置 | 用户服务配置(数据库、Redis、业务参数) | loo-user |
| loo-system-dev.yml | 服务配置 | 系统服务配置(数据库、Redis、业务参数) | loo-system |

### 6.3 配置内容分类

**共享配置示例**(application-common.yml):
- 日志级别与格式
- Jackson序列化配置
- Sentinel限流降级默认规则
- SkyWalking链路追踪配置
- Actuator监控端点配置

**服务配置示例**(loo-user-dev.yml):
- 数据源配置(URL、用户名、密码)
- MyBatis-Flex配置(驼峰转换、逻辑删除)
- Redis配置(地址、密码、数据库索引)
- 业务参数(用户默认头像、密码加密盐值)
- Feign客户端配置(超时时间、重试策略)

### 6.4 配置动态刷新

| 配置项 | 是否支持动态刷新 | 实现方式 |
|-------|----------------|---------|
| 日志级别 | 是 | Nacos监听 + Logback动态调整 |
| 业务参数 | 是 | @RefreshScope注解 |
| 限流规则 | 是 | Sentinel Dashboard推送 |
| 网关路由 | 是 | Gateway动态路由配置 |
| 数据源配置 | 否 | 需要重启服务 |
| Feign超时 | 是 | @RefreshScope注解 |

## 7. 数据管理设计

### 7.1 数据库设计原则

| 原则 | 说明 |
|-----|------|
| 服务独立数据库 | 每个微服务使用独立数据库，物理隔离 |
| 数据自治 | 服务只能访问自己的数据库，禁止跨库查询 |
| 数据冗余 | 允许适度冗余，提升查询性能，通过事件同步数据 |
| 分库分表 | 单表数据量超过500万时考虑分表 |
| 软删除 | 重要数据采用软删除(逻辑删除) |

### 7.2 数据库分配

| 服务 | 数据库名 | 主要表 |
|-----|---------|--------|
| loo-auth | loo_auth | 登录日志、Token会话 |
| loo-user | loo_user | 用户基础信息、用户档案、用户标签 |
| loo-system | loo_system | 部门、角色、菜单、用户角色关联、角色菜单关联、数据字典、操作日志 |

### 7.3 跨服务数据访问策略

| 场景 | 解决方案 | 说明 |
|-----|---------|------|
| 实时查询其他服务数据 | Feign同步调用 | 适合强一致性要求 |
| 高频查询热点数据 | 本地冗余 + 事件同步 | 用户基本信息冗余到业务表 |
| 批量数据聚合查询 | CQRS模式 | 构建独立查询模型(读写分离) |
| 报表统计 | 数据仓库 | 通过数据同步到大数据平台 |

### 7.4 缓存设计

**缓存分层**:

| 缓存层级 | 技术选型 | 用途 | 过期策略 |
|---------|---------|------|---------|
| 本地缓存 | Caffeine | 热点数据(字典、配置) | 5分钟过期 + 事件失效 |
| 分布式缓存 | Redis | 用户会话、用户信息、权限数据 | 30分钟~2小时 |
| 多级缓存 | Caffeine + Redis | 高频查询数据 | L1: 5分钟, L2: 30分钟 |

**缓存Key设计规范**:
```
{项目前缀}:{服务名}:{业务模块}:{数据类型}:{唯一标识}
示例: loo:user:info:id:123456
```

**缓存更新策略**:

| 场景 | 策略 | 说明 |
|-----|------|------|
| 用户信息修改 | Cache Aside | 先更新数据库，再删除缓存 |
| 字典数据修改 | 事件通知 | 发送MQ消息，各服务监听后刷新本地缓存 |
| 权限数据修改 | 主动失效 | 修改后通过Feign调用网关清除权限缓存 |

### 7.5 分布式事务设计

**Seata事务模式选择**:

| 事务场景 | 事务模式 | 说明 |
|---------|---------|------|
| 核心业务(如订单、支付) | AT模式 | 自动补偿，对业务代码侵入小 |
| 高性能场景 | TCC模式 | 手动实现Try-Confirm-Cancel |
| 最终一致性场景 | SAGA模式 | 长流程事务，状态机编排 |
| 非关键业务 | 本地消息表 + MQ | 通过RocketMQ事务消息实现 |

**分布式事务使用原则**:
- 优先考虑避免分布式事务(业务设计、数据冗余)
- 能用最终一致性就不用强一致性
- AT模式适合读多写少场景
- TCC模式适合对性能要求高的场景

## 8. 服务通信设计

### 8.1 服务间调用方式

| 调用方式 | 适用场景 | 技术选型 |
|---------|---------|---------|
| 同步调用 | 强一致性要求、实时响应 | OpenFeign + LoadBalancer |
| 异步调用 | 最终一致性、解耦、削峰 | RocketMQ |
| 事件驱动 | 数据变更通知、业务流程编排 | RocketMQ + EventBus |

### 8.2 Feign调用设计

**Feign接口定义规范**(loo-api模块):
- 接口定义在API模块的client包
- 使用@FeignClient注解，指定服务名
- 定义统一的Fallback降级处理
- 入参出参使用DTO对象，不直接暴露实体

**Feign配置**:

| 配置项 | 推荐值 | 说明 |
|-------|--------|------|
| 连接超时 | 3秒 | 建立连接的超时时间 |
| 读取超时 | 10秒 | 等待响应的超时时间 |
| 重试策略 | 不重试或重试1次(仅GET) | 避免重复提交 |
| 日志级别 | BASIC(生产) / FULL(开发) | 记录请求响应摘要 |
| 编解码器 | Jackson | 统一使用Jackson |

**Feign降级策略**:
- 定义FallbackFactory，捕获异常信息
- 降级时返回友好错误信息，不暴露内部异常
- 关键业务不降级，直接抛异常让调用方感知

### 8.3 消息队列设计

**RocketMQ Topic设计**:

| Topic | 用途 | 生产者 | 消费者 |
|-------|------|--------|--------|
| USER_INFO_CHANGE | 用户信息变更通知 | loo-user | loo-auth、loo-system |
| USER_STATUS_CHANGE | 用户状态变更通知 | loo-user | loo-auth(清除会话) |
| ROLE_PERMISSION_CHANGE | 角色权限变更通知 | loo-system | loo-gateway(清除权限缓存) |
| OPERATION_LOG | 操作日志异步记录 | 各服务 | loo-system |

**消息发送策略**:

| 场景 | 消息类型 | 说明 |
|-----|---------|------|
| 关键业务(如支付) | 事务消息 | 保证本地事务与消息发送一致性 |
| 普通通知 | 普通消息 | 异步发送，业务解耦 |
| 定时任务 | 延迟消息 | 延迟执行业务逻辑 |
| 顺序处理 | 顺序消息 | 同一用户的操作保证顺序 |

**消息消费策略**:
- 幂等性处理: 通过消息ID去重，防止重复消费
- 异常重试: 消费失败自动重试，最多3次
- 死信队列: 重试失败进入死信队列，人工介入

## 9. 安全设计

### 9.1 认证授权架构

**Sa-Token认证流程**:

```mermaid
sequenceDiagram
    participant User as 用户
    participant Gateway as 网关
    participant Auth as 认证中心
    participant Redis as Redis
    participant Service as 业务服务
    
    User->>Gateway: 登录请求
    Gateway->>Auth: 转发登录
    Auth->>Auth: 验证凭证
    Auth->>Redis: 存储Token会话
    Auth-->>User: 返回Token
    
    User->>Gateway: 业务请求(携带Token)
    Gateway->>Redis: 验证Token
    Redis-->>Gateway: Token有效
    Gateway->>Gateway: 解析用户身份
    Gateway->>Service: 转发请求(携带用户ID)
    Service->>Service: 执行业务逻辑
    Service-->>User: 返回结果
```

**权限验证层级**:
1. **网关层**: 验证Token有效性，粗粒度接口权限(哪些角色可访问)
2. **服务层**: 细粒度权限验证(按钮权限、数据权限)
3. **数据层**: 数据权限过滤(通过拦截器自动拼接SQL条件)

### 9.2 数据权限设计

**数据权限范围**:

| 权限范围 | 说明 | SQL过滤条件示例 |
|---------|------|----------------|
| 全部数据 | 不限制 | 无额外条件 |
| 本部门数据 | 仅查看本部门数据 | dept_id = 当前用户部门ID |
| 本部门及下级 | 查看本部门及下级部门数据 | dept_id IN (部门及下级ID列表) |
| 仅本人数据 | 只能查看自己创建的数据 | create_by = 当前用户ID |
| 自定义部门 | 指定可查看的部门 | dept_id IN (自定义部门ID列表) |

**实现方式**:
- 通过MyBatis拦截器自动拼接数据权限SQL
- 从当前登录用户上下文获取部门信息和权限范围
- 支持注解标记是否启用数据权限过滤

### 9.3 敏感数据保护

| 数据类型 | 保护措施 | 说明 |
|---------|---------|------|
| 密码 | BCrypt加密 | 单向加密，不可逆 |
| 手机号 | 脱敏展示 | 中间4位替换为* |
| 身份证号 | 脱敏展示 | 中间10位替换为* |
| 敏感配置(数据库密码) | Nacos加密存储 | 使用Nacos加密插件 |
| 接口响应敏感字段 | Jackson脱敏 | 自定义序列化器 |
| 日志敏感信息 | 脱敏打印 | 日志拦截器处理 |

### 9.4 接口安全

| 安全措施 | 实现方式 | 说明 |
|---------|---------|------|
| HTTPS | 生产环境强制HTTPS | 传输加密 |
| 防重放攻击 | 时间戳 + Nonce | 请求5分钟内有效 |
| 防刷接口 | Sentinel限流 | IP级别、用户级别限流 |
| 参数校验 | Validation注解 + 全局异常处理 | 防止非法参数 |
| SQL注入防护 | MyBatis参数化查询 | 禁止拼接SQL |
| XSS防护 | XSS过滤器 | 过滤HTML标签 |
| CSRF防护 | Token验证 | 前后端分离场景使用Token |

## 10. 可观测性设计

### 10.1 日志体系

**日志分类**:

| 日志类型 | 记录内容 | 存储位置 |
|---------|---------|---------|
| 业务日志 | 关键业务操作、状态变更 | 文件 + ELK |
| 访问日志 | HTTP请求响应、耗时、状态码 | 文件 + ELK |
| 错误日志 | 异常堆栈、错误上下文 | 文件 + ELK + 告警 |
| 操作日志 | 用户操作审计(增删改) | 数据库 + ELK |
| 慢查询日志 | SQL执行时间超过阈值 | 文件 + 监控平台 |

**日志规范**:
- 统一日志格式(时间、TraceId、服务名、日志级别、内容)
- TraceId贯穿整个调用链(通过SkyWalking或自定义Filter生成)
- 生产环境日志级别: INFO
- 敏感信息脱敏后打印
- 异常日志包含完整堆栈和业务上下文

### 10.2 链路追踪

**SkyWalking集成**:
- 通过Java Agent非侵入式接入
- 自动采集HTTP、RPC、数据库、缓存调用链路
- 支持自定义埋点(关键业务节点)
- 链路数据存储在Elasticsearch

**链路追踪指标**:
- 接口调用拓扑图
- 接口响应时间分布
- 慢请求追踪(P99、P95)
- 异常请求追踪

### 10.3 监控体系

**监控维度**:

| 监控维度 | 监控指标 | 采集方式 | 告警阈值 |
|---------|---------|---------|---------|
| 应用监控 | JVM内存、GC、线程数 | Micrometer + Prometheus | 内存使用率>80% |
| 接口监控 | QPS、响应时间、错误率 | Spring Boot Actuator | 错误率>5% |
| 数据库监控 | 连接池、慢SQL、死锁 | HikariCP监控 + 慢SQL日志 | 慢SQL>1秒 |
| 缓存监控 | 命中率、连接数 | Redis Exporter | 命中率<70% |
| 中间件监控 | MQ堆积、消费延迟 | RocketMQ Exporter | 堆积>1000 |
| 服务健康 | 健康检查、存活检查 | Actuator Health | 服务不可用 |

**Prometheus + Grafana**:
- Prometheus采集各服务指标(通过/actuator/prometheus端点)
- Grafana可视化展示监控面板
- AlertManager配置告警规则，发送钉钉/邮件通知

### 10.4 健康检查

**健康检查端点**(Spring Boot Actuator):

| 端点 | 用途 | 检查内容 |
|-----|------|---------|
| /actuator/health | 健康检查 | 数据库、Redis、MQ连接状态 |
| /actuator/info | 服务信息 | 版本号、构建时间 |
| /actuator/metrics | 指标查询 | JVM、HTTP、数据库指标 |
| /actuator/prometheus | Prometheus采集 | 所有监控指标 |

**自定义健康指标**:
- 数据库连接池健康状态
- Redis连接健康状态
- 依赖的上游服务健康状态(通过Feign调用检测)

## 11. 部署设计

### 11.1 部署架构

```mermaid
graph TB
    subgraph 负载均衡层
        Nginx[Nginx<br/>负载均衡]
    end
    
    subgraph 服务集群
        Gateway1[Gateway实例1]
        Gateway2[Gateway实例2]
        Auth1[Auth实例1]
        Auth2[Auth实例2]
        User1[User实例1]
        User2[User实例2]
        System1[System实例1]
        System2[System实例2]
    end
    
    subgraph 基础设施
        Nacos_Cluster[Nacos集群<br/>3节点]
        Seata_Cluster[Seata Server<br/>HA模式]
        Sentinel_Dashboard[Sentinel控制台]
    end
    
    subgraph 数据层
        MySQL_Master[(MySQL主)]
        MySQL_Slave[(MySQL从)]
        Redis_Cluster[Redis集群]
        RocketMQ_Cluster[RocketMQ集群]
    end
    
    Nginx --> Gateway1
    Nginx --> Gateway2
    
    Gateway1 --> Auth1
    Gateway1 --> Auth2
    Gateway1 --> User1
    Gateway1 --> User2
    Gateway1 --> System1
    Gateway1 --> System2
    
    Gateway2 --> Auth1
    Gateway2 --> Auth2
    Gateway2 --> User1
    Gateway2 --> User2
    Gateway2 --> System1
    Gateway2 --> System2
    
    Auth1 --> Nacos_Cluster
    Auth2 --> Nacos_Cluster
    User1 --> Nacos_Cluster
    User2 --> Nacos_Cluster
    System1 --> Nacos_Cluster
    System2 --> Nacos_Cluster
    
    Auth1 --> MySQL_Master
    Auth2 --> MySQL_Master
    User1 --> MySQL_Master
    User2 --> MySQL_Master
    System1 --> MySQL_Master
    System2 --> MySQL_Master
    
    MySQL_Master -.主从复制.-> MySQL_Slave
    
    Auth1 --> Redis_Cluster
    User1 --> Redis_Cluster
    System1 --> Redis_Cluster
```

### 11.2 部署模式

| 环境 | 部署方式 | 说明 |
|-----|---------|------|
| 开发环境 | 本地启动 / Docker Compose | 单实例，快速启动 |
| 测试环境 | Docker Compose / K8s | 单实例或双实例 |
| 生产环境 | Kubernetes | 多实例，高可用部署 |

### 11.3 容器化配置

**Docker镜像构建**:
- 基础镜像: Eclipse Temurin 17 Alpine 或 Oracle OpenJDK 17+ Alpine
- 多阶段构建: Maven构建 + 精简运行镜像
- 镜像大小优化: 仅包含必要的JRE和应用JAR
- 健康检查: Dockerfile中配置健康检查命令
- JVM优化: 针对容器环境配置JVM参数(UseContainerSupport)

**环境变量配置**:
- 通过环境变量覆盖Nacos配置地址
- 通过环境变量指定激活的环境(dev/test/prod)
- JVM参数通过环境变量配置(堆内存、GC策略)

### 11.4 服务实例规划(生产环境)

| 服务 | 实例数 | CPU | 内存 | 说明 |
|-----|-------|-----|------|------|
| loo-gateway | 3 | 2核 | 2G | 流量入口，需要高可用 |
| loo-auth | 2 | 2核 | 2G | 认证服务，中等负载 |
| loo-user | 2 | 2核 | 2G | 用户服务，中等负载 |
| loo-system | 2 | 2核 | 2G | 系统服务，中等负载 |
| Nacos | 3 | 2核 | 4G | 集群模式，保证高可用 |
| Seata Server | 2 | 2核 | 4G | HA模式 |
| MySQL | 1主2从 | 4核 | 16G | 主从复制 |
| Redis | 3主3从 | 2核 | 8G | 集群模式 |
| RocketMQ | 2Master2Slave | 4核 | 8G | 高可用部署 |

## 12. 开发规范

### 12.1 代码规范

| 规范项 | 要求 |
|-------|------|
| 编码规范 | 遵循阿里巴巴Java开发手册 |
| 包命名 | com.loo.{服务名}.{模块}.{分层} |
| 类命名 | Controller以Controller结尾、Service以Service结尾、Mapper以Mapper结尾 |
| 方法命名 | 增删改查统一使用save/remove/update/get/list/page前缀 |
| 常量定义 | 常量统一定义在常量类中，使用全大写+下划线 |
| 异常处理 | 业务异常抛自定义异常，系统异常记录日志 |
| 注释规范 | 类、方法必须有注释，复杂逻辑必须有行内注释 |

### 12.2 API设计规范

**RESTful接口规范**:

| 规范项 | 要求 | 示例 |
|-------|------|------|
| URL命名 | 使用小写字母、中划线分隔、名词复数 | /api/users |
| HTTP方法 | GET查询、POST新增、PUT修改、DELETE删除 | GET /api/users/123 |
| 响应格式 | 统一JSON格式，包含code、message、data | {"code":200,"message":"success","data":{}} |
| 分页参数 | pageNum、pageSize | ?pageNum=1&pageSize=10 |
| 时间格式 | 统一使用ISO8601格式 | 2024-01-01T12:00:00+08:00 |
| 错误码 | 统一错误码体系 | 200成功、400参数错误、401未认证、403无权限、500系统错误 |

**统一响应结构**:

| 字段 | 类型 | 说明 |
|-----|------|------|
| code | Integer | 响应码(200成功) |
| message | String | 响应消息 |
| data | Object | 业务数据 |
| traceId | String | 链路追踪ID |
| timestamp | Long | 响应时间戳 |

### 12.3 数据库设计规范

| 规范项 | 要求 |
|-------|------|
| 表命名 | 小写字母、下划线分隔、业务含义明确 |
| 字段命名 | 小写字母、下划线分隔、见名知意 |
| 主键 | 统一使用雪花算法生成Long型ID |
| 必备字段 | create_by、create_time、update_by、update_time、deleted |
| 字段类型 | 金额使用DECIMAL、时间使用DATETIME、状态使用TINYINT |
| 索引规范 | 单表索引不超过5个、联合索引字段不超过3个 |
| 字符集 | utf8mb4 |

### 12.4 Git协作规范

**分支策略**:

| 分支 | 用途 | 说明 |
|-----|------|------|
| master | 主分支 | 生产环境代码，只能合并不能直接提交 |
| develop | 开发分支 | 开发环境代码，功能分支合并目标 |
| feature/xxx | 功能分支 | 从develop拉取，开发完成后合并回develop |
| hotfix/xxx | 紧急修复分支 | 从master拉取，修复后合并到master和develop |
| release/x.x.x | 发布分支 | 从develop拉取，测试通过后合并到master |

**提交规范**(Conventional Commits):
- feat: 新功能
- fix: 修复Bug
- docs: 文档更新
- style: 代码格式调整
- refactor: 重构
- perf: 性能优化
- test: 测试相关
- chore: 构建配置相关

## 13. 扩展性设计

### 13.1 新增微服务流程

当需要新增业务微服务时，遵循以下流程:

1. **创建服务模块**: 按照标准结构创建{服务名}-api、{服务名}-biz、{服务名}-start三个模块
2. **依赖管理**: 在loo-dependencies中添加该服务模块版本号
3. **数据库创建**: 创建独立数据库，初始化表结构
4. **Nacos配置**: 添加服务配置文件到Nacos配置中心
5. **网关路由**: 在loo-gateway的Nacos配置中添加路由规则
6. **服务注册**: 服务启动后自动注册到Nacos
7. **接口文档**: 集成Swagger，自动生成接口文档

### 13.2 水平扩展能力

| 扩展维度 | 实现方式 | 说明 |
|---------|---------|------|
| 服务实例扩展 | K8s HPA | 根据CPU、内存自动扩缩容 |
| 数据库扩展 | 分库分表 | 使用Sharding-JDBC实现 |
| 缓存扩展 | Redis集群 | 增加Redis节点 |
| 消息队列扩展 | RocketMQ Broker扩容 | 增加Broker节点 |

### 13.3 多租户支持(预留)

为未来可能的多租户需求预留设计:

| 隔离维度 | 隔离方案 | 说明 |
|---------|---------|------|
| 数据隔离 | 字段隔离 | 表中增加tenant_id字段 |
| 缓存隔离 | Key前缀隔离 | 缓存Key增加租户标识 |
| 配置隔离 | Nacos命名空间 | 不同租户使用不同命名空间 |
| 服务隔离 | 租户路由 | 网关根据租户ID路由到不同服务实例 |

## 14. 风险与挑战

### 14.1 技术风险

| 风险项 | 风险等级 | 应对措施 |
|-------|---------|---------|
| 版本兼容性问题 | 中 | 严格按照官方兼容性矩阵选择版本，充分测试 |
| 分布式事务复杂度 | 高 | 优先使用最终一致性，减少强一致性事务 |
| 服务调用链路过长 | 中 | 控制调用深度不超过3层，避免循环依赖 |
| 微服务粒度划分 | 中 | 遵循业务领域划分，避免过度拆分 |

### 14.2 运维挑战

| 挑战项 | 挑战等级 | 应对措施 |
|-------|---------|---------|
| 服务数量增多带来的运维复杂度 | 高 | 完善监控告警、统一日志平台、自动化部署 |
| 配置管理复杂度 | 中 | 通过Nacos统一管理，配置版本化 |
| 故障定位难度 | 高 | 完善链路追踪、日志聚合、监控体系 |
| 数据一致性保障 | 高 | 明确事务边界，完善补偿机制 |

### 14.3 性能优化点

| 优化维度 | 优化措施 |
|---------|---------|
| 接口性能 | 数据库索引优化、SQL优化、缓存热点数据 |
| 服务调用 | Feign连接池复用、批量查询接口、异步化处理 |
| 网关性能 | 限流降级、路由缓存、连接池优化 |
| 数据库性能 | 读写分离、分库分表、慢SQL监控 |
| 缓存性能 | 多级缓存、缓存预热、缓存穿透防护 |

## 15. 实施路线

### 15.1 项目搭建阶段(第1-2周)

- 创建项目骨架，搭建多模块结构
- 配置依赖管理(loo-dependencies BOM)
- 搭建公共模块(loo-common-*)
- 搭建基础设施(Nacos、MySQL、Redis本地环境)
- 配置代码规范、Git规范

### 15.2 网关与认证开发(第3-4周)

- 开发API网关(路由、鉴权、限流)
- 开发认证中心(登录、Token管理、权限验证)
- 集成Sa-Token、Sentinel
- 完成网关与认证服务的联调

### 15.3 基础服务开发(第5-8周)

- 开发用户中心服务(用户管理、用户查询)
- 开发系统管理服务(组织架构、角色权限、菜单管理)
- 集成MyBatis-Flex、Redis缓存
- 开发Feign接口，实现服务间调用
- 完成基础功能的集成测试

### 15.4 可观测性建设(第9-10周)

- 集成SkyWalking链路追踪
- 配置Prometheus + Grafana监控
- 搭建ELK日志平台
- 配置告警规则

### 15.5 测试与优化(第11-12周)

- 功能测试、集成测试
- 性能测试、压力测试
- 安全测试
- 性能优化、代码优化
- 编写部署文档、运维文档

### 15.6 上线准备(第13-14周)

- 生产环境部署(K8s)
- 数据库初始化
- 配置中心配置迁移
- 灰度发布验证
- 应急预案准备