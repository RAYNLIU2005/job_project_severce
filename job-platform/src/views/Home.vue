<template>
  <div class="home-page">
    <!-- Banner轮播区 -->
    <section class="banner-section">
      <div class="banner-container">
        <div class="banner-slide" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
          <div 
            v-for="(banner, index) in banners" 
            :key="index" 
            class="banner-item"
            :style="{
              background: banner.image ? `url(${banner.image}) center/cover no-repeat` : banner.bgColor
            }"
          >
            <div class="banner-overlay"></div>
            <div class="banner-content">
              <h2 class="banner-title">{{ banner.title }}</h2>
              <p class="banner-desc">{{ banner.desc }}</p>
              <router-link :to="banner.link" class="banner-btn">查看详情</router-link>
            </div>
          </div>
        </div>
        <button class="banner-nav prev" @click="prevSlide">‹</button>
        <button class="banner-nav next" @click="nextSlide">›</button>
        <div class="banner-dots">
          <span
            v-for="(_, index) in banners"
            :key="index"
            :class="['dot', { active: index === currentSlide }]"
            @click="currentSlide = index"
          ></span>
        </div>
      </div>
    </section>

    <div class="container">
      <!-- 快速入口 -->
      <section class="quick-links">
        <h2 class="section-title">快速入口</h2>
        <div class="quick-grid">
          <div
            v-for="(item, index) in quickLinks"
            :key="index"
            class="quick-item"
            @click="handleQuickLink(item.link)"
          >
            <div class="quick-icon" :style="{ background: item.color }">
              <span class="icon-text">{{ item.icon }}</span>
            </div>
            <span class="quick-label">{{ item.label }}</span>
          </div>
        </div>
      </section>

      <!-- 信息模块 -->
      <section class="info-modules">
        <div class="module-grid">
          <div v-for="(module, index) in infoModules" :key="index" class="info-module">
            <div class="module-header">
              <h3 class="module-title">{{ module.title }}</h3>
              <a href="#" class="module-more">更多 ›</a>
            </div>
            <ul class="module-list">
              <li v-for="(item, i) in module.items" :key="i" class="module-item">
                <a href="#" class="item-link">
                  <span class="item-title">{{ item.title }}</span>
                  <span class="item-date">{{ item.date }}</span>
                </a>
              </li>
            </ul>
          </div>
        </div>
      </section>

      <!-- 招聘日历 -->
      <section class="calendar-section">
        <h2 class="section-title">招聘日历</h2>
        <div class="calendar-card">
          <div class="calendar-events">
            <div v-for="(event, index) in calendarEvents" :key="index" class="calendar-event">
              <div class="event-date">
                <div class="event-day">{{ event.day }}</div>
                <div class="event-month">{{ event.month }}</div>
              </div>
              <div class="event-info">
                <h4 class="event-title">{{ event.title }}</h4>
                <p class="event-company">{{ event.company }}</p>
              </div>
              <button class="event-btn">报名</button>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

// Banner轮播
const currentSlide = ref(0);
const banners = ref([
  {
    title: '欢迎使用就业服务平台',
    desc: '为每一位学生提供优质就业服务',
    link: '/jobs',
    image: '/images/banner04.png',
    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  },
  {
    title: '最新招聘信息',
    desc: '每天更新，大量企业在线招聘',
    link: '/jobs',
    image: '/images/banner01.jpg',
    bgColor: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  },
  {
    title: '就业指导服务',
    desc: '专业的职业规划和就业指导',
    link: '/jobs',
    image: '/images/banner03.jpg',
    bgColor: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  },
  {
    title: '企业合作与实习',
    desc: '校企合作，优质实习岗位推荐',
    link: '/jobs',
    image: '/images/banner02.jpg',
    bgColor: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
  },
]);

let autoPlayTimer = null;

const nextSlide = () => {
  currentSlide.value = (currentSlide.value + 1) % banners.value.length;
};

const prevSlide = () => {
  currentSlide.value = (currentSlide.value - 1 + banners.value.length) % banners.value.length;
};

onMounted(() => {
  autoPlayTimer = setInterval(nextSlide, 5000);
});

onUnmounted(() => {
  if (autoPlayTimer) clearInterval(autoPlayTimer);
});

