import axios from 'axios';

export function login(payload) {
  return axios.post('/api/auth/login', payload);
}

export function logout() {
  return axios.post('/api/auth/logout');
}

export function sessionInfo() {
  return axios.get('/api/auth/session');
}

export function changePassword(payload) {
  return axios.post('/api/auth/change-password', payload);
}

export function adminResetPassword(payload) {
  return axios.post('/api/auth/admin/reset-password', payload);
}

// 忘记密码相关接口
export const forgotPassword = {
  // 步骤1：验证学生信息
  verifyStudent(payload) {
    return axios.post('/api/auth/forgot-password/verify-student', payload);
  },
  // 步骤2：验证联系方式（手机或邮箱）
  verifyContact(payload) {
    return axios.post('/api/auth/forgot-password/verify-contact', payload);
  },
  // 步骤3：重置密码
  resetPassword(payload) {
    return axios.post('/api/auth/forgot-password/reset', payload);
  },
};
