# 用户个人信息管理功能

## 功能说明

本功能为用户（学生和教师/管理员）提供了完整的个人信息管理能力，包括：

1. **查看个人信息** - 显示账号、角色、姓名、联系方式等
2. **修改个人信息** - 更新姓名、手机号、邮箱等
3. **上传头像** - 支持JPG/PNG格式，最大2MB
4. **修改密码入口** - 跳转到修改密码页面

## 数据库变更

### 1. 执行SQL脚本

运行 `sql/add_avatar_field.sql` 文件：

```sql
-- 为 students 和 teachers 表添加头像字段
USE job_project;

-- 添加学生头像字段
ALTER TABLE `students` 
ADD COLUMN `avatar` VARCHAR(255) NULL COMMENT '头像文件路径' AFTER `email`;

-- 添加教师头像字段  
ALTER TABLE `teachers`
ADD COLUMN `avatar` VARCHAR(255) NULL COMMENT '头像文件路径' AFTER `is_super_admin`;

-- 添加教师的手机和邮箱字段（与学生保持一致）
ALTER TABLE `teachers`
ADD COLUMN `mobile` VARCHAR(20) NULL COMMENT '手机号' AFTER `department`,
ADD COLUMN `email` VARCHAR(128) NULL COMMENT '邮箱' AFTER `mobile`;
```

### 2. 创建头像存储目录

在后端项目根目录创建 `avatar` 文件夹：

```bash
# Windows
mkdir avatar

# Linux/Mac
mkdir -p avatar
```

## 后端实现

### 新增文件

1. **Entity**
   - `Student.java` - 学生实体类（新增avatar字段）
   - `Teacher.java` - 教师实体类（新增avatar、mobile、email字段）

2. **Mapper**
   - `StudentMapper.java` - 学生数据访问层

3. **DTO**
   - `ProfileResp.java` - 个人信息响应对象
   - `UpdateProfileRequest.java` - 更新个人信息请求对象

4. **Service**
   - `ProfileService.java` - 个人信息服务接口
   - `ProfileServiceImpl.java` - 个人信息服务实现

5. **Controller**
   - `ProfileController.java` - 个人信息控制器

6. **Config**
   - `FileUploadConfig.java` - 文件上传配置

### API接口

#### 1. 获取个人信息
```
GET /api/profile/me
```
**响应示例：**
```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "userId": 1,
    "accountNo": "239990517",
    "role": "student",
    "name": "刘宇",
    "department": "大数据与人工智能学院",
    "mobile": "19978657752",
    "email": "raynliu2005@gmail.com",
    "avatar": "/avatar/1_1234567890.jpg",
    "major": "数据科学与大数据技术",
    "className": "23大数据技术3班"
  }
}
```

#### 2. 更新个人信息
```
PUT /api/profile/me
Content-Type: application/json

{
  "name": "刘宇",
  "mobile": "19978657752",
  "email": "raynliu2005@gmail.com",
  "major": "数据科学与大数据技术",
  "className": "23大数据技术3班"
}
```

#### 3. 上传头像
```
POST /api/profile/avatar
Content-Type: multipart/form-data

file: [binary data]
```
**响应示例：**
```json
{
  "code": 0,
  "message": "头像上传成功",
  "data": "/avatar/1_1234567890.jpg"
}
```

#### 4. 访问头像
```
GET /avatar/{filename}
```

## 前端实现

### 新增文件

1. **API**
   - `src/api/profile.js` - 个人信息API接口

2. **Views**
   - `src/views/UserProfile.vue` - 个人信息页面

3. **Router**
   - 更新 `src/router/index.js` - 添加 `/profile` 路由

4. **Components**
   - 更新 `src/components/AppHeader.vue` - 将"修改密码"改为"个人中心"

### 页面路由

- **个人中心页面**: `/profile`
- **修改密码页面**: `/change-password`

### 功能特性

1. **头像上传**
   - 支持点击头像区域选择文件
   - 实时预览上传后的头像
   - 图片格式验证（JPG/PNG）
   - 文件大小限制（2MB）

2. **表单验证**
   - 手机号格式验证（11位，1开头）
   - 邮箱格式验证

3. **权限控制**
   - 基于Session的身份验证
   - 只能查看/修改自己的信息

4. **响应式设计**
   - 移动端自适应布局
   - 触摸友好的交互

## 使用流程

### 学生端

1. 登录系统
2. 点击右上角用户名，选择"个人中心"
3. 查看/修改个人信息
4. 上传头像
5. 点击"修改密码"可跳转到修改密码页面

### 教师/管理员端

1. 登录系统
2. 点击右上角用户名，选择"个人中心"
3. 查看/修改个人信息（姓名、手机、邮箱）
4. 上传头像

## 配置说明

### application.yml

```yaml
# 文件上传配置
file:
  upload:
    avatar-dir: avatar  # 头像存储目录
```

### 头像访问路径

- **存储路径**: `{project-root}/avatar/`
- **访问URL**: `http://localhost:8080/avatar/{filename}`

## 注意事项

1. **头像存储目录必须存在**，否则上传会失败
2. **头像文件命名规则**: `{userId}_{timestamp}.{extension}`
3. **旧头像不会自动删除**，需要手动清理或实现定时任务
4. **生产环境建议**：
   - 使用云存储服务（OSS/COS等）
   - 配置CDN加速
   - 实现图片压缩和尺寸限制
5. **安全性**：
   - 所有接口都需要登录才能访问
   - 用户只能修改自己的信息
   - 文件类型和大小都有严格限制

## 测试建议

1. **功能测试**
   - 测试头像上传（正常文件、超大文件、非图片文件）
   - 测试信息更新（空值、格式错误）
   - 测试权限控制（未登录访问）

2. **兼容性测试**
   - 不同浏览器（Chrome、Firefox、Safari、Edge）
   - 移动端浏览器
   - 不同屏幕尺寸

3. **性能测试**
   - 大文件上传
   - 并发上传

## 后续优化建议

1. **功能增强**
   - 图片裁剪功能
   - 头像模板选择
   - 批量导入用户信息
   - 信息修改审核流程

2. **性能优化**
   - 图片自动压缩
   - 缩略图生成
   - CDN集成
   - 懒加载优化

3. **安全加固**
   - 图片病毒扫描
   - 防止恶意文件上传
   - 限流和防刷

4. **用户体验**
   - 拖拽上传
   - 进度条显示
   - 批量编辑
   - 历史记录
