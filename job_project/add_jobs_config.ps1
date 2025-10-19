# PowerShell脚本：自动添加就业数据库配置到 application-dev.yml

$configFile = "src\main\resources\application-dev.yml"

# 要添加的配置内容
$configToAdd = @"

# 就业数据库配置（第二数据源）
jobs:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://222.178.152.71:8001/dwd_syx?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
    username: iqceyjy01
    password: yjy@CQIE20243903
    hikari:
      pool-name: JobsDataSourcePool
      minimum-idle: 5
      maximum-pool-size: 20
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
"@

# 检查文件是否存在
if (-not (Test-Path $configFile)) {
    Write-Host "错误: 找不到文件 $configFile" -ForegroundColor Red
    exit 1
}

# 读取现有内容
$content = Get-Content $configFile -Raw

# 检查是否已经存在配置
if ($content -match "jobs:") {
    Write-Host "配置已存在，无需重复添加！" -ForegroundColor Yellow
    exit 0
}

# 追加配置
Add-Content -Path $configFile -Value $configToAdd

Write-Host "✅ 配置添加成功！" -ForegroundColor Green
Write-Host "文件位置: $configFile" -ForegroundColor Cyan
Write-Host ""
Write-Host "添加的内容:" -ForegroundColor Yellow
Write-Host $configToAdd
Write-Host ""
Write-Host "现在可以重启后端服务了！" -ForegroundColor Green
