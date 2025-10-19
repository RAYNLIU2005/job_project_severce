<template>
  <div class="profile-page">
    <div class="container">
      <div class="profile-card">
        <h2 class="page-title">个人信息</h2>

        <!-- 头像上传区域 -->
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <img :src="avatarUrl" alt="头像" class="avatar" />
            <div class="avatar-overlay" @click="triggerFileInput">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="currentColor">
                <path d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04a.996.996 0 0 0 0-1.41l-2.34-2.34a.996.996 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"/>
              </svg>
              <span>更换头像</span>
            </div>
          </div>
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            @change="handleFileChange"
            style="display: none"
          />
          <p class="avatar-tip">支持 JPG、PNG 格式，文件小于 2MB，支持裁剪</p>
        </div>

        <!-- 图片裁剪弹窗 -->
        <ImageCropper
          :visible="showCropper"
          :imageSrc="cropperImageSrc"
          @cancel="handleCropperCancel"
          @confirm="handleCropperConfirm"
        />

        <!-- 基本信息表单 -->
        <form @submit.prevent="handleSubmit" class="profile-form">
          <!-- 账号信息（只读） -->
          <div class="form-section">
            <h3 class="section-title">账号信息</h3>
            <div class="form-row">
              <div class="form-group">
                <label>账号</label>
                <input type="text" :value="profile.accountNo" disabled />
              </div>
              <div class="form-group">
                <label>角色</label>
                <input type="text" :value="roleText" disabled />
              </div>
            </div>
          </div>

          <!-- 个人信息 -->
          <div class="form-section">
            <h3 class="section-title">个人信息</h3>
            
            <!-- 权限提示 -->
            <div v-if="!canEditBasicInfo" class="permission-tip">
              <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
                <path d="M8 0a8 8 0 1 1 0 16A8 8 0 0 1 8 0zM7 4v5h2V4H7zm0 6v2h2v-2H7z"/>
              </svg>
              <span>{{ profile.role === 'student' ? '学生只能修改手机号和邮箱' : '教师只能修改手机号和邮箱，如需修改其他信息请联系管理员' }}</span>
            </div>
            
            <div class="form-group">
              <label>姓名</label>
              <input
                type="text"
                v-model="form.name"
                placeholder="请输入姓名"
                :disabled="!canEditBasicInfo"
              />
            </div>

            <div class="form-group">
              <label>手机号</label>
              <input
                type="tel"
                v-model="form.mobile"
                placeholder="请输入手机号"
                maxlength="11"
              />
            </div>

            <div class="form-group">
              <label>邮箱</label>
              <input
                type="email"
                v-model="form.email"
                placeholder="请输入邮箱"
              />
            </div>

            <div class="form-group">
              <label>学院/部门</label>
              <input
                type="text"
                :value="profile.department"
                disabled
              />
            </div>

            <!-- 学生特有字段 -->
            <template v-if="profile.role === 'student'">
              <div class="form-group">
                <label>专业</label>
                <input
                  type="text"
                  v-model="form.major"
                  placeholder="请输入专业"
                  :disabled="!canEditBasicInfo"
                />
              </div>

              <div class="form-group">
                <label>班级</label>
                <input
                  type="text"
                  v-model="form.className"
                  placeholder="请输入班级"
                  :disabled="!canEditBasicInfo"
                />
              </div>
            </template>
          </div>

          <!-- 操作按钮 -->
          <div class="form-actions">
            <button type="submit" class="btn-primary" :disabled="loading">
              <span v-if="!loading">保存修改</span>
              <span v-else>保存中...</span>
            </button>
            <button type="button" class="btn-secondary" @click="goToChangePassword">
              修改密码
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getMyProfile, updateMyProfile, uploadAvatar } from '@/api/profile';
import ImageCropper from '@/components/ImageCropper.vue';

const router = useRouter();
const fileInput = ref(null);
const loading = ref(false);
const showCropper = ref(false);
const cropperImageSrc = ref('');
const profile = ref({
  userId: null,
  accountNo: '',
  role: '',
  name: '',
  department: '',
  mobile: '',
  email: '',
  avatar: '',
  major: '',
  className: '',
  isAdmin: false,
});

const form = ref({
  name: '',
  mobile: '',
  email: '',
  major: '',
  className: '',
});

const roleText = computed(() => {
  if (profile.value.role === 'student') return '学生';
  if (profile.value.role === 'teacher') {
    return profile.value.isAdmin ? '管理员' : '教师';
  }
  return '';
});

const avatarUrl = computed(() => {
  if (profile.value.avatar) {
    return `http://localhost:8080${profile.value.avatar}`;
  }
  return '/favicon.ico'; // 默认头像
});

// 权限控制：管理员可以修改全部，学生只能修改手机和邮箱
const canEditBasicInfo = computed(() => {
  return profile.value.role === 'teacher' && profile.value.isAdmin === true;
});

