import { createRouter, createWebHistory } from "vue-router";
import Home from "@/views/Home.vue";
import Jobs from "@/views/Jobs.vue";
import JobList from "@/views/JobList.vue";
import JobDetail from "@/views/JobDetail.vue";
import UserLogin from "@/views/UserLogin.vue";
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

export default router;