// 快速入口
const quickLinks = ref([
  { icon: '💼', label: '岗位搜索', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', link: '/jobs' },
  { icon: '📄', label: '简历投递', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', link: '/jobs' },
  { icon: '📊', label: '数据统计', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', link: '#' },
  { icon: '📞', label: '在线咨询', color: 'linear-gradient(135deg, #30cfd0 0%, #330867 100%)', link: '#' },
  { icon: '📚', label: '学习资料', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', link: '#' },
  { icon: '📝', label: '政策法规', color: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)', link: '#' },
  { icon: '📢', label: '通知公告', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', link: 'https://oa.cqie.edu.cn/sys/portal/page.jsp' },
  { icon: '⚙️', label: '学工系统', color: 'linear-gradient(135deg, #fbc2eb 0%, #a6c1ee 100%)', link: 'https://i.cqie.edu.cn/portal_main/toPortalPage' },
]);

const handleQuickLink = (link) => {
  if (link.startsWith('/')) {
    router.push(link);
  } else if (link.startsWith('http://') || link.startsWith('https://')) {
    // 外部链接，新窗口打开
    window.open(link, '_blank');
  } else {
    // 其他情况暂不处理
  }
};

// 信息模块
const infoModules = ref([
  {
    title: '通知公告',
    items: [
      { title: '重庆工程学院243365就业育人数智平台使用指南', date: '2024-11-28' },
      { title: '关于举办2024年秋季校园招聘会的通知', date: '2024-11-27' },
      { title: '就业服务平台系统升级维护通知', date: '2024-11-25' },
      { title: '毕业生就业协议书签订注意事项', date: '2024-11-20' },
    ],
  },
  {
    title: '政策法规',
    items: [
      { title: '高校毕业生就业创业支持政策汇编', date: '2024-11-15' },
      { title: '重庆市高校毕业生就业补贴政策', date: '2024-11-10' },
      { title: '大学生基层就业项目政策解读', date: '2024-11-05' },
      { title: '灵活就业人员社保参保指南', date: '2024-10-30' },
    ],
  },
  {
    title: '办事流程',
    items: [
      { title: '毕业生档案转移办理流程', date: '2024-11-18' },
      { title: '三方协议签订流程及注意事项', date: '2024-11-12' },
      { title: '报到证办理流程详解', date: '2024-11-08' },
      { title: '就业推荐表填写说明', date: '2024-11-01' },
    ],
  },
  {
    title: '常用下载',
    items: [
      { title: '就业协议书模板下载', date: '2024-11-20' },
      { title: '毕业生登记表下载', date: '2024-11-15' },
      { title: '简历模板下载', date: '2024-11-10' },
      { title: '就业推荐表模板', date: '2024-11-05' },
    ],
  },
]);

// 招聘日历
const calendarEvents = ref([
  { day: '01', month: '12月', title: '某科技公司校园宣讲会', company: '某科技有限公司' },
  { day: '05', month: '12月', title: '互联网企业招聘专场', company: '多家企业' },
  { day: '10', month: '12月', title: '国企定向招聘会', company: '某国有企业' },
]);
</script>

<style scoped>
.home-page {
  background: #f5f7fa;
}

/* Banner区域 */
.banner-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 30px 0;
  position: relative;
  overflow: hidden;
}

.banner-container {
  max-width: 1400px;
  margin: 0 auto;
  position: relative;
  height: 320px;
}

.banner-slide {
  display: flex;
  transition: transform 0.5s ease;
  height: 100%;
}

.banner-item {
  min-width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
  position: relative;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 1;
}

.banner-content {
  max-width: 800px;
  padding: 0 24px;
  position: relative;
  z-index: 2;
}

.banner-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 16px;
}

.banner-desc {
  font-size: 18px;
  margin-bottom: 24px;
  opacity: 0.95;
}

.banner-btn {
  display: inline-block;
  background: white;
  color: #667eea;
  padding: 14px 40px;
  border-radius: 30px;
  font-weight: 600;
  font-size: 16px;
  transition: all 0.3s;
}

.banner-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.banner-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.3);
  border: none;
  color: white;
  font-size: 32px;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
}

.banner-nav:hover {
  background: rgba(255, 255, 255, 0.5);
}

.banner-nav.prev {
  left: 24px;
}

.banner-nav.next {
  right: 24px;
}

.banner-dots {
  position: absolute;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 12px;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s;
}

.dot.active {
  background: white;
  width: 32px;
  border-radius: 6px;
}

/* 容器 */
.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px 24px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
  position: relative;
  padding-left: 16px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

/* 快速入口 */
.quick-links {
  margin-bottom: 32px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 20px;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px;
  background: white;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.quick-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.quick-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
}

.icon-text {
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

.quick-label {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

/* 信息模块 */
.info-modules {
  margin-bottom: 32px;
}

.module-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.info-module {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.module-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f0f0;
}

.module-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.module-more {
  color: #666;
  font-size: 14px;
  transition: color 0.3s;
}

.module-more:hover {
  color: #667eea;
}

.module-list {
  list-style: none;
}

.module-item {
  border-bottom: 1px solid #f5f5f5;
}

.module-item:last-child {
  border-bottom: none;
}

.item-link {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
  color: #333;
  transition: all 0.3s;
}

.item-link:hover {
  color: #667eea;
  padding-left: 8px;
}

.item-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
}

.item-date {
  font-size: 12px;
  color: #999;
  margin-left: 16px;
}

/* 招聘日历 */
.calendar-section {
  margin-bottom: 32px;
}

.calendar-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.calendar-events {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.calendar-event {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  transition: all 0.3s;
}

.calendar-event:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
}

.event-date {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
  min-width: 60px;
}

.event-day {
  font-size: 24px;
  font-weight: 700;
}

.event-month {
  font-size: 12px;
  opacity: 0.9;
}

.event-info {
  flex: 1;
}

.event-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}

.event-company {
  font-size: 14px;
  color: #666;
}

.event-btn {
  padding: 8px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s;
}

.event-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

@media (max-width: 768px) {
  .banner-title {
    font-size: 32px;
  }

  .banner-desc {
    font-size: 16px;
  }

  .quick-grid {
    grid-template-columns: repeat(auto-fit, minmax(100px, 1fr));
  }

  .module-grid {
    grid-template-columns: 1fr;
  }

  .calendar-event {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
