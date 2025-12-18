# Loo-Cloud 部署与测试指南

## 一、环境准备

### 1.1 基础环境要求

- **JDK**: 17+
- **Maven**: 3.8+
- **MySQL**: 8.0+
- **Redis**: 7.0+
- **Nacos**: 2.3.0+

### 1.2 中间件安装

#### 1.2.1 MySQL 数据库初始化

执行以下SQL脚本初始化数据库：

```bash
# 初始化用户服务数据库
mysql -u root -p < scripts/sql/loo_user.sql

# 初始化认证服务数据库
mysql -u root -p < scripts/sql/loo_auth.sql
```

数据库说明：
- `loo_user`: 用户服务数据库
- `loo_auth`: 认证服务数据库
- 默认用户：admin/123456、user/123456（密码已BCrypt加密）

#### 1.2.2 Redis 安装启动

```bash
# 启动Redis
redis-server

# 验证Redis
redis-cli ping
# 返回 PONG 表示成功
```

#### 1.2.3 Nacos 安装启动

```bash
# 下载Nacos 2.3.0
wget https://github.com/alibaba/nacos/releases/download/2.3.0/nacos-server-2.3.0.tar.gz
tar -zxvf nacos-server-2.3.0.tar.gz
cd nacos/bin

# 单机模式启动
sh startup.sh -m standalone

# Windows单机模式启动
startup.cmd -m standalone
```

访问Nacos控制台：http://localhost:8848/nacos
- 默认用户名：nacos
- 默认密码：nacos

## 二、项目编译

### 2.1 根目录编译

```bash
cd loo-cloud
mvn clean install -DskipTests
```

### 2.2 编译输出

编译成功后，各服务的可执行jar包位置：
- 网关服务：`loo-server/loo-gateway/target/loo-gateway.jar`
- 用户服务：`loo-server/loo-user/loo-user-start/target/loo-user-start.jar`
- 认证服务：`loo-server/loo-auth/loo-auth-start/target/loo-auth-start.jar`

## 三、服务启动

### 3.1 修改配置文件

#### 3.1.1 用户服务配置

修改 `loo-server/loo-user/loo-user-start/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/loo_user?useUnicode=true&characterEncoding=utf8
    username: root
    password: your_password  # 修改为实际密码
  
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password:  # 如果Redis设置了密码，请填写
```

#### 3.1.2 认证服务配置

修改 `loo-server/loo-auth/loo-auth-start/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/loo_auth?useUnicode=true&characterEncoding=utf8
    username: root
    password: your_password  # 修改为实际密码
  
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password:  # 如果Redis设置了密码，请填写
```

#### 3.1.3 网关配置

修改 `loo-server/loo-gateway/src/main/resources/application.yml`：

```yaml
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password:  # 如果Redis设置了密码，请填写
```

#### 3.1.4 Bootstrap配置

如果使用Nacos配置中心，修改各服务的`bootstrap.yml`：

```yaml
spring:
  cloud:
    nacos:
      server-addr: 127.0.0.1:8848
      username: nacos
      password: nacos
      discovery:
        namespace: dev
        group: DEFAULT_GROUP
      config:
        namespace: dev
        group: DEFAULT_GROUP
```

### 3.2 启动顺序

**启动顺序很重要**，建议按以下顺序启动：

1. Nacos（如果使用服务注册与配置中心）
2. MySQL、Redis
3. 用户服务（loo-user-service）
4. 认证服务（loo-auth-service）
5. 网关服务（loo-gateway）

#### 3.2.1 启动用户服务

```bash
cd loo-server/loo-user/loo-user-start
mvn spring-boot:run

# 或使用jar包启动
java -jar target/loo-user-start.jar
```

服务端口：8081
启动成功标志：看到 "Started UserApplication" 日志

#### 3.2.2 启动认证服务

```bash
cd loo-server/loo-auth/loo-auth-start
mvn spring-boot:run

# 或使用jar包启动
java -jar target/loo-auth-start.jar
```

服务端口：8082
启动成功标志：看到 "Started AuthApplication" 日志

#### 3.2.3 启动网关服务

```bash
cd loo-server/loo-gateway
mvn spring-boot:run

# 或使用jar包启动
java -jar target/loo-gateway.jar
```

服务端口：8080
启动成功标志：看到 "Started GatewayApplication" 日志

## 四、功能测试

### 4.1 测试准备

所有请求统一通过网关访问，网关地址：`http://localhost:8080`

### 4.2 用户登录测试

#### 4.2.1 登录请求

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "123456"
  }'
```

#### 4.2.2 预期响应

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
    "userId": 1,
    "username": "admin",
    "nickname": "管理员",
    "realName": "系统管理员"
  },
  "timestamp": 1704038400000
}
```

**保存返回的token，后续请求需要使用**

### 4.3 鉴权测试

#### 4.3.1 未携带Token访问受保护接口（应失败）

```bash
curl -X GET http://localhost:8080/api/user/1
```

预期响应（401未授权）：
```json
{
  "code": 401,
  "message": "未认证，请先登录"
}
```

#### 4.3.2 携带Token访问受保护接口（应成功）

```bash
curl -X GET http://localhost:8080/api/user/1 \
  -H "Authorization: Bearer {替换为登录返回的token}"
```

