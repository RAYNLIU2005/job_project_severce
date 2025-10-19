<template>
  <Teleport to="body">
    <div v-if="visible" class="image-cropper-modal" @click.self="handleCancel">
      <div class="cropper-container">
      <div class="cropper-header">
        <h3>裁剪头像</h3>
        <button class="close-btn" @click="handleCancel">
          <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
            <path d="M10 8.586l4.95-4.95 1.414 1.414L11.414 10l4.95 4.95-1.414 1.414L10 11.414l-4.95 4.95-1.414-1.414L8.586 10 3.636 5.05l1.414-1.414L10 8.586z"/>
          </svg>
        </button>
      </div>

      <div class="cropper-body">
        <div class="cropper-tips">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
            <path d="M8 0a8 8 0 1 1 0 16A8 8 0 0 1 8 0zM7 4v1h2V4H7zm0 2v6h2V6H7z"/>
          </svg>
          <span>拖动裁剪框调整位置和大小，滚动鼠标缩放图片</span>
        </div>
        <div class="cropper-wrapper">
          <img ref="imageRef" :src="imageSrc" alt="待裁剪图片" />
        </div>
      </div>

      <div class="cropper-footer">
        <div class="cropper-controls">
          <button @click="rotateLeft" class="control-btn" title="左旋转">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
              <path d="M10 3v2a5 5 0 0 1 0 10v2a7 7 0 0 0 0-14zM8 5.5l-3 3 3 3v-6z"/>
            </svg>
          </button>
          <button @click="rotateRight" class="control-btn" title="右旋转">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
              <path d="M10 3v2a5 5 0 0 1 0 10v2a7 7 0 0 0 0-14zM12 5.5l3 3-3 3v-6z"/>
            </svg>
          </button>
          <button @click="flipHorizontal" class="control-btn" title="水平翻转">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
              <path d="M10 2v16M6 6l4 4-4 4M14 6l-4 4 4 4"/>
            </svg>
          </button>
          <button @click="flipVertical" class="control-btn" title="垂直翻转">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
              <path d="M2 10h16M6 6l4 4-4 4M14 6l-4 4 4 4" transform="rotate(90 10 10)"/>
            </svg>
          </button>
          <button @click="reset" class="control-btn" title="重置">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
              <path d="M14.5 3A1.5 1.5 0 0 0 13 4.5v2.384l-7.614 7.615a1.5 1.5 0 1 0 2.122 2.121L15 9.035V11.5a1.5 1.5 0 0 0 3 0v-7A1.5 1.5 0 0 0 16.5 3h-2z"/>
            </svg>
          </button>
        </div>

        <div class="action-buttons">
          <button @click="handleCancel" class="btn-cancel">取消</button>
          <button @click="handleConfirm" class="btn-confirm">确定</button>
        </div>
      </div>
    </div>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, watch, nextTick, onBeforeUnmount } from 'vue';
import Cropper from 'cropperjs';
import 'cropperjs/dist/cropper.css';

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  imageSrc: {
    type: String,
    default: ''
  }
});

const emit = defineEmits(['cancel', 'confirm']);

const imageRef = ref(null);
let cropper = null;
let scaleX = 1;
let scaleY = 1;

watch(() => props.visible, async (newVal) => {
  if (newVal && props.imageSrc) {
    await nextTick();
    initCropper();
  } else {
    destroyCropper();
  }
});

const initCropper = () => {
  if (!imageRef.value) return;
  
  destroyCropper();
  
  cropper = new Cropper(imageRef.value, {
    aspectRatio: 1, // 1:1 比例（正方形）
    viewMode: 1,
    dragMode: 'move',
    autoCropArea: 0.65,
    restore: false,
    guides: true,
    center: true,
    highlight: true,
    cropBoxMovable: true,
    cropBoxResizable: true,
    toggleDragModeOnDblclick: false,
    modal: true, // 显示黑色遮罩
    background: false, // 关闭网格背景
    responsive: true,
    scalable: true,
    zoomable: true,
    zoomOnWheel: true,
  });
};

const destroyCropper = () => {
  if (cropper) {
    cropper.destroy();
    cropper = null;
  }
  scaleX = 1;
  scaleY = 1;
};

const rotateLeft = () => {
  if (cropper) {
    cropper.rotate(-90);
  }
};

