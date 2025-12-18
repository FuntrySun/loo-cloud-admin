# Loo-Cloud API 测试用例集

## 环境变量设置

```
BASE_URL=http://localhost:8080
TOKEN=Bearer {登录后获取的token}
```

## 1. 认证服务测试

### 1.1 用户登录 - 成功

```http
POST {{BASE_URL}}/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**预期响应** (200):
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

### 1.2 用户登录 - 用户不存在

```http
POST {{BASE_URL}}/api/auth/login
Content-Type: application/json

{
  "username": "notexist",
  "password": "123456"
}
```

**预期响应** (200):
```json
{
  "code": 601,
  "message": "用户不存在",
  "timestamp": 1704038400000
}
```

### 1.3 用户登录 - 密码错误

```http
POST {{BASE_URL}}/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "wrongpass"
}
```

**预期响应** (200):
```json
{
  "code": 605,
  "message": "密码错误",
  "timestamp": 1704038400000
}
```

### 1.4 用户登录 - 参数校验失败

```http
POST {{BASE_URL}}/api/auth/login
Content-Type: application/json

{
  "username": "",
  "password": ""
}
```

**预期响应** (200):
```json
{
  "code": 422,
  "message": "用户名不能为空, 密码不能为空",
  "timestamp": 1704038400000
}
```

### 1.5 刷新Token

```http
POST {{BASE_URL}}/api/auth/refresh
Authorization: {{TOKEN}}
```

**预期响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "timestamp": 1704038400000
}
```

### 1.6 获取当前登录用户

```http
GET {{BASE_URL}}/api/auth/current
Authorization: {{TOKEN}}
```

**预期响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": 1,
  "timestamp": 1704038400000
}
```

### 1.7 用户登出

```http
POST {{BASE_URL}}/api/auth/logout
Authorization: {{TOKEN}}
```

**预期响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "timestamp": 1704038400000
}
```

### 1.8 验证Token

```http
GET {{BASE_URL}}/api/auth/validate?token=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

**预期响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": 1,
  "timestamp": 1704038400000
}
```

## 2. 用户服务测试

### 2.1 根据ID查询用户 - 未携带Token（应失败）

```http
GET {{BASE_URL}}/api/user/1
```

**预期响应** (200):
```json
{
  "code": 401,
  "message": "未认证，请先登录",
  "timestamp": 1704038400000
}
```

### 2.2 根据ID查询用户 - 成功

```http
GET {{BASE_URL}}/api/user/1
Authorization: {{TOKEN}}
```

**预期响应** (200):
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
    "avatar": null,
    "gender": 0,
    "status": 1,
    "remark": null,
    "createTime": "2024-01-01T00:00:00",
    "updateTime": "2024-01-01T00:00:00"
  },
  "timestamp": 1704038400000
}
```

### 2.3 根据用户名查询用户

```http
GET {{BASE_URL}}/api/user/username/admin
Authorization: {{TOKEN}}
```

**预期响应** (200):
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

### 2.4 创建用户

```http
POST {{BASE_URL}}/api/user
Authorization: {{TOKEN}}
Content-Type: application/json

{
  "username": "testuser",
  "password": "123456",
  "nickname": "测试用户",
  "realName": "张三",
  "email": "test@loo.com",
  "phone": "13900139000",
  "gender": 1,
  "status": 1
}
```

**预期响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 3,
    "username": "testuser",
    "nickname": "测试用户",
    "realName": "张三",
    "email": "test@loo.com",
    "phone": "13900139000",
    "gender": 1,
    "status": 1
  },
  "timestamp": 1704038400000
}
```

### 2.5 创建用户 - 用户名已存在

```http
POST {{BASE_URL}}/api/user
Authorization: {{TOKEN}}
Content-Type: application/json

{
  "username": "admin",
  "password": "123456",
  "nickname": "管理员2",
  "realName": "测试"
}
```

**预期响应** (200):
```json
{
  "code": 604,
  "message": "用户名已存在",
  "timestamp": 1704038400000
}
```

### 2.6 更新用户

```http
PUT {{BASE_URL}}/api/user/3
Authorization: {{TOKEN}}
Content-Type: application/json

{
  "nickname": "测试用户修改",
  "realName": "李四",
  "email": "lisi@loo.com",
  "phone": "13900139001"
}
```

**预期响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 3,
    "username": "testuser",
    "nickname": "测试用户修改",
    "realName": "李四",
    "email": "lisi@loo.com",
    "phone": "13900139001",
    "status": 1
  },
  "timestamp": 1704038400000
}
```

### 2.7 删除用户（软删除）

```http
DELETE {{BASE_URL}}/api/user/3
Authorization: {{TOKEN}}
```

**预期响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "timestamp": 1704038400000
}
```

