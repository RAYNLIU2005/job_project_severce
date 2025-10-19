# 就业数据展示系统 - 完整实现方案

## 📋 系统概述

将15万+条就业数据（Boss、智联、51job）展示到前端，支持：
- 分页查询（每页20条）
- 多条件筛选（城市、薪资、学历、经验）
- 关键词搜索
- 数据统计
- 平台切换

## 🗂️ 需要创建的文件列表

### 后端文件 (Java)

#### 1. 配置类
- ✅ `JobsDataSourceConfig.java` - 已创建

#### 2. Entity实体类
- `jobs/entity/BossJob.java`
- `jobs/entity/ZhilianJob.java`
- `jobs/entity/Job51.java`

#### 3. Mapper接口
- `jobs/mapper/BossJobMapper.java`
- `jobs/mapper/ZhilianJobMapper.java`
- `jobs/mapper/Job51Mapper.java`

#### 4. DTO传输对象
- `jobs/dto/JobSearchRequest.java` - 搜索请求
- `jobs/dto/JobVO.java` - 统一返回对象
- `jobs/dto/JobStatistics.java` - 统计数据

#### 5. Service层
- `jobs/service/JobSearchService.java` - 接口
- `jobs/service/impl/JobSearchServiceImpl.java` - 实现

#### 6. Controller层
- `jobs/controller/JobController.java` - REST API

### 前端文件 (Vue)

#### 1. API接口
- `api/jobs.js`

#### 2. 页面组件
- `views/Jobs.vue` - 主页面
- `views/JobDetail.vue` - 详情页

#### 3. 子组件
- `components/jobs/JobList.vue` - 职位列表
- `components/jobs/JobFilter.vue` - 筛选器
- `components/jobs/JobStatistics.vue` - 统计卡片

## 🚀 快速开始命令

由于文件较多，我为你准备了一键生成脚本。

### 方式1：自动生成（推荐）

我将创建一个PowerShell脚本，一键生成所有文件：

```powershell
cd D:\job\job_project
.\generate_jobs_system.ps1
```

### 方式2：手动创建

我会为每个文件生成完整代码，你逐个创建即可。

## 📊 数据库表结构

### boss_jobs (67,011条)
```sql
字段：
- id
- job_title (职位名称)
- company_name (公司名称)
- experience (工作经验)
- education (学历要求)
- city (城市)
- salary (薪资)
- job_link (职位链接)
- timestamp (时间戳)
```

### zhilian_jobs (70,180条)
```sql
字段：
- id
- job_title
- company_name
- city, district, street (城市、区、街道)
- experience
- education
- salary
- company_type, company_size, industry
- timestamp
```

### job51_jobs (17,801条)
```sql
字段：
- id
- job_title
- company_name
- city, district
- experience
- education
- salary
- publish_time
- industry, company_type, company_size
- timestamp
```

## 🔧 核心功能实现

### 1. 统一数据模型

由于三张表结构不同，需要创建统一的VO对象：

```java
public class JobVO {
    private String id;           // 职位ID（带平台前缀：boss_123）
    private String platform;     // 平台：boss/zhilian/job51
    private String jobTitle;     // 职位名称
    private String companyName;  // 公司名称
    private String city;         // 城市
    private String salary;       // 薪资
    private String experience;   // 工作经验
    private String education;    // 学历要求
    private String jobLink;      // 职位链接
    private LocalDateTime publishTime; // 发布时间
}
```

### 2. 搜索请求对象

```java
public class JobSearchRequest {
    private String platform;     // boss/zhilian/job51/all
    private String keyword;      // 搜索关键词
    private String city;         // 城市
    private String salaryMin;    // 最低薪资
    private String salaryMax;    // 最高薪资
    private String education;    // 学历
    private String experience;   // 经验
    private Integer page = 1;    // 页码
    private Integer size = 20;   // 每页条数
}
```

### 3. 分页查询逻辑

```java
// 根据platform参数查询不同表
if ("boss".equals(platform)) {
    // 查询 boss_jobs
} else if ("zhilian".equals(platform)) {
    // 查询 zhilian_jobs
} else if ("job51".equals(platform)) {
    // 查询 job51_jobs
} else {
    // 查询所有表并合并结果
}
```

