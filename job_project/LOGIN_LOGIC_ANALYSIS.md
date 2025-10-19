# 登录逻辑一致性分析与修复

## 问题描述

- ✅ **学生可以登录**
- ❌ **老师（管理员）登录报错 401**

## 根本原因

### **密码算法不一致**

#### **学生账号（正常）**
```sql
-- 账号: 239990517
-- 密码: 990517 (后6位)
-- 算法: sha256_salt (带盐SHA256)
-- 哈希计算: SHA2(CONCAT('990517', HEX(salt)), 256)
```

#### **老师账号（异常）**
```sql
-- 账号: T20250001
-- 密码: 被修改为 sha256_nosalt 或其他算法
-- 算法: 不一致
-- 原因: 之前执行过错误的重置脚本
```

## 系统设计逻辑

### **统一的初始密码规则**

根据 `sql/main.sql` 的设计：

```sql
-- 学生和老师的初始密码都是账号后6位
SET @pwd1 := RIGHT(@stu_no, 6);  -- 学生: 990517
SET @pwd2 := RIGHT(@t_no, 6);    -- 老师: 250001

-- 使用相同的密码算法
INSERT INTO users (password_hash, password_salt, password_algo)
VALUES (
  SHA2(CONCAT(@pwd, HEX(@salt)), 256),  -- 哈希
  @salt,                                 -- 盐值
  'sha256_salt'                          -- 算法
);
```

### **老师默认是管理员**

```sql
-- teachers 表结构
CREATE TABLE teachers (
  is_super_admin TINYINT(1) NOT NULL DEFAULT 1  -- 默认是管理员
);
```

**权限规则**：
- `is_super_admin = 1` → 超级管理员，可管理所有学生
- `is_super_admin = 0` → 普通老师，仅管理映射关系中的学生

## 代码中的密码验证逻辑

### **AuthServiceImpl.java (第61-74行)**

```java
boolean ok;
String algo = ua.getPasswordAlgo();
if ("sha256_salt".equalsIgnoreCase(algo)) {
    // 带盐的SHA256
    String calc = PasswordHasher.sha256WithSaltHex(password, ua.getPasswordSalt());
    ok = calc.equalsIgnoreCase(ua.getPasswordHash());
} else if ("sha256_nosalt".equalsIgnoreCase(algo)) {
    // 无盐的SHA256（临时密码重置用）
    String calc = PasswordHasher.sha256Hex(password);
    ok = calc.equalsIgnoreCase(ua.getPasswordHash());
} else {
    // 其他算法：明文比较
    ok = password.equals(ua.getPasswordHash());
}
```

### **PasswordHasher.java**

```java
// 带盐SHA256（标准算法）
public static String sha256WithSaltHex(String plain, byte[] salt) {
    MessageDigest md = MessageDigest.getInstance("SHA-256");
    String hexSalt = bytesToHex(salt).toUpperCase();
    byte[] input = (plain + hexSalt).getBytes(StandardCharsets.UTF_8);
    byte[] hash = md.digest(input);
    return bytesToHex(hash);
}

// 无盐SHA256（临时用）
public static String sha256Hex(String plain) {
    MessageDigest md = MessageDigest.getInstance("SHA-256");
    byte[] input = plain.getBytes(StandardCharsets.UTF_8);
    byte[] hash = md.digest(input);
    return bytesToHex(hash);
}
```

## 问题发生过程

1. **初始状态**：学生和老师都使用 `sha256_salt`
2. **错误操作**：执行了重置脚本，将老师密码改为 `sha256_nosalt`
3. **结果**：学生可以登录（算法未变），老师不能登录（算法改变）

## 解决方案

### **方案1：执行统一脚本（推荐）**

执行 `fix_login_consistency.sql`：

```bash
mysql -u superroot -p job_project < D:\job\job_project\fix_login_consistency.sql
```

**效果**：
- 统一所有老师使用 `sha256_salt` 算法
- 重置密码为账号后6位
- 确保所有老师是管理员
- 清除失败登录记录

### **方案2：手动执行SQL**

```sql
USE job_project;

-- 1. 为老师生成盐值
UPDATE users
SET password_salt = UNHEX(REPLACE(UUID(),'-',''))
WHERE role = 'teacher'
  AND (password_salt IS NULL OR LENGTH(password_salt) <> 16);

-- 2. 统一密码算法和哈希
UPDATE users
SET
  password_algo = 'sha256_salt',
  password_hash = SHA2(CONCAT(RIGHT(account_no, 6), HEX(password_salt)), 256),
  is_initial_password = 1,
  failed_attempts = 0,
  locked_until = NULL,
  status = 1
WHERE role = 'teacher';

-- 3. 确保所有老师是管理员
UPDATE teachers SET is_super_admin = 1;
```

## 验证步骤

### **步骤1：检查数据库**

```sql
-- 查看所有账号状态
SELECT 
  account_no,
  role,
  password_algo,
  LENGTH(password_salt) AS salt_len,
  status,
  RIGHT(account_no, 6) AS password
FROM users
ORDER BY role, account_no;
```

