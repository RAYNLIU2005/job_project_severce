<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- 返回首页按钮 -->
      <router-link to="/home" class="back-btn" title="返回首页">
        <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
          <path d="M10 3L2 10h3v7h4v-5h2v5h4v-7h3L10 3z"/>
        </svg>
      </router-link>

      <!-- Logo 和标题 -->
      <div class="login-header">
        <img src="/2.png" alt="Logo" class="logo" />
        <h1 class="title">就业服务平台</h1>
        <p class="subtitle">重庆工程学院</p>
      </div>

      <!-- 表单区域 -->
      <form @submit.prevent="handleLogin" class="login-form">
        <!-- 错误提示 -->
        <div v-if="errorMsg" class="error-tip">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
            <path d="M8 0a8 8 0 1 1 0 16A8 8 0 0 1 8 0zM7 4v5h2V4H7zm0 6v2h2v-2H7z"/>
          </svg>
          <span>{{ errorMsg }}</span>
        </div>

        <!-- 学号输入 -->
        <div class="form-group">
          <label for="studentId">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
              <path d="M8 8a3 3 0 1 0 0-6 3 3 0 0 0 0 6zm0 1c-3.31 0-6 1.79-6 4v1h12v-1c0-2.21-2.69-4-6-4z"/>
            </svg>
          </label>
          <input
            type="text"
            id="studentId"
            v-model="studentId"
            placeholder="请输入学号"
            :class="{ 'input-error': errorField === 'studentId' }"
            @focus="clearError"
          />
        </div>

        <!-- 密码输入 -->
        <div class="form-group">
          <label for="password">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
              <path d="M8 1a3.5 3.5 0 0 0-3.5 3.5V7A1.5 1.5 0 0 0 3 8.5v5A1.5 1.5 0 0 0 4.5 15h7a1.5 1.5 0 0 0 1.5-1.5v-5A1.5 1.5 0 0 0 11.5 7V4.5A3.5 3.5 0 0 0 8 1zm2 6V4.5a2 2 0 1 0-4 0V7h4z"/>
            </svg>
          </label>
          <input
            type="password"
            id="password"
            v-model="password"
            placeholder="请输入密码"
            :class="{ 'input-error': errorField === 'password' }"
            @focus="clearError"
          />
        </div>

        <!-- 记住账号 / 忘记密码 -->
        <div class="form-options">
          <label class="checkbox-label">
            <input type="checkbox" v-model="remember" />
            <span>记住账号</span>
          </label>
          <router-link to="/forgot-password" class="forgot-link">忘记密码?</router-link>
        </div>

        <!-- 登录按钮 -->
        <button type="submit" class="login-btn" :disabled="isLoading">
          <span v-if="!isLoading">登 录</span>
          <span v-else class="loading">
            <svg class="spinner" width="16" height="16" viewBox="0 0 16 16">
              <circle cx="8" cy="8" r="6" stroke="currentColor" stroke-width="2" fill="none" stroke-dasharray="10 30" />
            </svg>
            登录中...
          </span>
        </button>
      </form>

      <!-- 底部提示 -->
      <div class="login-footer">
        <p>首次登录？请使用学号和初始密码登录</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { login as apiLogin } from "@/api/auth";
import { clearLoginCache } from "@/router";

const router = useRouter();
const studentId = ref("");
const password = ref("");
const remember = ref(false);
const isLoading = ref(false);
const errorMsg = ref("");
const errorField = ref("");

const clearError = () => {
  errorMsg.value = "";
  errorField.value = "";
};

onMounted(() => {
  const rememberedId = localStorage.getItem("studentRememberId");
  if (rememberedId) {
    studentId.value = rememberedId;
    remember.value = true;
  }
});

const handleLogin = async () => {
  clearError();

  // 表单验证
  if (!studentId.value.trim()) {
    errorMsg.value = "请输入学号";
    errorField.value = "studentId";
    return;
  }
  if (!password.value.trim()) {
    errorMsg.value = "请输入密码";
    errorField.value = "password";
    return;
  }

  isLoading.value = true;

  try {
    const response = await apiLogin({
      accountNo: studentId.value.trim(),
      role: "",
      password: password.value.trim(),
    });

    if (response?.data?.code === 0) {
      // 处理"记住账号"
      if (remember.value) {
        localStorage.setItem("studentRememberId", studentId.value.trim());
      } else {
        localStorage.removeItem("studentRememberId");
      }
      
      // 清除登录状态缓存
      clearLoginCache();
      
      // 登录成功，跳转首页
      router.push("/home");
    } else {
      errorMsg.value = response?.data?.message || "账号或密码错误";
    }
  } catch (error) {
    console.error("登录出错：", error);
    errorMsg.value = "网络异常，请稍后再试";
  } finally {
    isLoading.value = false;
  }
};
</script>

<script>
export default {
  name: "UserLogin",
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

/* 背景装饰圆圈 */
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
  animation-delay: 0s;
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

/* 登录卡片 */
.login-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 24px;
  padding: 32px 40px;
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
.login-header {
  text-align: center;
  margin-bottom: 24px;
}

.logo {
  width: 220px;
  height: 100px;
  object-fit: contain;
  margin-bottom: 16px;
}

.title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
}

.subtitle {
  font-size: 14px;
  color: #999;
}

/* 表单 */
.login-form {
  margin-bottom: 20px;
}

/* 错误提示 */
.error-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #fff2f0;
  border: 1px solid #ffccc7;
  border-radius: 8px;
  color: #ff4d4f;
  font-size: 14px;
  margin-bottom: 16px;
  animation: shake 0.5s;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-10px); }
  75% { transform: translateX(10px); }
}

/* 表单组 */
.form-group {
  margin-bottom: 16px;
  position: relative;
}

.form-group label {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  pointer-events: none;
  transition: all 0.3s;
}

.form-group input {
  width: 100%;
  padding: 14px 16px 14px 48px;
  border: 2px solid #e8e8e8;
  border-radius: 12px;
  font-size: 15px;
  transition: all 0.3s;
  outline: none;
}

.form-group input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.form-group input:focus ~ label {
  color: #667eea;
}

.form-group input.input-error {
  border-color: #ff4d4f;
}

.form-group input.input-error:focus {
  box-shadow: 0 0 0 4px rgba(255, 77, 79, 0.1);
}

/* 表单选项 */
.form-options {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  user-select: none;
}

.checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #667eea;
}

.forgot-link {
  font-size: 14px;
  color: #667eea;
  text-decoration: none;
  transition: all 0.3s;
}

.forgot-link:hover {
  color: #764ba2;
  text-decoration: underline;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.login-btn:active:not(:disabled) {
  transform: translateY(0);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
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

/* 底部 */
.login-footer {
  text-align: center;
  font-size: 13px;
  color: #999;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 响应式 */
@media (max-width: 480px) {
  .login-card {
    margin: 20px;
    padding: 32px 24px;
  }

  .title {
    font-size: 24px;
  }

  .logo {
    width: 90px;
    height: 90px;
  }
}
</style>
