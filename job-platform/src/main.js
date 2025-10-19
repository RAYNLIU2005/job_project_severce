import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import axios from "axios";

// 全局 Axios 配置：携带会话 Cookie，走 /api 代理
axios.defaults.withCredentials = true;

createApp(App).use(router).mount("#app");
