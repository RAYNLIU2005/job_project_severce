# 多数据源配置指南

## 数据库架构

### **数据库1: job_project**
- 用途：用户登录、权限管理
- 表：users, students, teachers

### **数据库2: jobs_db** 
- 用途：就业数据存储
- 表：boss_jobs (67K条), zhilian_jobs (70K条), job51_jobs (17K条)
- 总数据量：约 15万+ 条

## 多数据源配置步骤

### 步骤1: application.yml配置

```yaml
spring:
  # 主数据源：用户登录数据库
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/job_project?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: superroot
    password: 123456
    
  # 第二数据源：就业数据库
  datasource-jobs:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://另一台服务器IP:3306/jobs_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password

mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  type-aliases-package: com.job.job_project.**.entity
  configuration:
    map-underscore-to-camel-case: true
```

### 步骤2: 数据源配置类

创建两个数据源配置：
- PrimaryDataSourceConfig (主数据源)
- JobsDataSourceConfig (就业数据源)

### 步骤3: Entity类

创建就业数据实体：
- BossJob
- ZhilianJob
- Job51

### 步骤4: Mapper接口

创建MyBatis-Plus Mapper

### 步骤5: Service层

业务逻辑，支持：
- 分页查询
- 多条件筛选
- 关键词搜索
- 统计分析

### 步骤6: Controller层

REST API接口

### 步骤7: 前端页面

Vue3 + Element Plus 展示

## 数据展示功能

### 核心功能
1. **分页加载** - 每页20条，避免一次加载15万数据
2. **高级筛选** - 城市、薪资、学历、经验
3. **搜索功能** - 职位名称、公司名称
4. **数据统计** - 职位分布、薪资分析
5. **平台切换** - Boss/智联/51job 独立查询
6. **详情查看** - 点击查看完整职位信息

### 性能优化
1. **索引优化** - 已有索引：city, company_name, job_title
2. **查询优化** - 使用覆盖索引，避免回表
3. **缓存策略** - Redis缓存热门查询
4. **异步加载** - 前端懒加载

## 文件结构

```
job_project/
├── src/main/java/com/job/job_project/
│   ├── config/
│   │   ├── PrimaryDataSourceConfig.java
│   │   └── JobsDataSourceConfig.java
│   ├── jobs/
│   │   ├── entity/
│   │   │   ├── BossJob.java
│   │   │   ├── ZhilianJob.java
│   │   │   └── Job51.java
│   │   ├── mapper/
│   │   │   ├── BossJobMapper.java
│   │   │   ├── ZhilianJobMapper.java
│   │   │   └── Job51Mapper.java
│   │   ├── service/
│   │   │   ├── JobSearchService.java
│   │   │   └── impl/JobSearchServiceImpl.java
│   │   ├── controller/
│   │   │   └── JobController.java
│   │   └── dto/
│   │       ├── JobSearchRequest.java
│   │       ├── JobSearchResponse.java
│   │       └── JobStatistics.java
│   └── ...

job-platform/
├── src/
│   ├── views/
│   │   ├── Jobs.vue (主页面)
│   │   └── JobDetail.vue (详情页)
│   ├── components/
│   │   ├── JobList.vue
│   │   ├── JobFilter.vue
│   │   └── JobStatistics.vue
│   └── api/
│       └── jobs.js
```

## API接口设计

### 1. 获取职位列表
```
GET /api/jobs/list
参数：
- platform: boss/zhilian/job51
- page: 页码
- size: 每页条数
- keyword: 搜索关键词
- city: 城市
- salaryMin: 最低薪资
- salaryMax: 最高薪资
- education: 学历要求
- experience: 工作经验
```

### 2. 获取职位详情
```
GET /api/jobs/{id}?platform=boss
```

### 3. 获取统计数据
```
GET /api/jobs/statistics
返回：
- 总职位数
- 城市分布
- 薪资分布
- 学历要求分布
- 经验要求分布
```

### 4. 获取热门职位
```
GET /api/jobs/hot
```

## 前端展示设计

### 页面布局
```
┌─────────────────────────────────────┐
│         顶部筛选栏                    │
│ [平台] [城市] [薪资] [学历] [经验]    │
│ [搜索框]                      [搜索]  │
├─────────────────────────────────────┤
│  ┌──────────┐  ┌──────────┐          │
│  │ 统计卡片  │  │ 统计卡片  │          │
│  └──────────┘  └──────────┘          │
├─────────────────────────────────────┤
│  职位列表 (卡片式/列表式切换)          │
│  ┌────────────────────────────────┐  │
│  │ 数据分析师    5-10K   重庆·江北   │  │
│  │ 某科技公司    本科    3年经验     │  │
│  │ [查看详情]                       │  │
│  └────────────────────────────────┘  │
│  ┌────────────────────────────────┐  │
│  │ Java开发工程师                   │  │
│  └────────────────────────────────┘  │
├─────────────────────────────────────┤
│         分页 [1] [2] [3] ...         │
└─────────────────────────────────────┘
```

## 数据库连接配置示例

### 场景1: 两个数据库在同一服务器
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/job_project
  datasource-jobs:
    url: jdbc:mysql://localhost:3306/jobs_db
```

### 场景2: 两个数据库在不同服务器
```yaml
spring:
  datasource:
    url: jdbc:mysql://192.168.1.100:3306/job_project
  datasource-jobs:
    url: jdbc:mysql://192.168.1.200:3306/jobs_db
```

## 性能注意事项

### 1. 大数据量查询优化
```sql
-- 避免 SELECT *
SELECT id, job_title, company_name, salary, city 
FROM boss_jobs 
WHERE city = '重庆' 
LIMIT 20 OFFSET 0;

-- 使用覆盖索引
CREATE INDEX idx_city_title_company 
ON boss_jobs(city, job_title, company_name);
```

### 2. 分页性能优化
```sql
-- 方案1: 使用子查询（推荐）
SELECT * FROM boss_jobs 
WHERE id IN (
  SELECT id FROM boss_jobs 
  WHERE city = '重庆' 
  LIMIT 20 OFFSET 1000
);

-- 方案2: 使用游标分页
SELECT * FROM boss_jobs 
WHERE id > 1000 AND city = '重庆' 
LIMIT 20;
```

### 3. 统计查询优化
```sql
-- 使用COUNT(*)而非COUNT(id)
SELECT COUNT(*) FROM boss_jobs WHERE city = '重庆';

-- 定时任务预计算统计数据
CREATE TABLE job_statistics (
  stat_date DATE,
  city VARCHAR(64),
  job_count INT,
  avg_salary DECIMAL(10,2)
);
```

## 下一步操作

1. 确认第二个数据库的连接信息
2. 创建多数据源配置类
3. 创建Entity和Mapper
4. 创建Service和Controller
5. 创建前端展示页面
6. 测试和优化

## 预计开发时间

- 后端开发：2-3小时
- 前端开发：2-3小时
- 测试优化：1-2小时
- 总计：5-8小时

---

准备好后，我将为你生成完整的代码！
