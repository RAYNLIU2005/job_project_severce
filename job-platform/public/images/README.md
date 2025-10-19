# 轮播图图片存放目录

## 使用说明

将轮播图图片放在这个目录下，然后在 `src/views/Home.vue` 中引用。

## 推荐规格

- **尺寸**: 1920 × 500px（最推荐）
- **格式**: JPG 或 PNG
- **大小**: < 500KB（压缩后）

## 命名建议

```
banner01.jpg  ← 第1张轮播图
banner02.jpg  ← 第2张轮播图
banner03.jpg  ← 第3张轮播图
banner04.jpg  ← 第4张轮播图
```

## 快速开始

### 步骤1：添加图片
将你的图片复制到这个目录

### 步骤2：修改配置
打开 `D:\job\job-platform\src\views\Home.vue`

找到这段代码：
```javascript
const banners = ref([
  {
    title: '欢迎使用就业服务平台',
    desc: '为每一位学生提供优质就业服务',
    link: '/jobs',
    image: '/images/banner1.jpg', // ← 改成你的图片名
    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  },
]);
```

### 步骤3：保存并刷新浏览器
完成！

## 在线压缩工具

- https://tinypng.com/ (推荐)
- https://squoosh.app/
- https://compressor.io/

## 详细文档

查看 `D:\job\job-platform\BANNER_GUIDE.md` 获取完整使用指南
