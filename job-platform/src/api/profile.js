import axios from 'axios';

/**
 * 获取个人信息
 */
export function getMyProfile() {
  return axios.get('/api/profile/me');
}

/**
 * 更新个人信息
 */
export function updateMyProfile(data) {
  return axios.put('/api/profile/me', data);
}

/**
 * 上传头像
 */
export function uploadAvatar(file) {
  const formData = new FormData();
  formData.append('file', file);
  return axios.post('/api/profile/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
}
