# 首页轮播图使用指南

## 功能说明

首页中间的紫色区域是**轮播Banner**，支持以下功能：
- ✅ 自动轮播（每5秒切换）
- ✅ 手动切换（点击左右箭头）
- ✅ 点击指示点直接跳转
- ✅ 自定义背景图片或渐变色
- ✅ 自定义标题、描述和跳转链接

## 图片规格要求

### **推荐尺寸**
| 参数 | 推荐值 | 说明 |
|------|--------|------|
| **宽度** | 1920px | 适配主流宽屏显示器 |
| **高度** | 500-600px | 合适的轮播图高度 |
| **比例** | 16:5 或 3:1 | 宽扁型轮播图 |
| **格式** | JPG/PNG/WebP | JPG适合照片，PNG适合图标 |
| **大小** | < 500KB | 压缩后上传，加快加载速度 |

### **尺寸示例**
```
推荐尺寸：
- 1920 × 500px（3.84:1）✅ 最推荐
- 1920 × 600px（3.2:1） ✅ 推荐
- 1600 × 500px（3.2:1） ⭕ 可用

不推荐：
- 1920 × 1080px（16:9）❌ 太高，占用过多页面空间
- 1200 × 400px ❌ 太小，在大屏上会模糊
```

## 如何更换轮播图

### **方法1：使用背景图片**

#### **步骤1：准备图片**
1. 准备符合规格的图片（1920×500px）
2. 将图片放入 `public/images/` 目录
3. 命名建议：`banner1.jpg`, `banner2.jpg`, `banner3.jpg`

#### **步骤2：修改配置**
打开 `src/views/Home.vue`，找到 `banners` 数组：

```javascript
const banners = ref([
  {
    title: '欢迎使用就业服务平台',
    desc: '为每一位学生提供优质就业服务',
    link: '/jobs',
    image: '/images/banner1.jpg', // ← 添加图片路径
    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  },
  {
    title: '最新招聘信息',
    desc: '每天更新，大量企业在线招聘',
    link: '/jobs',
    image: '/images/banner2.jpg', // ← 添加图片路径
    bgColor: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  },
  {
    title: '就业指导服务',
    desc: '专业的职业规划和就业指导',
    link: '/jobs',
    image: '/images/banner3.jpg', // ← 添加图片路径
    bgColor: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  },
]);
```

### **方法2：使用渐变背景**

如果不想使用图片，可以只用渐变色：

```javascript
{
  title: '你的标题',
  desc: '你的描述',
  link: '/jobs',
  image: '', // ← 留空
  bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', // ← 自定义渐变
}
```

#### **渐变色生成工具**
- https://cssgradient.io/
- https://uigradients.com/
- https://www.grabient.com/

### **方法3：混合使用**

可以部分使用图片，部分使用渐变色：

```javascript
const banners = ref([
  {
    title: '欢迎',
    image: '/images/banner1.jpg', // 使用图片
    // ...
  },
  {
    title: '招聘',
    image: '', // 使用渐变
    bgColor: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    // ...
  },
]);
```

## 添加更多轮播图

### **增加轮播数量**

在 `banners` 数组中添加更多对象：

```javascript
const banners = ref([
  { /* 轮播1 */ },
  { /* 轮播2 */ },
  { /* 轮播3 */ },
  { 
    // 新增第4个
    title: '校园招聘季',
    desc: '春季校园招聘火热进行中',
    link: '/jobs',
    image: '/images/banner4.jpg',
    bgColor: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
  },
  { 
    // 新增第5个
    title: '实习机会',
    desc: '优质实习岗位等你来',
    link: '/jobs',
    image: '/images/banner5.jpg',
    bgColor: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
  },
]);
```

### **修改轮播速度**

在 `onMounted` 中修改自动播放间隔：

```javascript
onMounted(() => {
  autoPlayTimer = setInterval(nextSlide, 5000); // ← 5000ms = 5秒
  // 改为3秒：3000
  // 改为8秒：8000
});
```

## 图片优化建议

### **1. 压缩图片**
使用在线工具压缩图片：
- https://tinypng.com/
- https://squoosh.app/
- https://compressor.io/

**目标**：将图片压缩到 200-500KB

