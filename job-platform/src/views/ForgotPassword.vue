<template>
  <div class="forgot-password-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <!-- 忘记密码卡片 -->
    <div class="forgot-card">
      <!-- 返回登录按钮 -->
      <router-link to="/login" class="back-btn" title="返回登录">
        <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
          <path d="M10 18a8 8 0 100-16 8 8 0 000 16zM7.707 9.293a1 1 0 000 1.414l2 2a1 1 0 001.414-1.414L10.414 11H13a1 1 0 100-2h-2.586l.707-.707a1 1 0 00-1.414-1.414l-2 2z"/>
        </svg>
      </router-link>

      <!-- 头部 -->
      <div class="forgot-header">
        <div class="icon-container">
          <div class="icon-circle icon-circle-1"></div>
          <div class="icon-circle icon-circle-2"></div>
          <div class="icon-circle icon-circle-3"></div>
          <svg width="80" height="80" viewBox="0 0 80 80" class="main-icon">
            <defs>
              <linearGradient id="iconGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#667eea" />
                <stop offset="100%" style="stop-color:#764ba2" />
              </linearGradient>
              <filter id="shadow">
                <feDropShadow dx="0" dy="4" stdDeviation="8" flood-color="#667eea" flood-opacity="0.4"/>
              </filter>
            </defs>
            <!-- 钥匙主体 -->
            <g fill="url(#iconGradient)" filter="url(#shadow)">
              <!-- 钥匙头部（圆环） -->
              <circle cx="28" cy="28" r="12" fill="none" stroke="url(#iconGradient)" stroke-width="4"/>
              <circle cx="28" cy="28" r="6" fill="url(#iconGradient)"/>
              <!-- 钥匙身体 -->
              <rect x="35" y="25" width="30" height="6" rx="3" fill="url(#iconGradient)"/>
              <!-- 钥匙齿 -->
              <rect x="50" y="31" width="4" height="8" rx="2" fill="url(#iconGradient)"/>
              <rect x="58" y="31" width="4" height="10" rx="2" fill="url(#iconGradient)"/>
            </g>
            <!-- 装饰性光效 -->
            <circle cx="28" cy="28" r="16" fill="none" stroke="#667eea" stroke-width="1" opacity="0.3">
              <animate attributeName="r" from="16" to="20" dur="2s" repeatCount="indefinite"/>
              <animate attributeName="opacity" from="0.3" to="0" dur="2s" repeatCount="indefinite"/>
            </circle>
          </svg>
        </div>
        <h1 class="title">重置密码</h1>
        <p class="subtitle">安全验证 · 快速找回 · 保护账户</p>
      </div>

      <!-- 步骤指示器 -->
      <div class="steps">
        <div :class="['step', { active: currentStep >= 1, completed: currentStep > 1 }]">
          <div class="step-number">1</div>
          <span>验证身份</span>
        </div>
        <div class="step-line" :class="{ active: currentStep >= 2 }"></div>
        <div :class="['step', { active: currentStep >= 2, completed: currentStep > 2 }]">
          <div class="step-number">2</div>
          <span>安全验证</span>
        </div>
        <div class="step-line" :class="{ active: currentStep >= 3 }"></div>
        <div :class="['step', { active: currentStep >= 3 }]">
          <div class="step-number">3</div>
          <span>重置密码</span>
        </div>
      </div>

      <!-- 错误提示 -->
      <div v-if="errorMsg" class="error-tip">
        <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
          <path d="M8 0a8 8 0 1 1 0 16A8 8 0 0 1 8 0zM7 4v5h2V4H7zm0 6v2h2v-2H7z"/>
        </svg>
        <span>{{ errorMsg }}</span>
      </div>

      <!-- 成功提示 -->
      <div v-if="successMsg" class="success-tip">
        <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
          <path d="M8 0a8 8 0 1 1 0 16A8 8 0 0 1 8 0zm3.354 5.354l-4 4a.5.5 0 0 1-.708 0l-2-2a.5.5 0 1 1 .708-.708L7 8.293l3.646-3.647a.5.5 0 0 1 .708.708z"/>
        </svg>
        <span>{{ successMsg }}</span>
      </div>

      <!-- 步骤1: 验证身份 -->
      <div v-show="currentStep === 1" class="step-content">
        <form @submit.prevent="handleVerifyStudent">
          <div class="form-group">
            <label>学号</label>
            <input
              type="text"
              v-model="studentId"
              placeholder="请输入您的学号"
              @focus="clearMessages"
            />
          </div>
          <div class="form-group">
            <label>姓名</label>
            <input
              type="text"
              v-model="name"
              placeholder="请输入您的真实姓名"
              @focus="clearMessages"
            />
          </div>
          <button type="submit" class="next-btn" :disabled="isLoading">
            <span v-if="!isLoading">下一步</span>
            <span v-else class="loading">
              <svg class="spinner" width="16" height="16" viewBox="0 0 16 16">
                <circle cx="8" cy="8" r="6" stroke="currentColor" stroke-width="2" fill="none" stroke-dasharray="10 30" />
              </svg>
              验证中...
            </span>
          </button>
        </form>
      </div>

      <!-- 步骤2: 安全验证 -->
      <div v-show="currentStep === 2" class="step-content">
        <form @submit.prevent="handleVerifyCode">
          <div class="form-group">
            <label>学号确认</label>
            <input type="text" :value="studentId" disabled />
          </div>
          
          <!-- 验证方式选择 -->
          <div class="verify-method">
            <label class="radio-label" :class="{ active: verifyMethod === 'phone' }">
              <input type="radio" v-model="verifyMethod" value="phone" />
              <span>手机验证</span>
            </label>
            <label class="radio-label" :class="{ active: verifyMethod === 'email' }">
              <input type="radio" v-model="verifyMethod" value="email" />
              <span>邮箱验证</span>
            </label>
          </div>

          <!-- 手机验证 -->
          <div v-if="verifyMethod === 'phone'" class="form-group">
            <label>手机号码</label>
            <input
              type="tel"
              v-model="phone"
              placeholder="请输入您在系统中登记的手机号"
              maxlength="11"
              @focus="clearMessages"
            />
            <p class="hint">请输入您在系统中登记的11位手机号码</p>
          </div>

          <!-- 邮箱验证 -->
          <div v-if="verifyMethod === 'email'" class="form-group">
            <label>电子邮箱</label>
            <input
              type="email"
              v-model="email"
              placeholder="请输入您在系统中登记的邮箱"
              @focus="clearMessages"
            />
            <p class="hint">请输入您在系统中登记的邮箱地址</p>
          </div>

          <div class="button-group">
            <button type="button" class="back-step-btn" @click="currentStep = 1">上一步</button>
            <button type="submit" class="next-btn" :disabled="isLoading">
              <span v-if="!isLoading">验证</span>
              <span v-else class="loading">
                <svg class="spinner" width="16" height="16" viewBox="0 0 16 16">
                  <circle cx="8" cy="8" r="6" stroke="currentColor" stroke-width="2" fill="none" stroke-dasharray="10 30" />
                </svg>
                验证中...
              </span>
            </button>
          </div>
        </form>
      </div>

      <!-- 步骤3: 重置密码 -->
      <div v-show="currentStep === 3" class="step-content">
        <form @submit.prevent="handleResetPassword">
          <div class="form-group">
            <label>新密码</label>
            <div class="password-input-wrapper">
              <input
                :type="showNewPassword ? 'text' : 'password'"
                v-model="newPassword"
                placeholder="请输入新密码（6-20位）"
                @focus="clearMessages"
              />
              <button type="button" class="toggle-password" @click="showNewPassword = !showNewPassword" tabindex="-1">
                <svg v-if="!showNewPassword" width="18" height="18" viewBox="0 0 18 18" fill="currentColor">
                  <path d="M16 8s-3-5.5-8-5.5S0 8 0 8s3 5.5 8 5.5S16 8 16 8zM1.173 8a13.133 13.133 0 0 1 1.66-2.043C4.12 4.668 5.88 3.5 8 3.5c2.12 0 3.879 1.168 5.168 2.457A13.133 13.133 0 0 1 14.828 8c-.058.087-.122.183-.195.288-.335.48-.83 1.12-1.465 1.755C11.879 11.332 10.119 12.5 8 12.5c-2.12 0-3.879-1.168-5.168-2.457A13.134 13.134 0 0 1 1.172 8z"/>
                  <path d="M8 5.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5zM4.5 8a3.5 3.5 0 1 1 7 0 3.5 3.5 0 0 1-7 0z"/>
                </svg>
                <svg v-else width="18" height="18" viewBox="0 0 18 18" fill="currentColor">
                  <path d="m10.79 12.912-1.614-1.615a3.5 3.5 0 0 1-4.474-4.474l-2.06-2.06C.938 6.278 0 8 0 8s3 5.5 8 5.5a7.029 7.029 0 0 0 2.79-.588zM5.21 3.088A7.028 7.028 0 0 1 8 2.5c5 0 8 5.5 8 5.5s-.939 1.721-2.641 3.238l-2.062-2.062a3.5 3.5 0 0 0-4.474-4.474L5.21 3.089z"/>
                  <path d="M5.525 7.646a2.5 2.5 0 0 0 2.829 2.829l-2.83-2.829zm4.95.708-2.829-2.83a2.5 2.5 0 0 1 2.829 2.829zm3.171 6-12-12 .708-.708 12 12-.708.708z"/>
                </svg>
              </button>
            </div>
          </div>
          <div class="form-group">
            <label>确认密码</label>
            <div class="password-input-wrapper">
              <input
                :type="showConfirmPassword ? 'text' : 'password'"
                v-model="confirmPassword"
                placeholder="请再次输入新密码"
                @focus="clearMessages"
              />
              <button type="button" class="toggle-password" @click="showConfirmPassword = !showConfirmPassword" tabindex="-1">
                <svg v-if="!showConfirmPassword" width="18" height="18" viewBox="0 0 18 18" fill="currentColor">
                  <path d="M16 8s-3-5.5-8-5.5S0 8 0 8s3 5.5 8 5.5S16 8 16 8zM1.173 8a13.133 13.133 0 0 1 1.66-2.043C4.12 4.668 5.88 3.5 8 3.5c2.12 0 3.879 1.168 5.168 2.457A13.133 13.133 0 0 1 14.828 8c-.058.087-.122.183-.195.288-.335.48-.83 1.12-1.465 1.755C11.879 11.332 10.119 12.5 8 12.5c-2.12 0-3.879-1.168-5.168-2.457A13.134 13.134 0 0 1 1.172 8z"/>
                  <path d="M8 5.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5zM4.5 8a3.5 3.5 0 1 1 7 0 3.5 3.5 0 0 1-7 0z"/>
                </svg>
                <svg v-else width="18" height="18" viewBox="0 0 18 18" fill="currentColor">
                  <path d="m10.79 12.912-1.614-1.615a3.5 3.5 0 0 1-4.474-4.474l-2.06-2.06C.938 6.278 0 8 0 8s3 5.5 8 5.5a7.029 7.029 0 0 0 2.79-.588zM5.21 3.088A7.028 7.028 0 0 1 8 2.5c5 0 8 5.5 8 5.5s-.939 1.721-2.641 3.238l-2.062-2.062a3.5 3.5 0 0 0-4.474-4.474L5.21 3.089z"/>
                  <path d="M5.525 7.646a2.5 2.5 0 0 0 2.829 2.829l-2.83-2.829zm4.95.708-2.829-2.83a2.5 2.5 0 0 1 2.829 2.829zm3.171 6-12-12 .708-.708 12 12-.708.708z"/>
                </svg>
              </button>
            </div>
          </div>
          <div class="password-tips">
            <p class="tips-title">密码要求：</p>
            <ul>
              <li :class="{ valid: passwordValidation.length }">
                <svg width="12" height="12" viewBox="0 0 12 12" fill="currentColor">
                  <path d="M6 0a6 6 0 100 12A6 6 0 006 0zm2.707 4.707l-3 3a.5.5 0 01-.707 0l-1.5-1.5a.5.5 0 11.707-.707L5.5 6.793l2.646-2.647a.5.5 0 01.708.708z"/>
                </svg>
                长度为6-20位
              </li>
              <li :class="{ valid: passwordValidation.match }">
                <svg width="12" height="12" viewBox="0 0 12 12" fill="currentColor">
                  <path d="M6 0a6 6 0 100 12A6 6 0 006 0zm2.707 4.707l-3 3a.5.5 0 01-.707 0l-1.5-1.5a.5.5 0 11.707-.707L5.5 6.793l2.646-2.647a.5.5 0 01.708.708z"/>
                </svg>
                两次输入一致
              </li>
            </ul>
          </div>
          <div class="button-group">
            <button type="button" class="back-step-btn" @click="currentStep = 2">上一步</button>
            <button type="submit" class="next-btn" :disabled="isLoading || !isPasswordValid">
              <span v-if="!isLoading">完成</span>
              <span v-else class="loading">
                <svg class="spinner" width="16" height="16" viewBox="0 0 16 16">
                  <circle cx="8" cy="8" r="6" stroke="currentColor" stroke-width="2" fill="none" stroke-dasharray="10 30" />
                </svg>
                重置中...
              </span>
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { forgotPassword } from '@/api/auth';

