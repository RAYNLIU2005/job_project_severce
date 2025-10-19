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
