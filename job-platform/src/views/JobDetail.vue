<template>
  <div class="job-detail-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-container">
      <svg width="64" height="64" viewBox="0 0 64 64" fill="#ff4d4f">
        <path d="M32 8a24 24 0 1 0 0 48 24 24 0 0 0 0-48zm0 36a2 2 0 1 1 0-4 2 2 0 0 1 0 4zm2-8h-4V20h4v16z"/>
      </svg>
      <p class="error-message">{{ error }}</p>
      <button @click="$router.back()" class="back-btn">返回列表</button>
    </div>

    <!-- 职位详情 -->
    <div v-else-if="job" class="job-detail-container">
      <!-- 头部：返回按钮 -->
      <div class="header">
        <button @click="$router.back()" class="back-button">
          <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
            <path d="M9.707 16.707a1 1 0 01-1.414 0l-6-6a1 1 0 010-1.414l6-6a1 1 0 011.414 1.414L5.414 9H17a1 1 0 110 2H5.414l4.293 4.293a1 1 0 010 1.414z"/>
          </svg>
          返回
        </button>
        
        <!-- 平台标识 -->
        <span :class="['platform-badge', job.platform]">
          {{ getPlatformName(job.platform) }}
        </span>
      </div>

      <!-- 职位卡片 -->
      <div class="job-card">
        <!-- 职位标题和薪资 -->
        <div class="job-header">
          <h1 class="job-title">{{ job.jobTitle }}</h1>
          <div class="salary">{{ job.salary || '面议' }}</div>
        </div>

        <!-- 职位标签 -->
        <div class="job-tags">
          <span v-if="job.experience" class="tag">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="2" y="7" width="20" height="14" rx="2" ry="2"></rect>
              <path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"></path>
            </svg>
            {{ job.experience }}
          </span>
          <span v-if="job.education" class="tag">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 10v6M2 10l10-5 10 5-10 5z"></path>
              <path d="M6 12v5c3 3 9 3 12 0v-5"></path>
            </svg>
            {{ job.education }}
          </span>
          <span v-if="job.city" class="tag">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
              <circle cx="12" cy="10" r="3"></circle>
            </svg>
            {{ job.city }}{{ job.district ? ' · ' + job.district : '' }}
          </span>
        </div>

        <!-- 公司信息 -->
        <div class="company-info">
          <h2 class="company-name">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 21h18"></path>
              <path d="M9 8h1"></path>
              <path d="M9 12h1"></path>
              <path d="M9 16h1"></path>
              <path d="M14 8h1"></path>
              <path d="M14 12h1"></path>
              <path d="M14 16h1"></path>
              <path d="M5 21V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16"></path>
            </svg>
            {{ job.companyName }}
          </h2>
          <div class="company-meta">
            <span v-if="job.companyType">{{ job.companyType }}</span>
            <span v-if="job.companySize">{{ job.companySize }}</span>
            <span v-if="job.industry">{{ job.industry }}</span>
          </div>
        </div>

        <!-- 发布时间 -->
        <div v-if="job.publishTime || job.lastSeen" class="publish-time">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="10"></circle>
            <polyline points="12 6 12 12 16 14"></polyline>
          </svg>
          <span v-if="job.publishTime">发布于 {{ formatTime(job.publishTime) }}</span>
          <span v-else-if="job.lastSeen">更新于 {{ formatTime(job.lastSeen) }}</span>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <!-- 如果有原网站链接，提供跳转按钮 -->
          <a v-if="job.jobLink" :href="job.jobLink" target="_blank" class="primary-btn">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"></path>
              <polyline points="15 3 21 3 21 9"></polyline>
              <line x1="10" y1="14" x2="21" y2="3"></line>
            </svg>
            查看原网站
          </a>
          
          <button @click="copyJobInfo" class="secondary-btn">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect>
              <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
            </svg>
            复制职位信息
          </button>
        </div>
      </div>

      <!-- 提示信息 -->
      <div class="tips-card">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#faad14" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="10"></circle>
          <line x1="12" y1="16" x2="12" y2="12"></line>
          <line x1="12" y1="8" x2="12.01" y2="8"></line>
        </svg>
        <div class="tips-content">
          <p class="tips-title">温馨提示</p>
          <p class="tips-text">本平台聚合了多个招聘网站的职位信息供您查看。点击"查看原网站"可前往职位来源网站投递简历。</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { getJobDetail } from '@/api/jobs';

const route = useRoute();

const loading = ref(true);
const error = ref('');
const job = ref(null);