const router = useRouter();

// 当前步骤
const currentStep = ref(1);

// 表单数据
const studentId = ref('');
const name = ref('');
const verifyMethod = ref('phone'); // 验证方式：phone 或 email
const phone = ref('');
const email = ref('');
const newPassword = ref('');
const confirmPassword = ref('');
const showNewPassword = ref(false);
const showConfirmPassword = ref(false);

// 状态
const isLoading = ref(false);
const errorMsg = ref('');
const successMsg = ref('');

// 密码验证
const passwordValidation = computed(() => ({
  length: newPassword.value.length >= 6 && newPassword.value.length <= 20,
  match: newPassword.value && newPassword.value === confirmPassword.value,
}));

const isPasswordValid = computed(() => 
  passwordValidation.value.length && passwordValidation.value.match
);

// 清除提示信息
const clearMessages = () => {
  errorMsg.value = '';
  successMsg.value = '';
};

// 步骤1：验证学生信息
const handleVerifyStudent = async () => {
  clearMessages();

  if (!studentId.value.trim()) {
    errorMsg.value = '请输入学号';
    return;
  }

  if (!name.value.trim()) {
    errorMsg.value = '请输入姓名';
    return;
  }

  isLoading.value = true;

  try {
    const response = await forgotPassword.verifyStudent({
      studentId: studentId.value.trim(),
      name: name.value.trim(),
    });

    if (response?.data?.code === 0) {
      successMsg.value = '身份验证成功';
      setTimeout(() => {
        currentStep.value = 2;
        successMsg.value = '';
      }, 1000);
    } else {
      errorMsg.value = response?.data?.message || '学号或姓名不匹配';
    }
  } catch (error) {
    console.error('验证失败：', error);
    errorMsg.value = '网络异常，请稍后再试';
  } finally {
    isLoading.value = false;
  }
};

