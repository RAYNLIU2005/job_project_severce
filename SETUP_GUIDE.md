# 就业服务平台 - 个人信息管理功能部署指南

## 一、数据库更新

### 1. 执行SQL脚本

```bash
# 连接到MySQL数据库
mysql -u root -p job_project

# 执行SQL脚本
source D:/job/job_project/sql/add_avatar_field.sql
```

**或者直接在MySQL客户端执行以下SQL：**

```sql
USE job_project;

-- 添加学生头像字段
ALTER TABLE `students` 
ADD COLUMN `avatar` VARCHAR(255) NULL COMMENT '头像文件路径' AFTER `email`;

-- 添加教师头像字段  
ALTER TABLE `teachers`
ADD COLUMN `avatar` VARCHAR(255) NULL COMMENT '头像文件路径' AFTER `is_super_admin`;

-- 添加教师的手机和邮箱字段
ALTER TABLE `teachers`
ADD COLUMN `mobile` VARCHAR(20) NULL COMMENT '手机号' AFTER `department`,
ADD COLUMN `email` VARCHAR(128) NULL COMMENT '邮箱' AFTER `mobile`;
```

### 2. 验证表结构

```sql
-- 查看学生表结构
DESC students;

-- 查看教师表结构
DESC teachers;
```

## 二、后端启动

### 1. 确认目录结构

确保以下目录存在：
```
D:\job\job_project\
├── avatar/              ← 头像存储目录（已自动创建）
├── src/
│   └── main/
│       ├── java/
│       └── resources/
│           └── application.yml
└── ...
```

### 2. 启动后端

```bash
# 进入后端项目目录
cd D:\job\job_project

# 使用Maven启动
mvn spring-boot:run

# 或使用IDE运行 JobProjectApplication.java
```

### 3. 验证后端启动

访问：http://localhost:8080
确认无报错信息

## 三、前端启动

### 1. 安装依赖（首次运行）

```bash
cd D:\job\job-platform
npm install
```

### 2. 启动前端

```bash
npm run serve
```

### 3. 访问前端

打开浏览器访问：http://localhost:8081

## 四、功能测试

### 1. 登录系统

- **学生账号**: 239990517 / 密码: 990517
- **教师账号**: T20250001 / 密码: 250001

### 2. 访问个人中心

1. 登录后，点击右上角用户名
2. 选择"个人中心"
3. 进入个人信息页面

### 3. 测试功能

#### 测试头像上传
1. 点击头像区域
2. 选择图片文件（JPG/PNG，小于2MB）
3. 上传成功后刷新页面查看

#### 测试信息修改
1. 修改姓名、手机号、邮箱等信息
2. 点击"保存修改"
3. 刷新页面验证修改成功

#### 测试密码修改
1. 点击"修改密码"按钮
2. 跳转到修改密码页面
3. 输入当前密码和新密码
4. 提交修改

## 五、API接口测试

### 使用Postman或curl测试

#### 1. 登录获取Session

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"accountNo":"239990517","role":"","password":"990517"}' \
  -c cookies.txt
```

#### 2. 获取个人信息

```bash
curl -X GET http://localhost:8080/api/profile/me \
  -b cookies.txt
```

#### 3. 更新个人信息

```bash
curl -X PUT http://localhost:8080/api/profile/me \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{
    "name": "张三",
    "mobile": "13800138000",
    "email": "test@example.com"
  }'
```

#### 4. 上传头像

```bash
curl -X POST http://localhost:8080/api/profile/avatar \
  -F "file=@/path/to/avatar.jpg" \
  -b cookies.txt