### **2. 使用 WebP 格式**
WebP 比 JPG 小 25-35%，但保持相同质量：
```javascript
image: '/images/banner1.webp', // 使用 WebP
```

### **3. 响应式图片**
为移动端提供小尺寸图片：
```javascript
{
  title: '欢迎',
  image: '/images/banner1-desktop.jpg',    // 桌面端 1920px
  imageMobile: '/images/banner1-mobile.jpg', // 移动端 750px
}
```

## 目录结构

```
D:\job\job-platform\
├── public\
│   └── images\          ← 轮播图存放位置
│       ├── banner1.jpg  ← 第1张轮播图
│       ├── banner2.jpg  ← 第2张轮播图
│       ├── banner3.jpg  ← 第3张轮播图
│       └── ...
└── src\
    └── views\
        └── Home.vue     ← 轮播图配置文件
```

## 文字遮罩调整

### **调整遮罩透明度**

如果图片太亮，文字看不清，可以加深遮罩：

在 `Home.vue` 中找到 `.banner-overlay` 样式：

```css
.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3); /* ← 修改这里 */
  z-index: 1;
}
```

**透明度调整**：
- `0.3` = 30% 暗度（默认）
- `0.5` = 50% 暗度（更暗）
- `0.7` = 70% 暗度（很暗）
- `0.0` = 无遮罩（透明）

### **调整文字大小**

修改标题和描述的大小：

```css
.banner-title {
  font-size: 48px;  /* 标题大小 */
}

.banner-desc {
  font-size: 20px;  /* 描述大小 */
}
```

## 完整示例

### **示例1：使用学校风景照**

```javascript
const banners = ref([
  {
    title: '重庆工程学院',
    desc: '培养高素质应用型人才',
    link: '/jobs',
    image: '/images/school-campus.jpg', // 校园风景
    bgColor: '',
  },
  {
    title: '就业服务中心',
    desc: '为学生提供全方位就业指导',
    link: '/jobs',
    image: '/images/career-center.jpg', // 就业中心
    bgColor: '',
  },
]);
```

### **示例2：使用设计图**

```javascript
const banners = ref([
  {
    title: '2025春季招聘',
    desc: '千家企业，万个岗位等你来',
    link: '/jobs',
    image: '/images/spring-recruitment.jpg', // 招聘季设计图
    bgColor: '',
  },
]);
```

### **示例3：纯色背景**

```javascript
const banners = ref([
  {
    title: '欢迎使用就业平台',
    desc: '助力每一位学生成功就业',
    link: '/jobs',
    image: '',
    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', // 紫色渐变
  },
]);
```

## 常见问题

### Q1：图片不显示？
**检查**：
1. 图片路径是否正确（区分大小写）
2. 图片是否在 `public/images/` 目录下
3. 浏览器控制台是否有404错误

### Q2：图片变形或拉伸？
**解决**：确保图片比例是 16:5 或 3:1

### Q3：文字看不清？
**解决**：增加遮罩透明度（`.banner-overlay` 的 `rgba` 值）

### Q4：轮播太快或太慢？
**解决**：修改 `setInterval(nextSlide, 5000)` 的数值（毫秒）

### Q5：想添加视频背景？
**答**：可以，但需要额外开发。建议使用 GIF 或序列图片代替。

## 设计建议

### **配色方案**
- 紫色系：`#667eea`, `#764ba2`（专业、科技）
- 蓝色系：`#4facfe`, `#00f2fe`（信任、稳定）
- 粉色系：`#f093fb`, `#f5576c`（活力、青春）
- 绿色系：`#43e97b`, `#38f9d7`（成长、希望）

### **文字建议**
- 标题：简短有力（8-15字）
- 描述：一句话说明（15-30字）
- 按钮：动作导向（"查看详情"、"立即报名"）

### **图片主题**
- 校园风景
- 学生活动
- 招聘会现场
- 职业形象照
- 抽象设计图

## 技术参数

```javascript
// 轮播配置
自动播放：开启
播放间隔：5秒
动画时长：0.5秒
动画效果：ease（平滑）
遮罩透明度：30%
文字层级：z-index: 2
```

## 更新日志

- **2025-10-19**: 添加图片背景支持
- **2025-10-19**: 添加遮罩层增强文字可读性
- **2025-10-19**: 支持图片和渐变混合使用