onMounted(async () => {
  await loadProfile();
});

const loadProfile = async () => {
  try {
    const resp = await getMyProfile();
    if (resp?.data?.code === 0) {
      profile.value = resp.data.data;
      // 初始化表单数据
      form.value = {
        name: profile.value.name || '',
        mobile: profile.value.mobile || '',
        email: profile.value.email || '',
        major: profile.value.major || '',
        className: profile.value.className || '',
      };
    }
  } catch (error) {
    console.error('加载个人信息失败', error);
    alert('加载个人信息失败，请刷新页面重试');
  }
};

const triggerFileInput = () => {
  fileInput.value?.click();
};

const handleFileChange = (event) => {
  const file = event.target.files[0];
  if (!file) return;

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    alert('请选择图片文件');
    event.target.value = '';
    return;
  }

  // 验证文件大小（2MB）
  if (file.size > 2 * 1024 * 1024) {
    alert('图片大小不能超过 2MB');
    event.target.value = '';
    return;
  }

  // 读取文件并显示裁剪弹窗
  const reader = new FileReader();
  reader.onload = (e) => {
    cropperImageSrc.value = e.target.result;
    showCropper.value = true;
  };
  reader.readAsDataURL(file);
  
  // 清空文件输入，允许重复选择同一文件
  event.target.value = '';
};

const handleCropperCancel = () => {
  showCropper.value = false;
  cropperImageSrc.value = '';
};

const handleCropperConfirm = async (blob) => {
  showCropper.value = false;
  cropperImageSrc.value = '';
  
  try {
    loading.value = true;
    const file = new File([blob], 'avatar.jpg', { type: 'image/jpeg' });
    const resp = await uploadAvatar(file);
    if (resp?.data?.code === 0) {
      alert('头像上传成功');
      await loadProfile(); // 重新加载个人信息
      // 触发自定义事件，通知其他组件更新用户信息
      window.dispatchEvent(new CustomEvent('user-profile-updated'));
    } else {
      alert(resp?.data?.message || '头像上传失败');
    }
  } catch (error) {
    console.error('头像上传失败', error);
    alert('头像上传失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const handleSubmit = async () => {
  // 表单验证
  if (form.value.mobile && !/^1[3-9]\d{9}$/.test(form.value.mobile)) {
    alert('手机号格式不正确');
    return;
  }

  if (form.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.value.email)) {
    alert('邮箱格式不正确');
    return;
  }

  try {
    loading.value = true;
    
    // 根据权限控制提交的字段
    let submitData;
    if (canEditBasicInfo.value) {
      // 管理员可以修改全部
      submitData = { ...form.value };
    } else {
      // 学生只能修改手机和邮箱
      submitData = {
        mobile: form.value.mobile,
        email: form.value.email
      };
    }
    
    const resp = await updateMyProfile(submitData);
    if (resp?.data?.code === 0) {
      alert('个人信息已更新');
      await loadProfile();
    } else {
      alert(resp?.data?.message || '更新失败');
    }
  } catch (error) {
    console.error('更新个人信息失败', error);
    alert('更新失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const goToChangePassword = () => {
  router.push('/change-password');
};
</script>

<style scoped>
.profile-page {
  min-height: calc(100vh - 64px);
  background: #f5f7fa;
  padding: 40px 0;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 24px;
}

.profile-card {
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 32px;
  text-align: center;
}

/* 头像区域 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40px;
  padding-bottom: 32px;
  border-bottom: 1px solid #f0f0f0;
}

.avatar-wrapper {
  position: relative;
  width: 120px;
  height: 120px;
  margin-bottom: 12px;
  cursor: pointer;
}

.avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #f0f0f0;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.3s;
  color: white;
  font-size: 12px;
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.avatar-tip {
  font-size: 13px;
  color: #999;
  text-align: center;
}

/* 表单样式 */
.profile-form {
  max-width: 600px;
  margin: 0 auto;
}

.form-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 3px solid #667eea;
}

.permission-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #fff7e6;
  border: 1px solid #ffd591;
  border-radius: 8px;
  color: #d46b08;
  font-size: 13px;
  margin-bottom: 20px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s;
  outline: none;
}

.form-group input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group input:disabled {
  background: #f5f5f5;
  color: #999;
  cursor: not-allowed;
}

/* 按钮 */
.form-actions {
  display: flex;
  gap: 16px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.btn-primary,
.btn-secondary {
  flex: 1;
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: white;
  color: #667eea;
  border: 1px solid #667eea;
}

.btn-secondary:hover {
  background: #f5f7ff;
}

/* 响应式 */
@media (max-width: 768px) {
  .profile-card {
    padding: 24px;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .form-actions {
    flex-direction: column;
  }
}
</style>