预期响应：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "realName": "系统管理员",
    "email": "admin@loo.com",
    "phone": "13800138000",
    "status": 1
  },
  "timestamp": 1704038400000
}
```

### 4.4 Token刷新测试

```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Authorization: Bearer {替换为登录返回的token}"
```

预期响应：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "timestamp": 1704038400000
}
```

### 4.5 用户登出测试

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer {替换为登录返回的token}"
```

预期响应：
```json
{
  "code": 200,
  "message": "操作成功",
  "timestamp": 1704038400000
}
```

登出后，使用相同token再次访问受保护接口应失败。

### 4.6 用户查询测试

#### 4.6.1 根据ID查询用户

```bash
curl -X GET http://localhost:8080/api/user/1 \
  -H "Authorization: Bearer {token}"
```

#### 4.6.2 根据用户名查询用户

```bash
curl -X GET http://localhost:8080/api/user/username/admin \
  -H "Authorization: Bearer {token}"
```

### 4.7 用户管理测试（管理员功能）

#### 4.7.1 创建用户

```bash
curl -X POST http://localhost:8080/api/user \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "nickname": "测试用户",
    "realName": "张三",
    "email": "test@loo.com",
    "phone": "13900139000"
  }'
```

#### 4.7.2 更新用户

```bash
curl -X PUT http://localhost:8080/api/user/3 \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "nickname": "测试用户2",
    "realName": "李四"
  }'
```

#### 4.7.3 删除用户（软删除）

```bash
curl -X DELETE http://localhost:8080/api/user/3 \
  -H "Authorization: Bearer {token}"
```

## 五、常见问题

### 5.1 服务启动失败

**问题**：服务启动时报错 "Connection refused"
**解决**：
1. 检查MySQL、Redis是否正常启动
2. 检查数据库配置是否正确（用户名、密码、URL）
3. 检查防火墙是否阻止了端口访问

### 5.2 Token验证失败

**问题**：携带Token访问接口仍返回401
**解决**：
1. 检查Token格式是否正确（应为 `Bearer {token}`）
2. 检查Redis是否正常运行（Token存储在Redis中）
3. 检查Token是否已过期（默认24小时）
4. 检查网关的Sa-Token配置是否正确

### 5.3 Feign调用失败

**问题**：认证服务调用用户服务失败
**解决**：
1. 确保用户服务已启动
2. 检查Nacos服务注册是否成功
3. 检查Feign配置是否正确
4. 查看服务日志中的详细错误信息

### 5.4 数据库连接失败

**问题**：报错 "Access denied for user"
**解决**：
1. 检查数据库用户名密码是否正确
2. 检查MySQL用户权限
3. 检查数据库是否已创建

### 5.5 跨域问题

**问题**：前端调用接口报CORS错误
**解决**：网关已配置全局CORS，如仍有问题：
1. 检查网关配置中的 `globalcors` 配置
2. 确认前端请求的域名是否在允许列表中
3. 检查是否有多个CORS配置冲突

## 六、监控与日志

### 6.1 日志位置

- 控制台日志：直接输出到终端
- 文件日志：配置 `logging.file.name` 后会输出到文件

### 6.2 查看服务注册情况

如果使用Nacos，访问 http://localhost:8848/nacos 查看服务列表：
- loo-gateway
- loo-user-service
- loo-auth-service

### 6.3 Redis数据查看

```bash
# 连接Redis
redis-cli

# 查看所有Token相关的key
KEYS satoken:*

# 查看某个Token的详细信息
GET satoken:login:token:{token值}
```

## 七、生产环境部署建议

### 7.1 配置优化

1. **数据库连接池**：根据实际并发调整 `hikari` 配置
2. **Redis连接池**：根据实际并发调整 `lettuce.pool` 配置
3. **Token有效期**：建议设置为2小时，配合刷新机制使用
4. **日志级别**：生产环境改为 `info` 或 `warn`

### 7.2 安全加固

1. **修改默认密码**：Nacos、MySQL、Redis的默认密码
2. **启用HTTPS**：配置SSL证书
3. **限流降级**：配置Sentinel规则
4. **数据加密**：敏感数据使用加密存储

### 7.3 高可用部署

1. **Nacos集群**：部署3个以上Nacos节点
2. **服务多实例**：每个服务部署至少2个实例
3. **数据库主从**：配置MySQL主从复制
4. **Redis集群**：使用Redis Cluster或哨兵模式

## 八、开发调试技巧

### 8.1 IDEA本地调试

1. 启动所有依赖中间件（MySQL、Redis、Nacos）
2. 在IDEA中依次启动各服务的Application主类
3. 使用IDEA的HTTP Client或Postman进行接口测试

### 8.2 日志调试

在 `application.yml` 中开启详细日志：

```yaml
logging:
  level:
    com.loo: debug
    com.mybatisflex: debug
    org.springframework.cloud.gateway: debug
    cn.dev33.satoken: debug
```

### 8.3 热部署

在服务的pom.xml中添加：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <optional>true</optional>
</dependency>
```

## 九、下一步计划

- [ ] 完善权限管理（角色、权限、菜单）
- [ ] 实现系统服务（字典、参数配置等）
- [ ] 配置Sentinel限流降级规则
- [ ] 配置Seata分布式事务
- [ ] 集成ELK日志系统
- [ ] 集成SkyWalking链路追踪
- [ ] 编写单元测试和集成测试
- [ ] 编写前端管理系统
