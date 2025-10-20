<template>
  <div class="jobs-page">
    <div class="container">
      <!-- 平台切换 -->
      <section class="platform-tabs">
        <div class="tabs">
          <div
            v-for="tab in platformTabs"
            :key="tab.value"
            :class="['tab', { active: searchParams.platform === tab.value }]"
            @click="changePlatform(tab.value)"
          >
            <span class="tab-icon">{{ tab.icon }}</span>
            <span class="tab-label">{{ tab.label }}</span>
          </div>
        </div>
      </section>

      <!-- 搜索和筛选 -->
      <section class="search-section">
        <div class="search-bar">
          <input
            v-model="searchParams.keyword"
            type="text"
            placeholder="搜索职位名称或公司名称..."
            class="search-input"
            @keyup.enter="handleSearch"
          />
          <button class="search-btn" @click="handleSearch">
            <span>🔍</span>
            <span>搜索</span>
          </button>
        </div>

        <div class="filters">
          <select v-model="searchParams.city" @change="handleSearch" class="filter-select">
            <option value="">全部城市</option>
            <option value="重庆">重庆</option>
            <option value="成都">成都</option>
            <option value="北京">北京</option>
            <option value="上海">上海</option>
            <option value="广州">广州</option>
            <option value="深圳">深圳</option>
          </select>

          <select v-model="searchParams.education" @change="handleSearch" class="filter-select">
            <option value="">全部学历</option>
            <option value="不限">不限</option>
            <option value="大专">大专</option>
            <option value="本科">本科</option>
            <option value="硕士">硕士</option>
            <option value="博士">博士</option>
          </select>

          <select v-model="searchParams.experience" @change="handleSearch" class="filter-select">
            <option value="">全部经验</option>
            <option value="不限">不限</option>
            <option value="1年以内">1年以内</option>
            <option value="1-3年">1-3年</option>
            <option value="3-5年">3-5年</option>
            <option value="5-10年">5-10年</option>
            <option value="10年以上">10年以上</option>
          </select>

          <select v-model="searchParams.timeRange" @change="handleSearch" class="filter-select time-range">
            <option value="3days">最近3天</option>
            <option value="7days">最近7天</option>
            <option value="30days">最近30天</option>
            <option value="90days">最近90天</option>
            <option value="all">全部时间</option>
          </select>

          <button class="reset-btn" @click="resetSearch">重置</button>
        </div>
      </section>

      <!-- 当前筛选提示 -->
      <div class="filter-tips" v-if="searchParams.timeRange !== 'all'">
        <span class="tip-icon">📅</span>
        <span class="tip-text">当前显示：{{ getTimeRangeLabel(searchParams.timeRange) }}的职位</span>
        <button class="tip-btn" @click="searchParams.timeRange = 'all'; handleSearch();">
          查看全部
        </button>
      </div>

      <!-- 统计卡片 -->
      <section class="statistics-section">
        <div class="stat-card">
          <div class="stat-icon">📊</div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalJobs?.toLocaleString() || 0 }}</div>
            <div class="stat-label">总职位数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">🆕</div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.todayNew?.toLocaleString() || 0 }}</div>
            <div class="stat-label">今日新增</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">📈</div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.weekNew?.toLocaleString() || 0 }}</div>
            <div class="stat-label">本周新增</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">💼</div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.monthNew?.toLocaleString() || 0 }}</div>
            <div class="stat-label">本月新增</div>
          </div>
        </div>
      </section>

      <!-- 职位列表 -->
      <section class="jobs-section">
        <div class="section-header">
          <h3>职位列表</h3>
          <div class="result-info">共找到 <strong>{{ total.toLocaleString() }}</strong> 个职位</div>
        </div>

        <div v-if="loading" class="loading">
          <div class="spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="jobs.length === 0" class="empty">
          <div class="empty-icon">📭</div>
          <p>暂无职位信息</p>
        </div>

        <div v-else class="job-list">
          <div 
            v-for="job in jobs" 
            :key="job.id" 
            class="job-card"
            @click="$router.push(`/job/${job.id}`)"
          >
            <div class="job-header">
              <h4 class="job-title">{{ job.jobTitle }}</h4>
              <span class="job-salary">{{ job.salary }}</span>
            </div>
            <div class="job-company">
              <span class="company-icon">🏢</span>
              <span class="company-name">{{ job.companyName }}</span>
            </div>
            <div class="job-tags">
              <span v-if="job.city" class="tag">📍 {{ job.city }}</span>
              <span v-if="job.education" class="tag">🎓 {{ job.education }}</span>
              <span v-if="job.experience" class="tag">💼 {{ job.experience }}</span>
              <span class="tag platform-tag">{{ getPlatformName(job.platform) }}</span>
            </div>
            <div class="job-footer">
              <span class="job-time">{{ formatTime(job.publishTime) }}</span>
              <router-link
                :to="`/job/${job.id}`"
                class="job-link"
              >
                查看详情 →
              </router-link>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div v-if="total > searchParams.size" class="pagination">
          <button
            class="page-btn"
            :disabled="searchParams.page === 1"
            @click="changePage(searchParams.page - 1)"
          >
            ‹ 上一页
          </button>
          <div class="page-numbers">
            <button
              v-for="page in visiblePages"
              :key="page"
              :class="['page-number', { active: page === searchParams.page }]"
              @click="changePage(page)"
            >
              {{ page }}
            </button>
          </div>
          <button
            class="page-btn"
            :disabled="searchParams.page >= totalPages"
            @click="changePage(searchParams.page + 1)"
          >
            下一页 ›
          </button>
          
          <!-- 页码跳转 -->
          <div class="page-jump">
            <span class="jump-label">前往</span>
            <input
              v-model.number="jumpPage"
              type="number"
              min="1"
              :max="totalPages"
              class="jump-input"
              @keyup.enter="handleJump"
            />
            <span class="jump-label">页</span>
            <button class="jump-btn" @click="handleJump">跳转</button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router';