// 步骤2：验证手机或邮箱
const handleVerifyCode = async () => {
  clearMessages();

  // 验证手机号
  if (verifyMethod.value === 'phone') {
    if (!phone.value.trim()) {
      errorMsg.value = '请输入手机号码';
      return;
    }
    if (!/^1[3-9]\d{9}$/.test(phone.value.trim())) {
      errorMsg.value = '手机号码格式不正确';
      return;
    }
  }

  // 验证邮箱
  if (verifyMethod.value === 'email') {
    if (!email.value.trim()) {
      errorMsg.value = '请输入邮箱地址';
      return;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value.trim())) {
      errorMsg.value = '邮箱格式不正确';
      return;
    }
  }

  isLoading.value = true;

  try {
    const response = await forgotPassword.verifyContact({
      studentId: studentId.value.trim(),
      verifyMethod: verifyMethod.value,
      phone: verifyMethod.value === 'phone' ? phone.value.trim() : undefined,
      email: verifyMethod.value === 'email' ? email.value.trim() : undefined,
    });

    if (response?.data?.code === 0) {
      successMsg.value = '验证成功';
      setTimeout(() => {
        currentStep.value = 3;
        successMsg.value = '';
      }, 1000);
    } else {
      errorMsg.value = response?.data?.message || '信息验证失败，请检查输入是否正确';
    }
  } catch (error) {
    console.error('验证失败：', error);
    errorMsg.value = '网络异常，请稍后再试';
  } finally {
    isLoading.value = false;
  }
};

