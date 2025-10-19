# 个人信息管理 - 权限控制说明

## 权限矩阵

| 功能 | 学生 | 普通教师 | 管理员 | 说明 |
|------|------|---------|--------|------|
| **查看个人信息** | ✅ | ✅ | ✅ | 所有用户可查看自己的信息 |
| **上传头像** | ✅ | ✅ | ✅ | 所有用户可上传/更换头像 |
| **修改姓名** | ❌ | ❌ | ✅ | 仅管理员可修改 |
| **修改手机号** | ✅ | ✅ | ✅ | 所有用户可修改 |
| **修改邮箱** | ✅ | ✅ | ✅ | 所有用户可修改 |
| **修改专业** | ❌ | - | ✅ | 学生不可修改，管理员可修改 |
| **修改班级** | ❌ | - | ✅ | 学生不可修改，管理员可修改 |
| **修改学院/部门** | ❌ | ❌ | ❌ | 所有人不可修改（由系统管理） |

## 详细说明

### 1. 学生权限

#### 可修改字段
- ✅ 手机号 (`mobile`)
- ✅ 邮箱 (`email`)
- ✅ 头像 (`avatar`)

#### 不可修改字段
- ❌ 姓名 (`name`) - 应从教务系统同步
- ❌ 学号 (`studentNo`) - 唯一标识，不可修改
- ❌ 学院/部门 (`department`) - 由教务系统管理
- ❌ 专业 (`major`) - 由教务系统管理
- ❌ 班级 (`className`) - 由教务系统管理

#### 设计理由
学生的基本学籍信息（姓名、学号、专业、班级等）应由教务系统统一管理，学生只能修改联系方式，确保学籍数据的准确性和一致性。

### 2. 普通教师权限

#### 可修改字段
- ✅ 手机号 (`mobile`)
- ✅ 邮箱 (`email`)
- ✅ 头像 (`avatar`)

#### 不可修改字段
- ❌ 姓名 (`name`) - 应从人事系统同步
- ❌ 工号 (`teacherNo`) - 唯一标识，不可修改
- ❌ 学院/部门 (`department`) - 由人事系统管理

#### 设计理由
教师的人事信息（姓名、工号、部门等）应由人事系统统一管理，教师只能修改联系方式，确保人事数据的准确性。

### 3. 管理员权限

#### 可修改字段
- ✅ 姓名 (`name`)
- ✅ 手机号 (`mobile`)
- ✅ 邮箱 (`email`)
- ✅ 头像 (`avatar`)

#### 不可修改字段
- ❌ 账号 (`accountNo`) - 唯一标识，不可修改
- ❌ 角色 (`role`) - 系统权限控制，不可修改
- ❌ 学院/部门 (`department`) - 由系统管理

#### 设计理由
管理员拥有更高权限，可以修改基本信息，但账号、角色等核心字段仍需系统级别控制。

## 前端权限实现

### UI层面
```javascript
// 根据用户角色和身份控制字段是否可编辑
const canEditBasicInfo = computed(() => {
  return profile.value.role === 'teacher' && profile.value.isAdmin === true;
});
```

### 表单提交
```javascript
// 根据权限过滤提交的字段
let submitData;
if (canEditBasicInfo.value) {
  // 管理员可以修改全部
  submitData = { ...form.value };
} else {
  // 学生和普通教师只能修改手机和邮箱
  submitData = {
    mobile: form.value.mobile,
    email: form.value.email
  };
}
```

### 字段禁用
```vue
<input 
  type="text" 
  v-model="form.name" 
  :disabled="!canEditBasicInfo"
/>
```

### 权限提示
当用户没有编辑权限时，显示提示信息：
- 学生：「学生只能修改手机号和邮箱」
- 普通教师：「教师只能修改手机号和邮箱，如需修改其他信息请联系管理员」

## 后端权限实现

### Service层验证

