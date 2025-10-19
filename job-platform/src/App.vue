<template>
  <div id="app">
    <AppHeader v-if="showHeader" />
    <main class="main-content" :class="{ 'no-header': !showHeader }">
      <router-view />
    </main>
    <AppFooter v-if="showFooter" />
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import AppHeader from '@/components/AppHeader.vue';
import AppFooter from '@/components/AppFooter.vue';

const route = useRoute();
const showHeader = computed(() => {
  // 登录和修改密码页面不显示Header
  return !['/login', '/change-password'].includes(route.path);
});

const showFooter = computed(() => {
  // 登录和修改密码页面不显示Footer
  return !['/login', '/change-password'].includes(route.path);
});
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #333;
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.main-content.no-header {
  min-height: 100vh;
}

a {
  color: #154f98;
  text-decoration: none;
}

a:hover {
  color: #1a5db8;
}

button {
  font-family: inherit;
}
</style>
