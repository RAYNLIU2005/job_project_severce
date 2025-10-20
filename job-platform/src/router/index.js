import { createRouter, createWebHistory } from "vue-router";
import Home from "@/views/Home.vue";
import Jobs from "@/views/Jobs.vue";
import JobList from "@/views/JobList.vue";
import JobDetail from "@/views/JobDetail.vue";
import UserLogin from "@/views/UserLogin.vue";
import ForgotPassword from "@/views/ForgotPassword.vue";
import ChangePassword from "@/views/ChangePassword.vue";
import UserProfile from "@/views/UserProfile.vue";

const routes = [
  {
    path: "/",
    redirect: "/login",
  },
  {
    path: "/home",
    name: "Home",
    component: Home,
  },
  {
    path: "/jobs",
    name: "Jobs",
    component: Jobs,
  },
  {
    path: "/joblist",
    name: "JobList",
    component: JobList,
  },
  {
    path: "/job/:id",
    name: "JobDetail",
    component: JobDetail,
    props: true,
  },
  {
    path: "/login",
    name: "UserLogin",
    component: UserLogin,
  },
  {
    path: "/forgot-password",
    name: "ForgotPassword",
    component: ForgotPassword,
  },
  {
    // 注册功能已移除，无此路由
    path: "/register",
    redirect: "/login",
  },
  {
    path: "/change-password",
    name: "ChangePassword",
    component: ChangePassword,
  },
  {
    path: "/profile",
    name: "UserProfile",
    component: UserProfile,
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 公开路由列表（无需登录即可访问）
const publicRoutes = ['/login', '/forgot-password'];

// 登录状态缓存
let isLoggedIn = null;
let lastCheckTime = 0;
const CHECK_INTERVAL = 5 * 60 * 1000; // 5分钟检查一次

// 检查登录状态
async function checkLoginStatus() {
  const now = Date.now();
  
  // 如果5分钟内已检查过，直接返回缓存结果
  if (isLoggedIn !== null && (now - lastCheckTime) < CHECK_INTERVAL) {
    return isLoggedIn;
  }
  
  try {
    const response = await fetch('/api/auth/session', {
      method: 'GET',
      credentials: 'include',
    });
    
    if (response.ok) {
      const data = await response.json();
      isLoggedIn = data.code === 0;
      lastCheckTime = now;
      return isLoggedIn;
    } else {
      isLoggedIn = false;
      lastCheckTime = now;
      return false;
    }
  } catch (error) {
    console.error('检查登录状态失败:', error);
    isLoggedIn = false;
    return false;
  }
}

// 清除登录状态缓存（在登录/登出时调用）
export function clearLoginCache() {
  isLoggedIn = null;
  lastCheckTime = 0;
}

// 全局前置守卫 - 检查登录状态
router.beforeEach(async (to, from, next) => {
  // 判断是否是公开路由
  const isPublicRoute = publicRoutes.includes(to.path);
  
  if (isPublicRoute) {
    // 公开路由直接放行
    next();
  } else {
    // 需要登录的路由，检查登录状态
    const loggedIn = await checkLoginStatus();
    
    if (loggedIn) {
      // 已登录，放行
      next();
    } else {
      // 未登录，跳转到登录页
      console.warn('未登录，跳转到登录页');
      next('/login');
    }
  }
});

export default router;
