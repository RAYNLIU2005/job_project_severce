# 头像目录迁移指南

## 概述

将头像存储目录从外部目录 `D:\job\avatar` 迁移到项目内部 `D:\job\job_project\avatar`。

## 迁移的好处

### ✅ **便于管理**
- 所有项目文件集中在一起
- 避免外部依赖

### ✅ **便于部署**
- 打包时可以一起部署
- 减少配置复杂度

### ✅ **便于版本控制**
- .gitignore 统一管理
- 目录结构清晰

### ✅ **便于备份**
- 备份项目即备份了所有数据
- 迁移服务器更简单

## 已完成的修改

### **1. 配置文件优化**
✅ `FileUploadConfig.java` - 智能路径解析
- 自动将相对路径转换为项目根目录的绝对路径
- 启动时打印实际存储路径
- 兼容绝对路径和相对路径

### **2. .gitignore 更新**
✅ 添加了忽略规则：
```gitignore
### Upload files ###
avatar/
uploads/
```

### **3. 迁移脚本**
✅ `migrate_avatar.ps1` - PowerShell迁移工具
- 自动检测源目录和目标目录
- 显示文件列表和统计
- 安全的复制操作
- 可选的原目录清理

## 迁移步骤

### **步骤1：停止后端服务**
在 IDEA 中停止运行，或在终端按 `Ctrl+C`

### **步骤2：执行迁移脚本**

#### **方法A：使用PowerShell脚本（推荐）**
```powershell
cd D:\job\job_project
.\migrate_avatar.ps1
```

按照提示操作：
1. 查看文件列表
2. 确认迁移（输入 Y）
3. 等待复制完成
4. 选择是否删除原目录（输入 Y）

#### **方法B：手动复制**
```powershell
# 如果 D:\job\avatar 存在
if (Test-Path "D:\job\avatar") {
    # 复制所有文件到项目内
    Copy-Item -Path "D:\job\avatar\*" -Destination "D:\job\job_project\avatar" -Recurse -Force
    Write-Host "复制完成！"
}
```

### **步骤3：验证迁移**

检查目标目录：
```powershell
Get-ChildItem "D:\job\job_project\avatar"
```

应该看到所有头像文件（例如：`1_1760862584900.jpg`）

### **步骤4：重启后端服务**

在 IDEA 中重新启动项目

### **步骤5：检查启动日志**

查看控制台输出，应该看到：
```
头像存储路径配置为: D:\job\job_project\avatar
```

### **步骤6：测试功能**

1. 访问 `http://localhost:8080/login`
2. 登录系统
3. 进入个人中心
4. **检查现有头像是否正常显示**
5. **尝试上传新头像**
6. **刷新页面，确认新头像显示正常**

## 目录结构

迁移后的项目结构：

```
D:\job\job_project\
├── src\
│   ├── main\
│   │   ├── java\
│   │   └── resources\
│   └── test\
├── avatar\                    ← 头像存储目录（新）
│   ├── 1_1760862584900.jpg   ← 用户头像文件
│   ├── 2_1760863245678.jpg
│   └── ...
├── target\
├── pom.xml
├── .gitignore                 ← 已更新
├── migrate_avatar.ps1         ← 迁移脚本
└── AVATAR_MIGRATION_GUIDE.md  ← 本文档
```

## 配置说明

### **application.yml**
```yaml
file:
  upload:
    avatar-dir: avatar  # 相对路径，自动解析为 D:\job\job_project\avatar
```

### **如果需要自定义路径**

可以使用绝对路径：
```yaml
file:
  upload:
    avatar-dir: D:/custom/avatar  # 自定义绝对路径
```

或者相对路径：
```yaml
file:
  upload:
    avatar-dir: upload/avatar  # 会解析为 D:\job\job_project\upload\avatar
```

## 路径解析逻辑

`FileUploadConfig.java` 中的逻辑：

```java
if (avatarFile.isAbsolute()) {
    // 配置的是绝对路径 → 直接使用
    absolutePath = avatarDir;
} else {
    // 配置的是相对路径 → 相对于项目根目录
    String projectRoot = System.getProperty("user.dir");
    absolutePath = Paths.get(projectRoot, avatarDir).toString();
}
```

### **项目根目录判断**
- **IDEA运行**: `System.getProperty("user.dir")` = `D:\job\job_project`
- **命令行运行**: 当前工作目录（通常也是项目根目录）
- **打包部署**: JAR包所在目录

## 故障排查

### **问题1：头像不显示**

**检查**：
1. 文件是否存在：`D:\job\job_project\avatar\1_xxx.jpg`
2. 启动日志中的路径配置
3. 浏览器控制台是否有404错误

**解决**：
```powershell
# 检查文件是否存在
Test-Path "D:\job\job_project\avatar\1_1760862584900.jpg"

# 查看所有头像文件
Get-ChildItem "D:\job\job_project\avatar"
```

