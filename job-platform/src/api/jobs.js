import axios from 'axios';

/**
 * 搜索职位列表
 * @param {Object} params 搜索参数
 * @returns Promise
 */
export function searchJobs(params) {
  return axios.get('/api/jobs/list', { params });
}

/**
 * 获取职位详情
 * @param {String} platform 平台：boss/zhilian/job51
 * @param {Number} id 职位ID
 * @returns Promise
 */
export function getJobDetail(platform, id) {
  return axios.get(`/api/jobs/detail/${platform}/${id}`);
}

/**
 * 获取统计数据
 * @returns Promise
 */
export function getStatistics() {
  return axios.get('/api/jobs/statistics');
}

/**
 * 获取指定平台的统计数据
 * @param {String} platform 平台
 * @returns Promise
 */
export function getStatisticsByPlatform(platform) {
  return axios.get(`/api/jobs/statistics/${platform}`);
}