// 步骤3：重置密码
const handleResetPassword = async () => {
  clearMessages();

  if (!newPassword.value) {
    errorMsg.value = '请输入新密码';
    return;
  }

  if (!passwordValidation.value.length) {
    errorMsg.value = '密码长度需要6-20位';
    return;
  }

  if (!passwordValidation.value.match) {
    errorMsg.value = '两次输入的密码不一致';
    return;
  }

  isLoading.value = true;

  try {
    const response = await forgotPassword.resetPassword({
      studentId: studentId.value.trim(),
      newPassword: newPassword.value,
    });

    if (response?.data?.code === 0) {
      successMsg.value = '密码重置成功！正在跳转到登录页...';
      setTimeout(() => {
        router.push('/login');
      }, 2000);
    } else {
      errorMsg.value = response?.data?.message || '密码重置失败';
    }
  } catch (error) {
    console.error('重置失败：', error);
    errorMsg.value = '网络异常，请稍后再试';
  } finally {
    isLoading.value = false;
  }
};
</script>

<script>
export default {
  name: 'ForgotPassword',
};
</script>

<style scoped>
.forgot-password-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
  padding: 20px;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 20s infinite ease-in-out;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  right: -50px;
  animation-delay: 3s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  right: 10%;
  animation-delay: 6s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
  }
}

