<template>
  <header class="app-header">
    <div class="header-container">
      <!-- Logo -->
      <router-link to="/home" class="logo">
        <img src="/favicon.ico" alt="重庆工程学院" class="logo-img" />
        <span class="logo-text">就业服务平台</span>
      </router-link>

      <!-- 主导航 -->
      <nav class="main-nav">
        <router-link to="/home" class="nav-item" active-class="active">首页</router-link>
        <router-link to="/jobs" class="nav-item" active-class="active">信息发布</router-link>
        <a href="https://a.cqie.edu.cn/cas/login?service=https%3A%2F%2Fi.cqie.edu.cn%2Fportal_main%2FtoPortalPage" target="_blank" class="nav-item">单位服务</a>
        <a href="#" class="nav-item">就业指导</a>
        <a href="https://www.bilibili.com/" target="_blank" class="nav-item">就业学习平台</a>
        <a href="#" class="nav-item">政策法规</a>
      </nav>

      <!-- 右侧操作区 -->
      <div class="header-actions">
        <!-- 搜索框 -->
        <div class="search-box">
          <input
            type="text"
            v-model="searchQuery"
            placeholder="搜索岗位、公司..."
            @keyup.enter="handleSearch"
            @input="handleInput"
            class="search-input"
          />
          <!-- 清空按钮 -->
          <button v-if="searchQuery" @click="clearSearch" class="clear-btn" title="清空">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
          <!-- 搜索按钮 -->
          <button @click="handleSearch" class="search-btn" title="搜索">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
              <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001c.03.04.062.078.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1.007 1.007 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0z"/>
            </svg>
          </button>
        </div>

        <!-- 用户菜单 -->
        <div class="user-menu" @click="toggleUserDropdown" v-if="isLoggedIn">
          <img :src="userAvatar" alt="头像" class="user-avatar" />
          <span>{{ userName }}</span>
          
          <!-- 下拉菜单 -->
          <div v-if="showUserDropdown" class="dropdown-menu">
            <router-link to="/profile" class="dropdown-item">个人中心</router-link>
            <a @click.prevent="handleLogout" class="dropdown-item">退出登录</a>
          </div>
        </div>

        <router-link v-else to="/login" class="login-btn">登录</router-link>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { sessionInfo, logout } from '@/api/auth';
import { getMyProfile } from '@/api/profile';

const router = useRouter();
const searchQuery = ref('');
const showUserDropdown = ref(false);
const userSession = ref(null);
const userProfile = ref(null);

const isLoggedIn = computed(() => !!userSession.value);
const userName = computed(() => {
  if (userProfile.value?.name) {
    return userProfile.value.name;
  }
  if (userSession.value) {
    return userSession.value.accountNo || '用户';
  }
  return '';
});

const userAvatar = computed(() => {
  if (userProfile.value?.avatar) {
    return `http://localhost:8080${userProfile.value.avatar}`;
  }
  return '/favicon.ico'; // 默认头像使用favicon.ico
});

onMounted(async () => {
  try {
    const resp = await sessionInfo();
    if (resp?.data?.code === 0) {
      userSession.value = resp.data.data;
      // 获取用户详细信息（姓名、头像等）
      await loadUserProfile();
    }
  } catch (e) {
    console.warn('获取会话失败', e);
  }
  
  // 监听用户信息更新事件
  window.addEventListener('user-profile-updated', loadUserProfile);
});

const loadUserProfile = async () => {
  try {
    const resp = await getMyProfile();
    if (resp?.data?.code === 0) {
      userProfile.value = resp.data.data;
    }
  } catch (e) {
    console.warn('获取用户信息失败', e);
  }
};

const handleSearch = () => {
  const keyword = searchQuery.value.trim();
  if (keyword) {
    // 保存搜索历史
    saveSearchHistory(keyword);
    // 跳转到职位列表页并传递搜索参数
    router.push({ path: '/jobs', query: { q: keyword } });
    console.log('🔍 执行搜索:', keyword);
  }
};

const clearSearch = () => {
  searchQuery.value = '';
  console.log('🗑️ 清空搜索框');
};

const handleInput = () => {
  // 可以在这里添加实时搜索建议功能
};

const saveSearchHistory = (keyword) => {
  try {
    let history = JSON.parse(localStorage.getItem('searchHistory') || '[]');
    // 去重并添加到历史记录开头
    history = history.filter(item => item !== keyword);
    history.unshift(keyword);
    // 只保留最近10条
    history = history.slice(0, 10);
    localStorage.setItem('searchHistory', JSON.stringify(history));
  } catch (e) {
    console.warn('保存搜索历史失败', e);
  }
};

const toggleUserDropdown = () => {
  showUserDropdown.value = !showUserDropdown.value;
};

const handleLogout = async () => {
  try {
    await logout();
  } catch (e) {
    console.warn('登出失败', e);
  }
  userSession.value = null;
  showUserDropdown.value = false;
  router.push('/login');
};
</script>

<style scoped>
.app-header {
  background: linear-gradient(135deg, #154f98 0%, #1a5db8 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  color: white;
}

.logo-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  padding: 4px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
}

.main-nav {
  display: flex;
  gap: 4px;
  flex: 1;
  justify-content: center;
  max-width: 800px;
}

.nav-item {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  padding: 8px 20px;
  border-radius: 4px;
  transition: all 0.3s;
  font-size: 15px;
  white-space: nowrap;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.15);
  color: white;
}

.nav-item.active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  font-weight: 500;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-box {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.3s;
}

.search-box:focus-within {
  background: rgba(255, 255, 255, 0.3);
  box-shadow: 0 0 0 2px rgba(255, 255, 255, 0.3);
}

.search-input {
  border: none;
  background: transparent;
  padding: 8px 16px;
  color: white;
  width: 200px;
  outline: none;
  font-size: 14px;
}

.search-input::placeholder {
  color: rgba(255, 255, 255, 0.7);
}

.search-btn {
  background: transparent;
  border: none;
  color: white;
  padding: 8px 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.search-btn:hover {
  opacity: 0.8;
}

.clear-btn {
  background: transparent;
  border: none;
  color: rgba(255, 255, 255, 0.7);
  padding: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: all 0.2s;
}

.clear-btn:hover {
  color: white;
  transform: scale(1.1);
}

.user-menu {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: all 0.3s;
}

.user-menu:hover {
  background: rgba(255, 255, 255, 0.15);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  min-width: 150px;
  overflow: hidden;
}

.dropdown-item {
  display: block;
  padding: 12px 16px;
  color: #333;
  text-decoration: none;
  transition: all 0.2s;
  cursor: pointer;
}

.dropdown-item:hover {
  background: #f5f5f5;
}

.login-btn {
  background: white;
  color: #154f98;
  padding: 8px 24px;
  border-radius: 20px;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.3s;
}

.login-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

@media (max-width: 1024px) {
  .main-nav {
    display: none;
  }
  
  .search-input {
    width: 150px;
  }
}
</style>