### 2.8 查询已删除的用户（应失败）

```http
GET {{BASE_URL}}/api/user/3
Authorization: {{TOKEN}}
```

**预期响应** (200):
```json
{
  "code": 601,
  "message": "用户不存在",
  "timestamp": 1704038400000
}
```

## 3. 完整测试流程示例

### Step 1: 使用admin账号登录

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**响应中获取token，假设为**: `abc123def456`

### Step 2: 查询用户信息

```http
GET http://localhost:8080/api/user/1
Authorization: Bearer abc123def456
```

### Step 3: 创建新用户

```http
POST http://localhost:8080/api/user
Authorization: Bearer abc123def456
Content-Type: application/json

{
  "username": "newuser",
  "password": "123456",
  "nickname": "新用户",
  "realName": "王五"
}
```

### Step 4: 使用新用户登录

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "newuser",
  "password": "123456"
}
```

### Step 5: 刷新Token

```http
POST http://localhost:8080/api/auth/refresh
Authorization: Bearer abc123def456
```

### Step 6: 登出

```http
POST http://localhost:8080/api/auth/logout
Authorization: Bearer abc123def456
```

### Step 7: 验证Token已失效（应失败）

```http
GET http://localhost:8080/api/user/1
Authorization: Bearer abc123def456
```

## 4. 网关过滤器测试

### 4.1 测试TraceId传递

查看响应头中是否包含 `X-Trace-Id`，同时查看后端服务日志中的TraceId是否一致。

### 4.2 测试鉴权过滤器

- 访问不需要鉴权的接口：`/api/auth/login`、`/api/auth/logout` - 应成功
- 访问需要鉴权的接口但不带Token - 应返回401
- 访问需要鉴权的接口且带Token - 应成功

### 4.3 测试日志过滤器

查看网关日志，应包含：
- 请求日志：Method、Path、IP
- 响应日志：Status、Duration

## 5. 边界测试

### 5.1 超长用户名

```http
POST {{BASE_URL}}/api/auth/login
Content-Type: application/json

{
  "username": "verylongusernamethatexceedsthemaximumlength123456789012345678901234567890",
  "password": "123456"
}
```

### 5.2 特殊字符用户名

```http
POST {{BASE_URL}}/api/auth/login
Content-Type: application/json

{
  "username": "admin'; DROP TABLE users;--",
  "password": "123456"
}
```

### 5.3 空Token

```http
GET {{BASE_URL}}/api/user/1
Authorization: Bearer 
```

### 5.4 无效Token格式

```http
GET {{BASE_URL}}/api/user/1
Authorization: InvalidToken
```

## 6. 并发测试

使用压测工具（如JMeter、Apache Bench）进行并发登录测试：

```bash
# 使用ab进行压测
ab -n 1000 -c 10 -p login.json -T application/json http://localhost:8080/api/auth/login
```

login.json内容：
```json
{"username":"admin","password":"123456"}
```

## 7. 性能测试指标

- 登录接口：< 100ms
- 查询接口：< 50ms
- Token验证：< 10ms
- 网关转发：< 20ms

## 8. 安全测试

### 8.1 SQL注入测试

```http
GET {{BASE_URL}}/api/user/username/admin' OR '1'='1
Authorization: {{TOKEN}}
```

应返回用户不存在或参数校验失败。

### 8.2 XSS测试

```http
POST {{BASE_URL}}/api/user
Authorization: {{TOKEN}}
Content-Type: application/json

{
  "username": "xsstest",
  "password": "123456",
  "nickname": "<script>alert('XSS')</script>",
  "realName": "测试"
}
```

应正常创建用户，且返回数据中script标签应被转义。

### 8.3 Token重放攻击

1. 获取有效Token
2. 使用该Token登出
3. 再次使用相同Token访问接口

应返回Token无效或已过期。

## 9. Postman集合导入格式

将本测试用例转换为Postman Collection格式，可以直接导入Postman进行测试。

## 10. 常见错误码说明

| 错误码 | 说明 | 解决方法 |
|------|------|---------|
| 200 | 操作成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式 |
| 401 | 未认证 | 登录获取Token |
| 403 | 无权限 | 检查用户权限 |
| 422 | 参数校验失败 | 检查必填字段 |
| 500 | 系统错误 | 查看后端日志 |
| 601 | 用户不存在 | 检查用户名 |
| 603 | 用户已禁用 | 联系管理员启用 |
| 604 | 用户名已存在 | 使用其他用户名 |
| 605 | 密码错误 | 检查密码 |
| 606 | Token无效或已过期 | 重新登录 |
