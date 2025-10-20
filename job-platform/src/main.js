import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import axios from "axios";

// 全局 Axios 配置：携带会话 Cookie，走 /api 代理
axios.defaults.withCredentials = true;

// 添加响应拦截器 - 处理401未登录错误
axios.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      // 未登录或登录过期，跳转到登录页
      const currentPath = router.currentRoute.value.path;
      if (currentPath !== '/login' && currentPath !== '/forgot-password') {
        console.warn('登录已过期，跳转到登录页');
        router.push('/login');
      }
    }
    return Promise.reject(error);
  }
);

createApp(App).use(router).mount("#app");