```

#### 5. 访问头像

```
http://localhost:8080/avatar/1_1234567890.jpg
```

## 六、常见问题

### 问题1：头像上传失败

**原因**：avatar目录不存在或没有写入权限

**解决**：
```bash
cd D:\job\job_project
mkdir avatar
# 确保目录有读写权限
```

### 问题2：头像无法显示

**原因**：
1. 文件路径配置错误
2. 静态资源映射未生效

**解决**：
1. 检查 `application.yml` 中的 `file.upload.avatar-dir` 配置
2. 确认 `FileUploadConfig.java` 已被Spring加载
3. 重启后端服务

### 问题3：跨域请求失败

**原因**：CORS配置问题

**解决**：
确认 `CorsConfig.java` 中已配置：
```java
.allowedOriginPatterns("*")
.allowCredentials(true)
```

### 问题4：Session失效

**原因**：
1. 前端未配置withCredentials
2. 后端Session超时

**解决**：
1. 确认前端axios配置了cookie携带
2. 检查Spring Session配置

### 问题5：文件大小限制

**原因**：默认限制为2MB

**解决**：
修改 `ProfileServiceImpl.java` 中的大小限制：
```java
if (file.getSize() > 5 * 1024 * 1024) { // 改为5MB
    throw BizException.of(ErrorCode.INVALID_PARAM, "图片大小不能超过5MB");
}
```

## 七、目录结构总览

### 后端新增文件

```
D:\job\job_project\
├── avatar/                                          (头像存储目录)
├── sql/
│   └── add_avatar_field.sql                        (数据库更新脚本)
├── src/main/java/com/job/job_project/
│   ├── config/
│   │   └── FileUploadConfig.java                  (文件上传配置)
│   └── user/
│       ├── entity/
│       │   ├── Student.java                       (学生实体 - 新增)
│       │   └── Teacher.java                       (教师实体 - 更新)
│       ├── mapper/
│       │   └── StudentMapper.java                 (学生Mapper - 新增)
│       ├── dto/
│       │   ├── ProfileResp.java                   (个人信息响应)
│       │   └── UpdateProfileRequest.java          (更新请求)
│       ├── service/
│       │   ├── ProfileService.java                (服务接口)
│       │   └── impl/
│       │       └── ProfileServiceImpl.java        (服务实现)
│       └── controller/
│           └── ProfileController.java             (控制器)
└── README_PROFILE.md                               (功能说明文档)
```

### 前端新增文件

```
D:\job\job-platform\
├── src/
│   ├── api/
│   │   └── profile.js                             (个人信息API)
│   ├── views/
│   │   └── UserProfile.vue                        (个人中心页面)
│   ├── components/
│   │   └── AppHeader.vue                          (更新：个人中心入口)
│   └── router/
│       └── index.js                               (更新：添加路由)
└── ...
```

## 八、功能清单

### ✅ 已实现功能

- [x] 查看个人信息（学生/教师）
- [x] 修改个人信息（姓名、手机、邮箱等）
- [x] 上传头像（JPG/PNG，2MB限制）
- [x] 头像实时预览
- [x] 表单验证（手机号、邮箱格式）
- [x] 权限控制（基于Session）
- [x] 响应式设计（移动端适配）
- [x] 导航栏集成（个人中心入口）

### 📋 待优化功能

- [ ] 图片裁剪功能
- [ ] 头像缩略图生成
- [ ] 图片压缩处理
- [ ] 批量导入用户信息
- [ ] 信息修改审核流程
- [ ] 历史记录查看

## 九、部署注意事项

### 生产环境配置

1. **使用云存储服务**
   - 阿里云OSS
   - 腾讯云COS
   - 七牛云

2. **配置CDN加速**
   ```yaml
   file:
     upload:
       avatar-dir: /data/avatars
       cdn-domain: https://cdn.example.com
   ```

3. **数据库连接池**
   ```yaml
   spring:
     datasource:
       hikari:
         maximum-pool-size: 20
         minimum-idle: 5
   ```

4. **日志配置**
   ```yaml
   logging:
     level:
       com.job.job_project: INFO
     file:
       name: logs/job-project.log
   ```

## 十、维护建议

1. **定期清理未使用的头像文件**
2. **监控磁盘空间使用**
3. **备份用户数据**
4. **审计日志记录**
5. **性能监控和优化**

## 联系支持

如遇到问题，请查看：
- 后端日志：`logs/job-project.log`
- 前端控制台：浏览器开发者工具
- 数据库日志：MySQL错误日志