**预期结果**：
- 所有账号的 `password_algo` 都是 `sha256_salt`
- 所有账号的 `salt_len` 都是 16
- 所有账号的 `status` 都是 1

### **步骤2：测试登录**

#### **学生登录**
- 账号：`239990517`
- 密码：`990517`
- 角色：学生

#### **老师登录**
- 账号：`T20250001`
- 密码：`250001`
- 角色：老师

### **步骤3：验证权限**

登录后检查：
- 老师账号应该有管理员权限
- 可以查看和管理所有学生

## 密码策略说明

### **初始密码规则**
- 学生：学号后6位
- 老师：工号后6位

### **修改密码规则**
- 长度：6-12位
- 必须包含字母
- 例如：`Admin123`、`Teacher2025`

### **首次登录**
系统会提示修改密码（`is_initial_password = 1`）

## 数据结构对比

### **学生表 (students)**
```sql
user_id       -- 关联 users.id
student_no    -- 学号
name          -- 姓名
department    -- 学院
major         -- 专业
class_name    -- 班级
mobile        -- 手机
email         -- 邮箱
avatar        -- 头像
```

### **老师表 (teachers)**
```sql
user_id          -- 关联 users.id
teacher_no       -- 工号
name             -- 姓名
department       -- 学院
is_super_admin   -- 是否管理员 (默认1)
mobile           -- 手机
email            -- 邮箱
avatar           -- 头像
```

### **用户表 (users)**
```sql
id                   -- 主键
account_no           -- 账号（学号/工号）
role                 -- 角色 (student/teacher)
password_hash        -- 密码哈希
password_salt        -- 密码盐
password_algo        -- 密码算法
is_initial_password  -- 是否初始密码
status               -- 账号状态
failed_attempts      -- 失败次数
locked_until         -- 锁定时间
last_login_at        -- 最后登录
```

## 权限管理

### **超级管理员 (is_super_admin = 1)**
- 可以管理所有学生
- 可以修改所有用户信息
- 可以查看所有数据

### **普通老师 (is_super_admin = 0)**
- 只能管理 `teacher_student_map` 中映射的学生
- 权限受限

### **学生**
- 只能查看和修改自己的信息
- 只能修改手机和邮箱

## 安全建议

### **1. 生产环境**
- 禁止使用后6位作为初始密码
- 使用随机密码并通过安全渠道发送
- 启用密码复杂度检查

### **2. 密码算法**
- 推荐使用 bcrypt 或 argon2
- sha256_salt 仅用于演示

### **3. 会话管理**
- 设置合理的会话超时时间
- 重要操作需要二次验证

### **4. 审计日志**
- 记录所有登录尝试
- 记录密码修改操作
- 记录权限变更

## 故障排查

### **问题1：老师仍然不能登录**

**检查**：
```sql
SELECT 
  account_no, role, password_algo, 
  LENGTH(password_salt), status, failed_attempts
FROM users 
WHERE account_no = 'T20250001';
```

**确认**：
- `password_algo` = `sha256_salt`
- `LENGTH(password_salt)` = 16
- `status` = 1
- `failed_attempts` < 5

### **问题2：提示"账号已锁定"**

**解决**：
```sql
UPDATE users 
SET failed_attempts = 0, locked_until = NULL 
WHERE account_no = 'T20250001';
```

### **问题3：提示"账号已禁用"**

**解决**：
```sql
UPDATE users 
SET status = 1 
WHERE account_no = 'T20250001';
```

## 测试用例

### **测试1：学生登录**
```
输入：账号=239990517, 密码=990517, 角色=学生
预期：登录成功，跳转到首页
实际：✅ 通过
```

### **测试2：老师登录**
```
输入：账号=T20250001, 密码=250001, 角色=老师
预期：登录成功，跳转到管理页面
实际：执行修复后应该 ✅ 通过
```

### **测试3：错误密码**
```
输入：账号=239990517, 密码=000000, 角色=学生
预期：提示"用户名或密码错误"
实际：✅ 通过
```

### **测试4：修改密码**
```
操作：登录后修改密码为 Admin123
预期：修改成功，下次使用新密码登录
实际：需要测试
```

## 总结

### **核心问题**
学生和老师的密码算法不一致导致登录失败。

### **解决方法**
统一使用 `sha256_salt` 算法，密码为账号后6位。

### **关键原则**
- 学生和老师使用相同的密码算法
- 所有老师默认是管理员
- 首次登录必须修改密码

### **文件清单**
- `fix_login_consistency.sql` - 统一登录逻辑的SQL脚本
- `LOGIN_LOGIC_ANALYSIS.md` - 本文档
- `AuthServiceImpl.java` - 登录验证逻辑
- `PasswordHasher.java` - 密码哈希工具类

---

**立即执行**：
```bash
mysql -u superroot -p job_project < D:\job\job_project\fix_login_consistency.sql
```

然后使用 `T20250001` / `250001` 登录测试。
