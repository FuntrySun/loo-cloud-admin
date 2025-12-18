# Loo Cloud - 企业级微服务后端平台

[![License](https://img.shields.io/badge/license-Apache%202-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.1-brightgreen.svg)](https://spring.io/projects/spring-cloud)
[![Spring Cloud Alibaba](https://img.shields.io/badge/Spring%20Cloud%20Alibaba-2023.0.1.0-brightgreen.svg)](https://github.com/alibaba/spring-cloud-alibaba)

## 📖 项目简介

Loo Cloud 是一个基于 Spring Cloud、Spring Cloud Alibaba 生态的企业级微服务后端平台，提供通用业务中台能力，包括认证中心、用户中心、系统管理等基础服务，支撑企业级应用快速开发。

## ✨ 核心特性

- 🚀 **最新技术栈**: 基于 Spring Boot 3.2+、Spring Cloud 2023、JDK 17+
- 🏗️ **微服务架构**: 采用主流微服务架构，服务独立部署、易于扩展
- 🔐 **统一认证**: Sa-Token 实现的轻量级认证授权体系
- 📊 **数据持久化**: MyBatis-Flex 灵活的 ORM 框架
- 🛡️ **流量控制**: Sentinel 实现的服务限流、熔断、降级
- 🔄 **分布式事务**: Seata 提供分布式事务解决方案
- 📝 **接口文档**: Knife4j 自动生成 API 文档
- 🔍 **链路追踪**: 支持 SkyWalking 分布式链路追踪
- 📈 **服务监控**: Prometheus + Grafana 监控体系
- 🎯 **高内聚低耦合**: 清晰的模块划分和依赖管理

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 基础框架 |
| Spring Cloud | 2023.0.1 | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.1.0 | 阿里巴巴微服务套件 |
| JDK | 17+ | Java 开发工具包 |
| Nacos | 2.3.x | 注册中心 + 配置中心 |
| Sentinel | 1.8.x | 流量控制、熔断降级 |
| Seata | 2.0.0 | 分布式事务 |
| MyBatis-Flex | 1.9.x | ORM 框架 |
| Sa-Token | 1.38.0 | 权限认证 |
| Redis | 7.x | 分布式缓存 |
| MySQL | 8.0+ | 关系型数据库 |
| RocketMQ | 5.x | 消息队列 |
| Undertow | - | Web 容器 |

## 📦 项目结构

```
loo-cloud/
├── loo-dependencies/              # 统一依赖版本管理 BOM
├── loo-common/                    # 公共模块
│   ├── loo-common-core/           # 核心通用组件
│   ├── loo-common-web/            # Web 通用组件
│   ├── loo-common-mybatis/        # MyBatis-Flex 配置
│   ├── loo-common-redis/          # Redis 配置
│   ├── loo-common-satoken/        # Sa-Token 配置
│   ├── loo-common-sentinel/       # Sentinel 配置
│   ├── loo-common-seata/          # Seata 配置
│   ├── loo-common-log/            # 日志配置
│   └── loo-common-swagger/        # 接口文档配置
├── loo-api/                       # 服务接口定义
│   ├── loo-api-auth/              # 认证中心 API
│   ├── loo-api-user/              # 用户中心 API
│   └── loo-api-system/            # 系统管理 API
├── loo-server/                    # 业务服务
│   ├── loo-gateway/               # API 网关服务
│   ├── loo-auth/                  # 认证中心服务
│   │   ├── loo-auth-api/          # 对外 API
│   │   ├── loo-auth-biz/          # 业务逻辑
│   │   └── loo-auth-start/        # 启动模块
│   ├── loo-user/                  # 用户中心服务
│   │   ├── loo-user-api/          # 对外 API
│   │   ├── loo-user-biz/          # 业务逻辑
│   │   └── loo-user-start/        # 启动模块
│   └── loo-system/                # 系统管理服务
│       ├── loo-system-api/        # 对外 API
│       ├── loo-system-biz/        # 业务逻辑
│       └── loo-system-start/      # 启动模块
├── docs/                          # 项目文档
├── scripts/                       # 部署脚本、SQL 脚本
└── pom.xml                        # 根 POM
```

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.x
- Nacos 2.3.x (可选，用于开发环境)

### 本地开发

1. **克隆项目**

```bash
git clone <repository-url>
cd loo-cloud
```

2. **编译项目**

```bash
mvn clean install -DskipTests
```

3. **配置中间件**

启动 MySQL、Redis、Nacos 等中间件服务。

4. **启动服务**

按照以下顺序启动服务：
- loo-gateway (网关服务)
- loo-auth-start (认证中心)
- loo-user-start (用户中心)
- loo-system-start (系统管理)

## 📚 核心模块说明

### 1. loo-dependencies
统一管理所有第三方依赖和内部模块版本，避免版本冲突。

### 2. loo-common
公共模块，封装通用能力：
- **loo-common-core**: 工具类、常量、异常定义
- **loo-common-web**: Web 过滤器、拦截器、响应封装
- **loo-common-mybatis**: MyBatis-Flex 通用配置
- **loo-common-redis**: Redis 通用配置与工具
- **loo-common-satoken**: Sa-Token 认证配置
- **loo-common-sentinel**: Sentinel 流控配置
- **loo-common-seata**: Seata 分布式事务配置
- **loo-common-log**: 日志配置（链路 ID、脱敏）
- **loo-common-swagger**: 接口文档配置

### 3. loo-server
业务服务父模块，包含所有业务相关的微服务：
- **loo-gateway**: API 网关服务
- **loo-auth**: 认证中心服务
- **loo-user**: 用户中心服务
- **loo-system**: 系统管理服务

### 4. loo-gateway
API 网关服务，提供：
- 统一流量入口
- 路由转发
- 全局鉴权
- 限流熔断
- 日志记录
- 跨域处理

### 5. loo-auth
认证中心服务，提供：
- 用户登录认证
- Token 管理
- 单点登录 (SSO)
- 权限验证
- 登录日志

### 6. loo-user
用户中心服务，提供：
- 用户信息管理
- 用户档案管理
- 用户状态管理
- 用户查询服务

### 7. loo-system
系统管理服务，提供：
- 组织架构管理
- 角色权限管理
- 菜单资源管理
- 数据字典管理
- 操作日志管理

## 🔧 开发规范

### 代码规范
- 遵循阿里巴巴 Java 开发手册
- 包命名：`com.loo.{服务名}.{模块}.{分层}`
- 类命名：Controller 以 Controller 结尾，Service 以 Service 结尾
- 方法命名：增删改查使用 save/remove/update/get/list/page 前缀

### API 规范
- 使用 RESTful 风格
- URL 使用小写字母、中划线分隔
- 统一响应格式：`{"code":200,"message":"success","data":{}}`
- 时间格式使用 ISO8601

### 数据库规范
- 表名、字段名使用小写字母、下划线分隔
- 主键使用雪花算法生成 Long 型 ID
- 必备字段：create_by、create_time、update_by、update_time、deleted
- 字符集使用 utf8mb4

## 📝 Git 提交规范

采用 Conventional Commits 规范：
- `feat`: 新功能
- `fix`: 修复 Bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `perf`: 性能优化
- `test`: 测试相关
- `chore`: 构建配置相关

## 📄 许可证

本项目采用 [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) 许可证。

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

如有问题，请通过以下方式联系：
- 提交 Issue
- 发送邮件至：[your-email@example.com]

---

**注意**: 本项目为企业级微服务架构模板，建议根据实际业务需求进行定制开发。