// 获取职位详情
const fetchJobDetail = async () => {
  try {
    loading.value = true;
    error.value = '';
    
    const { id } = route.params;
    
    // 解析ID格式：platform_id
    const [platform, jobId] = id.split('_');
    
    if (!platform || !jobId) {
      error.value = '职位ID格式错误';
      return;
    }
    
    const response = await getJobDetail(platform, jobId);
    
    if (response?.data?.code === 0) {
      job.value = response.data.data;
    } else {
      error.value = response?.data?.message || '获取职位详情失败';
    }
  } catch (err) {
    console.error('获取职位详情失败：', err);
    error.value = '网络错误，请稍后重试';
  } finally {
    loading.value = false;
  }
};

// 获取平台名称
const getPlatformName = (platform) => {
  const platformMap = {
    boss: 'Boss直聘',
    zhilian: '智联招聘',
    job51: '前程无忧',
  };
  return platformMap[platform] || platform;
};

// 格式化时间
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  const now = new Date();
  const diff = now - date;
  
  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;
  
  if (diff < hour) {
    return `${Math.floor(diff / minute)}分钟前`;
  } else if (diff < day) {
    return `${Math.floor(diff / hour)}小时前`;
  } else if (diff < 7 * day) {
    return `${Math.floor(diff / day)}天前`;
  } else {
    return date.toLocaleDateString('zh-CN');
  }
};

// 复制职位信息
const copyJobInfo = () => {
  if (!job.value) return;
  
  const text = `
职位：${job.value.jobTitle}
公司：${job.value.companyName}
薪资：${job.value.salary || '面议'}
经验：${job.value.experience || '不限'}
学历：${job.value.education || '不限'}
地点：${job.value.city}${job.value.district ? ' · ' + job.value.district : ''}
链接：${job.value.jobLink || '无'}
  `.trim();
  
  navigator.clipboard.writeText(text).then(() => {
    alert('职位信息已复制到剪贴板');
  }).catch(() => {
    alert('复制失败，请手动复制');
  });
};

onMounted(() => {
  fetchJobDetail();
});
</script>

<script>
export default {
  name: "JobDetailPage",
};
</script>

<style scoped>
.job-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 20px;
}

.spinner {
  width: 48px;
  height: 48px;
  border: 4px solid #e8e8e8;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-container p {
  font-size: 16px;
  color: #666;
}

/* 错误状态 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 20px;
}

.error-message {
  font-size: 18px;
  color: #ff4d4f;
  margin: 16px 0;
}

.back-btn {
  padding: 12px 32px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-btn:hover {
  background: #5568d3;
  transform: translateY(-2px);
}

/* 详情容器 */
.job-detail-container {
  max-width: 900px;
  margin: 0 auto;
}

/* 头部 */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.back-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: white;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  font-size: 15px;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
}

.back-button:hover {
  color: #667eea;
  border-color: #667eea;
  transform: translateX(-4px);
}

.platform-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: white;
}

.platform-badge.boss {
  background: linear-gradient(135deg, #00c9ff 0%, #92fe9d 100%);
}

.platform-badge.zhilian {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.platform-badge.job51 {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  color: #333;
}

/* 职位卡片 */
.job-card {
  background: white;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  gap: 20px;
}

.job-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin: 0;
  flex: 1;
}

.salary {
  font-size: 24px;
  font-weight: 700;
  color: #ff6b6b;
  white-space: nowrap;
}

/* 标签 */
.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
}

.tag {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
}

.tag svg {
  opacity: 0.6;
}

/* 公司信息 */
.company-info {
  padding: 20px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 20px;
}

.company-name {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.company-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 14px;
  color: #999;
}

.company-meta span {
  position: relative;
}

.company-meta span:not(:last-child)::after {
  content: '·';
  position: absolute;
  right: -10px;
}

/* 发布时间 */
.publish-time {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #999;
  margin-bottom: 24px;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 12px;
}

.primary-btn, .secondary-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px 24px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  text-decoration: none;
}

.primary-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
}

.primary-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(102, 126, 234, 0.3);
}

.secondary-btn {
  background: white;
  color: #667eea;
  border: 2px solid #667eea;
}

.secondary-btn:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}

/* 提示卡片 */
.tips-card {
  display: flex;
  gap: 16px;
  background: #fffbea;
  border: 1px solid #fadb14;
  border-radius: 12px;
  padding: 20px;
}

.tips-content {
  flex: 1;
}

.tips-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.tips-text {
  font-size: 14px;
  color: #666;
  margin: 0;
  line-height: 1.6;
}

/* 响应式 */
@media (max-width: 768px) {
  .job-detail-page {
    padding: 16px;
  }
  
  .job-card {
    padding: 20px;
  }
  
  .job-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .job-title {
    font-size: 22px;
  }
  
  .salary {
    font-size: 20px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .tips-card {
    flex-direction: column;
    padding: 16px;
  }
}
</style>
