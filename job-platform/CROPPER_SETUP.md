# 图片裁剪功能安装指南

## 安装依赖

头像上传功能使用了 `cropperjs` 库实现图片裁剪，需要先安装依赖：

```bash
cd D:\job\job-platform
npm install cropperjs
```

## 功能说明

### 图片裁剪功能
- ✅ 点击头像上传时，会弹出裁剪弹窗
- ✅ 支持1:1正方形裁剪（头像专用）
- ✅ 裁剪后自动压缩为400x400像素
- ✅ 输出格式：JPEG，质量90%

### 裁剪工具栏
- **左旋转** - 逆时针旋转90度
- **右旋转** - 顺时针旋转90度
- **水平翻转** - 水平镜像翻转
- **垂直翻转** - 垂直镜像翻转
- **重置** - 恢复到初始状态

### 操作方式
1. 点击头像区域选择图片
2. 弹出裁剪弹窗
3. 拖动裁剪框调整位置和大小
4. 使用工具栏旋转/翻转图片
5. 点击"确定"上传裁剪后的图片
6. 点击"取消"放弃本次操作

## 技术细节

### ImageCropper 组件

**位置**: `src/components/ImageCropper.vue`

**Props**:
- `visible` (Boolean) - 是否显示弹窗
- `imageSrc` (String) - 要裁剪的图片源（base64或URL）

**Events**:
- `cancel` - 用户点击取消
- `confirm(blob)` - 用户确认裁剪，返回裁剪后的Blob对象

**配置参数**:
```javascript
{
  aspectRatio: 1,           // 1:1 比例
  viewMode: 1,              // 限制裁剪框在画布内
  dragMode: 'move',         // 拖动模式
  autoCropArea: 0.8,        // 默认裁剪区域占80%
  cropBoxMovable: true,     // 裁剪框可移动
  cropBoxResizable: true,   // 裁剪框可调整大小
}
```

**输出参数**:
```javascript
{
  width: 400,                    // 输出宽度
  height: 400,                   // 输出高度
  imageSmoothingQuality: 'high'  // 高质量缩放
}
```

## 文件大小控制

### 前端限制
- 上传前：最大2MB
- 裁剪后：JPEG格式，质量90%
- 输出尺寸：400x400像素

### 后端限制
- Spring Boot配置：最大20MB（application.yml）
- 业务限制：2MB（ProfileServiceImpl.java）

## 浏览器兼容性

cropperjs 支持以下浏览器：
- Chrome (推荐)
- Firefox
- Safari
- Edge
- IE 9+ (需要polyfill)

## 移动端支持

- ✅ 支持触摸操作
- ✅ 响应式布局
- ✅ 自适应屏幕尺寸

## 样式定制

可以通过修改 `ImageCropper.vue` 中的CSS来定制样式：

```css
/* 裁剪框颜色 */
.cropper-view-box {
  outline: 2px solid #667eea;
}

/* 网格线颜色 */
.cropper-line {
  background-color: rgba(102, 126, 234, 0.5);
}

/* 裁剪框角点 */
.cropper-point {
  background-color: #667eea;
}
```

## 常见问题

### Q1: cropperjs安装失败？
```bash
# 清除缓存重新安装
npm cache clean --force
npm install cropperjs
```

### Q2: 裁剪弹窗不显示？
检查：
1. 是否正确导入了cropperjs的CSS
2. 图片是否成功加载
3. 浏览器控制台是否有报错

### Q3: 裁剪后图片模糊？
调整输出参数：
```javascript
cropper.getCroppedCanvas({
  width: 800,  // 增加输出尺寸
  height: 800,
  imageSmoothingQuality: 'high'
})
```

### Q4: 想要矩形裁剪而非正方形？
修改 `ImageCropper.vue` 中的配置：
```javascript
aspectRatio: 16/9,  // 或 null 表示自由比例
```

## 性能优化建议

1. **图片预压缩**
   - 上传前先压缩到合理大小
   - 避免处理超大图片（>10MB）

2. **懒加载**
   - cropperjs 仅在需要时加载
   - 使用动态import减少初始包体积

3. **内存管理**
   - 组件销毁时正确清理cropper实例
   - 及时释放blob对象

## 扩展功能建议

### 1. 滤镜效果
可以集成 canvas 滤镜库：
```bash
npm install canvas-filters
```

### 2. 批量裁剪
支持一次选择多张图片并批量裁剪

### 3. 云端裁剪
将裁剪逻辑移到后端，减轻前端负担

### 4. AI 裁剪
使用人脸识别API自动定位并裁剪人脸区域

## 参考资源

- [cropperjs 官方文档](https://github.com/fengyuanchen/cropperjs)
- [cropperjs Demo](https://fengyuanchen.github.io/cropperjs/)
- [Canvas API 文档](https://developer.mozilla.org/en-US/docs/Web/API/Canvas_API)