/* 忘记密码卡片 */
.forgot-card {
  width: 100%;
  max-width: 500px;
  background: white;
  border-radius: 24px;
  padding: 32px 40px 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  animation: slideUp 0.6s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 返回按钮 */
.back-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f5f5f5;
  color: #666;
  transition: all 0.3s;
  text-decoration: none;
}

.back-btn:hover {
  background: #667eea;
  color: white;
  transform: translateY(-2px);
}

/* 头部 */
.forgot-header {
  text-align: center;
  margin-bottom: 32px;
}

/* 图标容器 */
.icon-container {
  position: relative;
  display: inline-block;
  margin-bottom: 24px;
  padding: 20px;
}

.main-icon {
  position: relative;
  z-index: 2;
  animation: iconFloat 3s ease-in-out infinite;
}

@keyframes iconFloat {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-12px) rotate(-5deg);
  }
}

/* 装饰性圆圈 */
.icon-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
}

.icon-circle-1 {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse1 3s ease-in-out infinite;
}

.icon-circle-2 {
  width: 140px;
  height: 140px;
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse2 3s ease-in-out infinite;
  animation-delay: 1s;
}

.icon-circle-3 {
  width: 160px;
  height: 160px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse3 3s ease-in-out infinite;
  animation-delay: 2s;
}

@keyframes pulse1 {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 0.15;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.1);
    opacity: 0.1;
  }
}

@keyframes pulse2 {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 0.12;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.15);
    opacity: 0.05;
  }
}

@keyframes pulse3 {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 0.1;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.2);
    opacity: 0.03;
  }
}

.title {
  font-size: 32px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 12px;
  letter-spacing: 1px;
}

.subtitle {
  font-size: 15px;
  color: #666;
  font-weight: 500;
}