const rotateRight = () => {
  if (cropper) {
    cropper.rotate(90);
  }
};

const flipHorizontal = () => {
  if (cropper) {
    scaleX = -scaleX;
    cropper.scaleX(scaleX);
  }
};

const flipVertical = () => {
  if (cropper) {
    scaleY = -scaleY;
    cropper.scaleY(scaleY);
  }
};

const reset = () => {
  if (cropper) {
    cropper.reset();
    scaleX = 1;
    scaleY = 1;
  }
};

const handleCancel = () => {
  destroyCropper();
  emit('cancel');
};

const handleConfirm = () => {
  if (!cropper) return;
  
  cropper.getCroppedCanvas({
    width: 400,
    height: 400,
    imageSmoothingQuality: 'high'
  }).toBlob((blob) => {
    destroyCropper();
    emit('confirm', blob);
  }, 'image/jpeg', 0.9);
};

onBeforeUnmount(() => {
  destroyCropper();
});
</script>

<style scoped>
.image-cropper-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(0, 0, 0, 0.9);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 99999;
  animation: fadeIn 0.3s;
  overflow: auto;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.cropper-container {
  background: white;
  border-radius: 16px;
  width: 90%;
  max-width: 700px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  animation: slideUp 0.3s;
}

@keyframes slideUp {
  from {
    transform: translateY(50px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.cropper-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.cropper-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #999;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.3s;
}

.close-btn:hover {
  background: #f5f5f5;
  color: #333;
}

.cropper-body {
  flex: 1;
  padding: 24px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cropper-tips {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #e8f0fe;
  border-left: 3px solid #667eea;
  border-radius: 4px;
  color: #1a73e8;
  font-size: 13px;
}

.cropper-wrapper {
  width: 100%;
  height: 400px;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
}

.cropper-wrapper img {
  max-width: 100%;
  display: block;
}

/* cropperjs 样式覆盖 - 美化样式 */
/* 裁剪区域外的暗色遮罩 */
.cropper-wrapper :deep(.cropper-modal) {
  background-color: rgba(0, 0, 0, 0.65) !important;
  opacity: 1 !important;
}

.cropper-wrapper :deep(.cropper-view-box) {
  outline: 3px solid #fff;
  outline-color: #fff;
  box-shadow: 0 0 0 9999px rgba(0, 0, 0, 0.5);
}

.cropper-wrapper :deep(.cropper-face) {
  background-color: transparent !important;
}

.cropper-wrapper :deep(.cropper-line) {
  background-color: rgba(255, 255, 255, 0.4);
}

.cropper-wrapper :deep(.cropper-point) {
  width: 8px;
  height: 8px;
  background-color: #667eea;
  border-radius: 50%;
  opacity: 0.8;
}

.cropper-wrapper :deep(.cropper-point.point-se) {
  width: 12px;
  height: 12px;
  opacity: 1;
}

/* 辅助线样式 */
.cropper-wrapper :deep(.cropper-dashed) {
  border-color: rgba(255, 255, 255, 0.5);
}

/* 中心点样式 */
.cropper-wrapper :deep(.cropper-center) {
  background-color: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
}

.cropper-footer {
  padding: 20px 24px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cropper-controls {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.control-btn {
  width: 40px;
  height: 40px;
  border: 1px solid #e0e0e0;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  transition: all 0.3s;
}

.control-btn:hover {
  background: #f5f5f5;
  border-color: #667eea;
  color: #667eea;
}

.action-buttons {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.btn-cancel,
.btn-confirm {
  padding: 10px 24px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
}

.btn-cancel:hover {
  background: #e8e8e8;
}

.btn-confirm {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-confirm:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* 响应式 */
@media (max-width: 768px) {
  .cropper-container {
    width: 95%;
    max-height: 95vh;
  }

  .cropper-body {
    padding: 16px;
  }

  .cropper-tips {
    font-size: 12px;
    padding: 8px 12px;
  }

  .cropper-wrapper {
    height: 280px;
  }

  .cropper-controls {
    flex-wrap: wrap;
    justify-content: center;
  }

  .control-btn {
    width: 36px;
    height: 36px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .btn-cancel,
  .btn-confirm {
    width: 100%;
  }
}
</style>