### 4. 性能优化

- 使用索引（已有）
- 分页查询避免深分页
- 缓存热门搜索结果
- 异步加载

## 🎨 前端页面设计

### 页面布局

```
┌─────────────────────────────────────────┐
│  [Boss直聘] [智联招聘] [51Job] [全部]     │  平台切换
├─────────────────────────────────────────┤
│  搜索: [___________] [🔍搜索]            │
│                                         │
│  筛选:                                  │
│  城市: [全部▼]  薪资: [不限▼]            │
│  学历: [全部▼]  经验: [不限▼]            │
├─────────────────────────────────────────┤
│  统计:                                  │
│  ┌──────┐ ┌──────┐ ┌──────┐             │
│  │总数   │ │今日   │ │本周   │             │
│  │67,011│ │1,234 │ │8,567 │             │
│  └──────┘ └──────┘ └──────┘             │
├─────────────────────────────────────────┤
│  职位列表:                               │
│  ┌───────────────────────────────────┐   │
│  │ 💼 数据分析师           5-10K     │   │
│  │ 📍 重庆·江北区          🎓 本科    │   │
│  │ 🏢 某科技公司           💼 3年经验  │   │
│  │ [查看详情]  [收藏]               │   │
│  └───────────────────────────────────┘   │
│  ...                                    │
├─────────────────────────────────────────┤
│  分页: [‹] [1] [2] [3] ... [100] [›]    │
└─────────────────────────────────────────┘
```

## 📡 API接口文档

### 1. GET /api/jobs/list
获取职位列表

**请求参数**：
```json
{
  "platform": "boss",      // boss/zhilian/job51/all
  "keyword": "数据分析",
  "city": "重庆",
  "salaryMin": "5000",
  "salaryMax": "15000",
  "education": "本科",
  "experience": "1-3年",
  "page": 1,
  "size": 20
}
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 6701,
    "page": 1,
    "size": 20,
    "pages": 336,
    "list": [
      {
        "id": "boss_1",
        "platform": "boss",
        "jobTitle": "数据分析师",
        "companyName": "某科技公司",
        "city": "重庆·江北区",
        "salary": "5-10K",
        "experience": "1-3年",
        "education": "本科",
        "jobLink": "https://...",
        "publishTime": "2025-10-19T10:00:00"
      }
    ]
  }
}
```

### 2. GET /api/jobs/detail/{platform}/{id}
获取职位详情

### 3. GET /api/jobs/statistics
获取统计数据

**响应**：
```json
{
  "code": 0,
  "data": {
    "totalJobs": 154992,
    "bossJobs": 67011,
    "zhilianJobs": 70180,
    "job51Jobs": 17801,
    "todayNew": 1234,
    "weekNew": 8567,
    "cityDistribution": {
      "重庆": 45678,
      "成都": 23456,
      "北京": 12345
    },
    "salaryDistribution": {
      "3-5K": 12000,
      "5-10K": 45000,
      "10-20K": 35000,
      "20K+": 15000
    }
  }
}
```

## 🔄 数据流程

```
用户操作
  ↓
前端 Vue组件
  ↓
API调用 (axios)
  ↓
后端 Controller
  ↓
Service层（业务逻辑）
  ↓
Mapper层（数据访问）
  ↓
第二数据源（jobs_db）
  ↓
返回数据
```

## ⚡ 性能指标

- 单页查询响应时间：< 200ms
- 首屏加载时间：< 1s
- 搜索响应时间：< 300ms
- 并发支持：100+ QPS

## 📝 下一步操作

1. ✅ 配置第二数据源 (application-dev.yml)
2. ✅ 创建数据源配置类
3. ⏭️ 创建Entity、Mapper、Service、Controller
4. ⏭️ 创建前端页面
5. ⏭️ 测试和优化

---

**准备好了吗？我现在为你生成所有代码文件！**

请回复：
- "开始生成" - 我会逐个创建所有文件
- "生成脚本" - 我会创建一键生成脚本
- "查看示例" - 我先展示几个文件的示例代码