```java
@Override
public void updateProfile(Long userId, String role, UpdateProfileRequest request) {
    if ("student".equals(role)) {
        // 学生只能修改手机号和邮箱
        LambdaUpdateWrapper<Student> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        
        if (request.getMobile() != null) {
            wrapper.set(Student::getMobile, request.getMobile());
        }
        if (request.getEmail() != null) {
            wrapper.set(Student::getEmail, request.getEmail());
        }
        
        studentMapper.update(null, wrapper);
        
    } else if ("teacher".equals(role)) {
        // 检查是否是管理员
        Teacher teacher = teacherMapper.selectById(userId);
        boolean isAdmin = teacher.getIsSuperAdmin() == 1;
        
        LambdaUpdateWrapper<Teacher> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Teacher::getUserId, userId);
        
        if (isAdmin) {
            // 管理员可以修改全部
            if (request.getName() != null) {
                wrapper.set(Teacher::getName, request.getName());
            }
            if (request.getMobile() != null) {
                wrapper.set(Teacher::getMobile, request.getMobile());
            }
            if (request.getEmail() != null) {
                wrapper.set(Teacher::getEmail, request.getEmail());
            }
        } else {
            // 普通教师只能修改手机和邮箱
            if (request.getMobile() != null) {
                wrapper.set(Teacher::getMobile, request.getMobile());
            }
            if (request.getEmail() != null) {
                wrapper.set(Teacher::getEmail, request.getEmail());
            }
        }
        
        teacherMapper.update(null, wrapper);
    }
}
```

## 安全性说明

### 1. 双重验证
- **前端验证**：禁用输入框，过滤提交数据
- **后端验证**：忽略未授权的字段修改请求

### 2. Session控制
所有API接口都需要登录才能访问，通过Session验证用户身份。

### 3. 字段白名单
后端只处理允许修改的字段，即使前端绕过验证，后端也会忽略未授权的字段。

### 4. 数据库约束
- 账号、学号、工号等关键字段设置为唯一索引
- 使用外键约束维护数据完整性

## 测试场景

### 场景1：学生修改信息
1. 登录学生账号（239990517）
2. 进入个人中心
3. **可以修改**：手机号、邮箱
4. **不可修改**：姓名、专业、班级（字段显示为禁用状态）
5. 提交时只会更新手机号和邮箱

### 场景2：普通教师修改信息
1. 登录普通教师账号
2. 进入个人中心
3. **可以修改**：手机号、邮箱
4. **不可修改**：姓名、部门（字段显示为禁用状态）
5. 提交时只会更新手机号和邮箱

### 场景3：管理员修改信息
1. 登录管理员账号（T20250001）
2. 进入个人中心
3. **可以修改**：姓名、手机号、邮箱
4. **不可修改**：账号、部门
5. 提交时会更新所有允许的字段

### 场景4：前端绕过验证
1. 用户通过浏览器开发者工具修改前端代码
2. 强制提交不允许修改的字段
3. **后端拒绝**：只处理白名单中的字段，忽略其他字段

## 扩展建议

### 1. 审批流程
如需修改姓名等关键信息，可以实现审批流程：
- 用户提交修改申请
- 管理员审核
- 审核通过后生效

### 2. 操作日志
记录所有信息修改操作：
- 修改时间
- 修改人
- 修改前后的值
- 操作IP

### 3. 字段级权限
实现更细粒度的权限控制：
- 特定角色可以修改特定字段
- 时间段限制（如注册季可修改，其他时间不可修改）

### 4. 批量管理
管理员可以批量修改学生/教师信息：
- Excel导入
- 批量更新
- 数据校验

## 常见问题

### Q1：学生为什么不能修改姓名？
**A**：姓名是学籍管理的核心数据，应由教务系统统一管理。如需修改，请联系教务处通过正式流程处理。

### Q2：如何修改专业或班级？
**A**：学生不能自行修改专业和班级。如有需求，请：
1. 联系辅导员或教务老师
2. 提交转专业/转班申请
3. 审批通过后由管理员在系统中修改

### Q3：管理员能修改所有人的信息吗？
**A**：当前版本管理员只能修改自己的信息。如需管理其他用户，需要开发独立的用户管理模块。

### Q4：如何区分管理员和普通教师？
**A**：通过 `teachers` 表的 `is_super_admin` 字段区分：
- `is_super_admin = 1`：管理员
- `is_super_admin = 0`：普通教师

## 总结

通过前后端双重权限控制，确保：
1. ✅ 用户只能修改被授权的字段
2. ✅ 核心数据由系统统一管理
3. ✅ 防止恶意篡改个人信息
4. ✅ 保持数据一致性和准确性