import { searchJobs, getStatistics } from '@/api/jobs';

const route = useRoute();

// 平台标签
const platformTabs = [
  { value: 'all', label: '全部', icon: '🌐' },
  { value: 'boss', label: 'Boss直聘', icon: '💼' },
  { value: 'zhilian', label: '智联招聘', icon: '📋' },
  { value: 'job51', label: '51Job', icon: '🔍' },
];

// 搜索参数
const searchParams = reactive({
  platform: 'all',
  keyword: '',
  city: '',
  education: '',
  experience: '',
  page: 1,
  size: 20,
  timeRange: '3days', // 默认最近3天
});

// 数据
const jobs = ref([]);
const total = ref(0); // 从后端获取真实总数
const loading = ref(false);
const statistics = ref({});
const jumpPage = ref(1); // 跳转页码

// 总页数（最多10页）
const totalPages = computed(() => {
  const calculatedPages = Math.ceil(total.value / searchParams.size);
  return Math.min(calculatedPages, 10); // 限制最多10页
});

// 可见页码
const visiblePages = computed(() => {
  const current = searchParams.page;
  const total = totalPages.value;
  const pages = [];
  
  if (total <= 7) {
    for (let i = 1; i <= total; i++) {
      pages.push(i);
    }
  } else {
    if (current <= 4) {
      for (let i = 1; i <= 5; i++) pages.push(i);
      pages.push('...');
      pages.push(total);
    } else if (current >= total - 3) {
      pages.push(1);
      pages.push('...');
      for (let i = total - 4; i <= total; i++) pages.push(i);
    } else {
      pages.push(1);
      pages.push('...');
      for (let i = current - 1; i <= current + 1; i++) pages.push(i);
      pages.push('...');
      pages.push(total);
    }
  }
  
  return pages;
});