/* 步骤指示器 */
.steps {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 32px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.step-number {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  color: #999;
  font-weight: 600;
  transition: all 0.3s;
}

.step.active .step-number {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.step.completed .step-number {
  background: #52c41a;
  color: white;
}

.step span {
  font-size: 12px;
  color: #999;
  transition: all 0.3s;
}

.step.active span {
  color: #667eea;
  font-weight: 600;
}

.step-line {
  flex: 1;
  height: 2px;
  background: #e8e8e8;
  margin: 0 8px;
  margin-bottom: 28px;
  transition: all 0.3s;
}

.step-line.active {
  background: linear-gradient(to right, #667eea, #764ba2);
}

/* 提示信息 */
.error-tip, .success-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-radius: 12px;
  font-size: 14px;
  margin-bottom: 20px;
  animation: slideIn 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  font-weight: 500;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-15px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.error-tip {
  background: linear-gradient(135deg, #fff5f5 0%, #fff2f0 100%);
  border: 2px solid #ffccc7;
  color: #ff4d4f;
}

.error-tip svg {
  animation: shake 0.5s ease;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

.success-tip {
  background: linear-gradient(135deg, #f6ffed 0%, #f0fff4 100%);
  border: 2px solid #b7eb8f;
  color: #52c41a;
}

.success-tip svg {
  animation: checkBounce 0.6s ease;
}

@keyframes checkBounce {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

/* 步骤内容 */
.step-content {
  animation: fadeIn 0.4s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

/* 表单组 */
.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.form-group input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  font-size: 15px;
  transition: all 0.3s;
  outline: none;
}

.form-group input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.form-group input:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

.hint {
  font-size: 12px;
  color: #999;
  margin-top: 6px;
}

/* 密码输入包装器 */
.password-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.password-input-wrapper input {
  width: 100%;
  padding-right: 45px;
}

.toggle-password {
  position: absolute;
  right: 12px;
  background: none;
  border: none;
  cursor: pointer;
  color: #999;
  padding: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.3s;
}

.toggle-password:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
}

.toggle-password:active {
  transform: scale(0.95);
}

/* 验证方式选择 */
.verify-method {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.radio-label {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  user-select: none;
}

.radio-label input[type="radio"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #667eea;
}

.radio-label span {
  font-size: 14px;
  font-weight: 600;
  color: #666;
  transition: all 0.3s;
}

.radio-label:hover {
  border-color: #667eea;
  background: #f5f7fa;
}

.radio-label.active {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.radio-label.active span {
  color: #667eea;
}

/* 密码提示 */
.password-tips {
  background: linear-gradient(135deg, #f8f9ff 0%, #f5f7fa 100%);
  padding: 18px 20px;
  border-radius: 12px;
  margin-bottom: 24px;
  border: 2px solid #e8ecf4;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.06);
}

.tips-title {
  font-size: 13px;
  font-weight: 700;
  color: #667eea;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.tips-title::before {
  content: '🔐';
  font-size: 16px;
}

.password-tips ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.password-tips li {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
  padding: 4px 0;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
}

.password-tips li.valid {
  color: #52c41a;
  font-weight: 600;
}

.password-tips li.valid svg {
  animation: checkPop 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
}

@keyframes checkPop {
  0% {
    transform: scale(0) rotate(-180deg);
    opacity: 0;
  }
  100% {
    transform: scale(1) rotate(0deg);
    opacity: 1;
  }
}

.password-tips li svg {
  flex-shrink: 0;
  width: 16px;
  height: 16px;
  padding: 2px;
  background: white;
  border-radius: 50%;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.password-tips li:last-child {
  margin-bottom: 0;
}

/* 按钮组 */
.button-group {
  display: flex;
  gap: 12px;
}

.back-step-btn {
  flex: 1;
  padding: 14px 24px;
  background: white;
  border: 2px solid #e8e8e8;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.back-step-btn:hover {
  border-color: #667eea;
  color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.back-step-btn:active {
  transform: translateY(0);
}

.next-btn {
  flex: 2;
  padding: 14px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
  position: relative;
  overflow: hidden;
}

.next-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
}

.next-btn:hover:not(:disabled)::before {
  width: 300px;
  height: 300px;
}

.next-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(102, 126, 234, 0.45);
}

.next-btn:active:not(:disabled) {
  transform: translateY(-1px);
}

.next-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.next-btn span {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 6px;
}

.loading {
  display: flex;
  align-items: center;
  gap: 8px;
}

.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 响应式 */
@media (max-width: 480px) {
  .forgot-card {
    padding: 32px 24px;
  }

  .title {
    font-size: 24px;
  }

  .steps {
    margin-bottom: 24px;
  }

  .step span {
    font-size: 10px;
  }

  .step-number {
    width: 32px;
    height: 32px;
    font-size: 14px;
  }
}
</style>
