# 就业信息管理系统 API 文档

## 基础信息

- **Base URL**: `/api`
- **认证方式**: Session 认证
- **响应格式**: JSON
- **时间格式**: ISO 8601 (e.g., `2023-10-18T16:15:00+08:00`)

## 通用响应格式

```json
{
  "code": 0,           // 业务状态码，0表示成功
  "message": "success", // 提示信息
  "data": {}           // 响应数据
}
```

## 状态码说明

| 状态码 | 说明               |
|--------|-------------------|
| 200    | 请求成功           |
| 400    | 请求参数错误       |
| 401    | 未授权/登录已过期  |
| 403    | 权限不足           |
| 404    | 资源不存在         |
| 500    | 服务器内部错误     |

## 1. 认证接口

### 1.1 用户登录

- **URL**: `/api/auth/login`
- **Method**: `POST`
- **请求头**: `Content-Type: application/json`
- **请求体**:

```json
{
  "accountNo": "239990517",  // 账号
  "password": "990517"       // 密码（首次登录为账号后六位）
}
```

> **注意**：
> - 系统会根据账号前缀自动识别用户角色（如 T 开头为教师）
> - 首次登录后需要修改初始密码

- **成功响应 (200)**:

```json
{
  "code": 0,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "accountNo": "239990517",
    "name": "张三",
    "role": "student",
    "admin": false,
    "permissions": ["user:view"],
    "isInitialPassword": true  // 首次登录为 true，需要修改密码
  }
}
```

- **错误响应 (401)**:

```json
{
  "code": 401,
  "message": "账号或密码错误",
  "data": null
}
```

### 1.2 获取当前会话信息

- **URL**: `/api/auth/session`
- **Method**: `GET`
- **认证**: 需要登录
- **成功响应 (200)**:

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": 1,
    "accountNo": "239990517",
    "name": "张三",
    "role": "student",
    "admin": false,
    "permissions": ["user:view"]
  }
}
```

### 1.3 退出登录

- **URL**: `/api/auth/logout`
- **Method**: `POST`
- **认证**: 需要登录
- **成功响应 (200)**:

```json
{
  "code": 0,
  "message": "已退出",
  "data": null
}
```

## 2. 密码管理

### 2.1 修改密码（首次登录强制修改）

> **注意**：当 `isInitialPassword` 为 `true` 时，前端应引导用户修改密码

- **URL**: `/api/auth/change-password`
- **Method**: `POST`
- **认证**: 需要登录
- **请求体**:

```json
{
  "accountNo": "239990517",  // 当前账号
  "currentPassword": "990517",   // 当前密码（首次登录时为账号后六位）
  "newPassword": "newPwd123",   // 新密码（6-12位，必须包含字母）
  "verifyCode": "990517"        // 账号后六位（首次修改密码时必填）
}
```

- **密码规则**:
  - 长度: 6-12位
  - 必须包含至少一个字母
  - 区分大小写

### 2.2 管理员重置密码

- **URL**: `/api/auth/admin/reset-password`
- **Method**: `POST`
- **认证**: 需要管理员权限
- **请求头**: `Content-Type: application/json`
- **请求体**:

```json
{
  "targetAccountNo": "T20250001",  // 目标账号
  "newPassword": "NewPwd123",      // 新密码
  "adminVerifyCode": "250001"      // 管理员账号后六位
}
```

## 3. 错误处理

### 3.1 业务异常 (400/401/403)

```json
{
  "code": 400,
  "message": "参数校验失败: 密码必须包含字母",
  "data": null
}
```

### 3.2 服务器错误 (500)

```json
{
  "code": 500,
  "message": "服务器内部错误",
  "data": null
}
```

## 4. 数据字典

### 4.1 角色类型

| 值       | 说明   |
|----------|--------|
| student  | 学生   |
| teacher  | 教师   |
| admin    | 管理员 |

## 更新历史

| 版本  | 日期       | 说明               |
|-------|------------|--------------------|
| 1.0.0 | 2023-10-18 | 初始版本           |
| 1.1.0 | 2023-10-18 | 增加密码策略说明   |
| 1.2.0 | 2023-10-18 | 添加管理员重置接口 |