// 获取职位列表
const fetchJobs = async () => {
  loading.value = true;
  console.log('===== 开始获取职位列表 =====');
  console.log('请求参数:', searchParams);
  
  try {
    const resp = await searchJobs(searchParams);
    console.log('API响应:', resp?.data);
    
    if (resp?.data?.code === 0) {
      const data = resp.data.data;
      jobs.value = data.records || [];
      total.value = data.total || 0;
      
      console.log('✅ 数据获取成功:');
      console.log('  - 当前页:', data.current);
      console.log('  - 每页条数:', data.size);
      console.log('  - 本页数据:', jobs.value.length, '条');
      console.log('  - 总数据:', total.value, '条');
      console.log('  - 总页数:', totalPages.value, '页');
      console.log('  - 是否显示分页:', total.value > 0);
    } else {
      console.error('❌ API返回错误:', resp?.data);
    }
  } catch (error) {
    console.error('❌ 获取职位列表失败:', error);
    alert('获取职位列表失败，请稍后重试');
  } finally {
    loading.value = false;
    console.log('===== 职位列表获取结束 =====\n');
  }
};

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const resp = await getStatistics();
    if (resp?.data?.code === 0) {
      statistics.value = resp.data.data;
    }
  } catch (error) {
    console.error('获取统计数据失败:', error);
  }
};

// 切换平台
const changePlatform = (platform) => {
  searchParams.platform = platform;
  searchParams.page = 1;
  fetchJobs();
};

// 搜索
const handleSearch = () => {
  searchParams.page = 1;
  fetchJobs();
};

// 重置搜索
const resetSearch = () => {
  searchParams.keyword = '';
  searchParams.city = '';
  searchParams.education = '';
  searchParams.experience = '';
  searchParams.timeRange = '3days'; // 重置为默认3天
  searchParams.page = 1;
  fetchJobs();
};

// 切换页码
const changePage = (page) => {
  if (typeof page === 'number' && page >= 1 && page <= totalPages.value) {
    console.log('🔄 切换到第', page, '页');
    searchParams.page = page;
    console.log('发送请求参数:', { ...searchParams });
    
    // 调用真实API获取数据
    fetchJobs();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  } else {
    console.log('❌ 页码无效:', page, '有效范围: 1-', totalPages.value);
  }
};

// 页码跳转
const handleJump = () => {
  if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
    changePage(jumpPage.value);
  } else {
    alert(`请输入1-${totalPages.value}之间的页码`);
  }
};

// 获取平台名称
const getPlatformName = (platform) => {
  const names = {
    boss: 'Boss直聘',
    zhilian: '智联招聘',
    job51: '51Job',
  };
  return names[platform] || platform;
};

// 获取时间范围标签
const getTimeRangeLabel = (timeRange) => {
  const labels = {
    '3days': '最近3天',
    '7days': '最近7天',
    '30days': '最近30天',
    '90days': '最近90天',
    'all': '全部时间'
  };
  return labels[timeRange] || '最近3天';
};

// 格式化时间
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  const now = new Date();
  const diff = now - date;
  
  if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`;
  } else if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`;
  } else if (diff < 2592000000) {
    return `${Math.floor(diff / 86400000)}天前`;
  } else {
    return date.toLocaleDateString();
  }
};

onMounted(() => {
  // 从URL参数获取搜索关键词
  if (route.query.q) {
    searchParams.keyword = route.query.q;
    console.log('🔍 从URL获取搜索关键词:', route.query.q);
  }
  
  // 获取真实数据
  fetchJobs();
  fetchStatistics();
  
  console.log('✅ 页面初始化，开始加载数据...');
});

// 监听URL参数变化
watch(() => route.query.q, (newQuery) => {
  if (newQuery) {
    searchParams.keyword = newQuery;
    searchParams.page = 1;
    fetchJobs();
    console.log('🔍 URL搜索参数变化，执行搜索:', newQuery);
  }
});
</script>