### **问题2：上传失败**

**检查**：
1. 目录是否有写入权限
2. 磁盘空间是否足够
3. 文件大小是否超过2MB

**解决**：
```powershell
# 检查目录权限
Get-Acl "D:\job\job_project\avatar" | Format-List

# 创建目录（如果不存在）
New-Item -ItemType Directory -Path "D:\job\job_project\avatar" -Force
```

### **问题3：路径配置错误**

**症状**：启动日志显示意外的路径

**解决**：
1. 检查 `application.yml` 配置
2. 查看启动日志中的路径
3. 修改配置后重启

### **问题4：Git提交了头像文件**

**解决**：
```bash
# 从Git中移除avatar目录（保留本地文件）
git rm -r --cached avatar/

# 提交变更
git commit -m "Remove avatar directory from Git"
```

## 数据库注意事项

### **头像URL格式**

数据库中存储的是相对URL：
```
/avatar/1_1760862584900.jpg
```

**不是**绝对路径：
```
D:\job\job_project\avatar\1_1760862584900.jpg  ❌ 错误
```

### **如果需要修改已有数据**

如果之前存储的是绝对路径，需要修正：
```sql
-- 查看当前格式
SELECT avatar FROM students LIMIT 5;

-- 如果是绝对路径，修正为相对URL
UPDATE students 
SET avatar = CONCAT('/avatar/', SUBSTRING_INDEX(avatar, '/', -1))
WHERE avatar LIKE 'D:%' OR avatar LIKE '%avatar%';

UPDATE teachers 
SET avatar = CONCAT('/avatar/', SUBSTRING_INDEX(avatar, '/', -1))
WHERE avatar LIKE 'D:%' OR avatar LIKE '%avatar%';
```

## 部署到生产环境

### **方法1：项目内部部署（推荐）**

```yaml
# application-prod.yml
file:
  upload:
    avatar-dir: avatar  # 相对路径
```

部署时：
```bash
# 上传avatar目录
scp -r avatar/ user@server:/opt/job_project/

# 启动应用
java -jar job_project.jar
```

### **方法2：外部存储**

```yaml
# application-prod.yml
file:
  upload:
    avatar-dir: /data/uploads/avatar  # 绝对路径
```

确保目录存在且有权限：
```bash
mkdir -p /data/uploads/avatar
chown -R appuser:appuser /data/uploads
```

### **方法3：对象存储（未来优化）**

可以考虑使用：
- 阿里云OSS
- 腾讯云COS
- MinIO（自建）

## 备份策略

### **定期备份**

```powershell
# Windows备份脚本
$date = Get-Date -Format "yyyyMMdd_HHmmss"
$backupDir = "D:\backups\avatar_$date"
Copy-Item -Path "D:\job\job_project\avatar" -Destination $backupDir -Recurse
Write-Host "备份完成: $backupDir"
```

### **Linux备份脚本**

```bash
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/backup/avatar_$DATE"
tar -czf "$BACKUP_DIR.tar.gz" /opt/job_project/avatar
echo "备份完成: $BACKUP_DIR.tar.gz"
```

## 性能优化建议

### **1. 定期清理**
定期删除不再使用的头像文件：
```sql
-- 查找数据库中引用的所有头像
SELECT DISTINCT avatar FROM students WHERE avatar IS NOT NULL
UNION
SELECT DISTINCT avatar FROM teachers WHERE avatar IS NOT NULL;

-- 对比avatar目录中的文件，删除未引用的文件
```

### **2. 文件命名优化**
当前格式：`userId_timestamp.ext`
- 便于查找用户的所有头像
- 便于清理过期头像

### **3. 图片压缩**
上传时自动压缩：
- 限制尺寸：400x400px
- 压缩质量：85%
- 格式转换：统一为JPG

## 迁移检查清单

- [ ] 停止后端服务
- [ ] 执行迁移脚本或手动复制文件
- [ ] 验证文件已复制到 `D:\job\job_project\avatar`
- [ ] 重启后端服务
- [ ] 检查启动日志中的路径配置
- [ ] 测试现有头像显示
- [ ] 测试上传新头像
- [ ] 删除原目录 `D:\job\avatar`（可选）
- [ ] 提交代码变更到Git

## 相关文件

- `src/main/java/com/job/job_project/config/FileUploadConfig.java` - 路径配置
- `src/main/java/com/job/job_project/user/service/impl/ProfileServiceImpl.java` - 上传逻辑
- `src/main/resources/application.yml` - 配置文件
- `.gitignore` - Git忽略规则
- `migrate_avatar.ps1` - 迁移脚本

## 技术支持

如有问题，请检查：
1. 启动日志中的路径配置
2. 目录权限
3. 磁盘空间
4. 数据库中的avatar字段

---

**完成迁移后，请删除 `D:\job\avatar` 目录避免混淆！**