<style scoped>
.jobs-page {
  background: #f5f7fa;
  min-height: 100vh;
  padding: 24px 0;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

/* 平台切换 */
.platform-tabs {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.tabs {
  display: flex;
  gap: 12px;
}

.tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border-radius: 8px;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 500;
}

.tab:hover {
  background: #e8ecf1;
}

.tab.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.tab-icon {
  font-size: 20px;
}

/* 搜索区域 */
.search-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.search-input {
  flex: 1;
  padding: 12px 16px;
  border: 2px solid #e8ecf1;
  border-radius: 8px;
  font-size: 15px;
  transition: all 0.3s;
}

.search-input:focus {
  outline: none;
  border-color: #667eea;
}

.search-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.filters {
  display: flex;
  gap: 12px;
}

.filter-select {
  flex: 1;
  padding: 10px 12px;
  border: 2px solid #e8ecf1;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.filter-select:hover {
  border-color: #667eea;
}

.filter-select.time-range {
  min-width: 120px;
  font-weight: 500;
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
}

.reset-btn {
  padding: 10px 24px;
  background: #f5f7fa;
  border: 2px solid #e8ecf1;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.reset-btn:hover {
  background: #e8ecf1;
}

/* 筛选提示 */
.filter-tips {
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  padding: 12px 20px;
  border-radius: 12px;
  margin-bottom: 16px;
  border: 2px solid rgba(102, 126, 234, 0.2);
}

.tip-icon {
  font-size: 20px;
}

.tip-text {
  flex: 1;
  font-size: 14px;
  color: #667eea;
  font-weight: 500;
}

.tip-btn {
  padding: 6px 16px;
  background: white;
  border: 2px solid #667eea;
  border-radius: 6px;
  color: #667eea;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.tip-btn:hover {
  background: #667eea;
  color: white;
}

/* 统计卡片 */
.statistics-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  font-size: 36px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}

/* 职位列表 */
.jobs-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f0f0;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
}

.result-info {
  font-size: 14px;
  color: #666;
}

.result-info strong {
  color: #667eea;
  font-weight: 700;
}

.loading {
  text-align: center;
  padding: 60px 0;
}

.spinner {
  width: 40px;
  height: 40px;
  margin: 0 auto 16px;
  border: 4px solid #f0f0f0;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.job-list {
  display: grid;
  gap: 16px;
}

.job-card {
  padding: 20px;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  transition: all 0.3s;
  cursor: pointer;
}

.job-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.job-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.job-salary {
  font-size: 18px;
  font-weight: 700;
  color: #f5576c;
}

.job-company {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  color: #666;
  font-size: 15px;
}

.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.tag {
  padding: 4px 12px;
  background: #f5f7fa;
  border-radius: 6px;
  font-size: 13px;
  color: #666;
}

.platform-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.job-time {
  font-size: 13px;
  color: #999;
}

.job-link {
  color: #667eea;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}

.job-link:hover {
  color: #764ba2;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 2px solid #f0f0f0;
}

.page-btn {
  padding: 8px 16px;
  background: white;
  border: 2px solid #e8ecf1;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.page-btn:hover:not(:disabled) {
  border-color: #667eea;
  color: #667eea;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 8px;
}

.page-number {
  min-width: 36px;
  height: 36px;
  padding: 0 8px;
  background: white;
  border: 2px solid #e8ecf1;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.page-number:hover {
  border-color: #667eea;
  color: #667eea;
}

.page-number.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
}

/* 页码跳转 */
.page-jump {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 16px;
  padding-left: 16px;
  border-left: 2px solid #e8ecf1;
}

.jump-label {
  font-size: 14px;
  color: #666;
}

.jump-input {
  width: 50px;
  height: 36px;
  padding: 0 8px;
  border: 2px solid #e8ecf1;
  border-radius: 8px;
  text-align: center;
  font-size: 14px;
  transition: all 0.3s;
}

.jump-input:focus {
  outline: none;
  border-color: #667eea;
}

.jump-input::-webkit-inner-spin-button,
.jump-input::-webkit-outer-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.jump-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  color: white;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.jump-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.jump-btn:active {
  transform: translateY(0);
}

@media (max-width: 768px) {
  .tabs {
    flex-wrap: wrap;
  }

  .filters {
    flex-direction: column;
  }

  .statistics-section {
    grid-template-columns: repeat(2, 1fr);
  }

  .job-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .pagination {
    flex-wrap: wrap;
  }

  .page-jump {
    margin-left: 0;
    padding-left: 0;
    border-left: none;
    width: 100%;
    justify-content: center;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 2px solid #e8ecf1;
  }
}
</style>
