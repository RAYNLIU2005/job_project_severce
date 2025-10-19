<template>
  <footer class="app-footer">
    <div class="footer-container">
      <!-- 页脚主要内容 -->
      <div class="footer-main">
        <!-- Logo和简介 -->
        <div class="footer-section footer-brand">
          <div class="footer-logo">
            <img src="/favicon.ico" alt="重庆工程学院" class="footer-logo-img" />
            <span class="footer-logo-text">就业服务平台</span>
          </div>
          <p class="footer-desc">
            为每一位学生提供优质就业服务
            <br />
            助力学生成功就业，成就美好未来
          </p>
          <div class="footer-social">
            <a href="#" class="social-link" title="微信公众号">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-5.523 3.397-6.942 3.513-1.54 7.36-.43 8.605 2.48.433-.335.862-.777 1.286-1.191.967-.941 1.809-2.464 1.809-4.094 0-4.055-3.891-7.342-8.691-7.342z"/>
              </svg>
            </a>
            <a href="#" class="social-link" title="官方网站">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
              </svg>
            </a>
            <a href="#" class="social-link" title="邮箱">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                <path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/>
              </svg>
            </a>
          </div>
        </div>

        <!-- 快速链接 -->
        <div class="footer-section">
          <h4 class="footer-title">快速导航</h4>
          <ul class="footer-links">
            <li><router-link to="/home">首页</router-link></li>
            <li><router-link to="/jobs">信息发布</router-link></li>
            <li><router-link to="/profile">个人中心</router-link></li>
            <li><a href="#">就业指导</a></li>
          </ul>
        </div>

        <!-- 服务支持 -->
        <div class="footer-section">
          <h4 class="footer-title">服务支持</h4>
          <ul class="footer-links">
            <li><a href="#">政策法规</a></li>
            <li><a href="#">使用帮助</a></li>
            <li><a href="#">常见问题</a></li>
            <li><a href="#">意见反馈</a></li>
          </ul>
        </div>

        <!-- 联系方式 -->
        <div class="footer-section">
          <h4 class="footer-title">联系我们</h4>
          <ul class="footer-contact">
            <li>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
              </svg>
              <span>重庆市巴南区南泉街道白鹤林16号</span>
            </li>
            <li>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                <path d="M6.62 10.79c1.44 2.83 3.76 5.14 6.59 6.59l2.2-2.2c.27-.27.67-.36 1.02-.24 1.12.37 2.33.57 3.57.57.55 0 1 .45 1 1V20c0 .55-.45 1-1 1-9.39 0-17-7.61-17-17 0-.55.45-1 1-1h3.5c.55 0 1 .45 1 1 0 1.25.2 2.45.57 3.57.11.35.03.74-.25 1.02l-2.2 2.2z"/>
              </svg>
              <span>023-62846012</span>
            </li>
            <li>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                <path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/>
              </svg>
              <span>career@cqie.edu.cn</span>
            </li>
          </ul>
        </div>
      </div>

      <!-- 分割线 -->
      <div class="footer-divider"></div>

      <!-- 版权信息 -->
      <div class="footer-copyright">
        <div class="copyright-text">
          <p class="copyright-main">
            © {{ currentYear }} 重庆工程学院 & 大数据与人工智能就业项目团队
            <span class="copyright-divider">|</span>
            保留一切权利
          </p>
          <p class="copyright-sub">
            <em>Copyright © {{ currentYear }} Chongqing Institute of Engineering & Big Data and AI Employment Project Team. All Rights Reserved.</em>
          </p>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { computed } from 'vue';

const currentYear = computed(() => new Date().getFullYear());
</script>

<style scoped>
.app-footer {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: rgba(255, 255, 255, 0.9);
  padding: 60px 0 0;
  margin-top: 80px;
}

.footer-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.footer-main {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1.5fr;
  gap: 48px;
  margin-bottom: 48px;
}

/* Logo和品牌区域 */
.footer-brand {
  max-width: 350px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.footer-logo-img {
  width: 36px;
  height: 36px;
  border-radius: 8px;
}

.footer-logo-text {
  font-size: 20px;
  font-weight: 600;
  color: white;
}

.footer-desc {
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.75);
  margin-bottom: 20px;
}

.footer-social {
  display: flex;
  gap: 12px;
}

.social-link {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  transition: all 0.3s;
}

.social-link:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

/* 链接区域 */
.footer-section {
  padding-top: 8px;
}

.footer-title {
  font-size: 16px;
  font-weight: 600;
  color: white;
  margin-bottom: 20px;
  position: relative;
  padding-left: 12px;
}

.footer-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 16px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 2px;
}

.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-links li {
  margin-bottom: 12px;
}

.footer-links a {
  color: rgba(255, 255, 255, 0.75);
  font-size: 14px;
  transition: all 0.3s;
  display: inline-block;
}

.footer-links a:hover {
  color: white;
  transform: translateX(4px);
}

/* 联系方式 */
.footer-contact {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-contact li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.75);
}

.footer-contact svg {
  flex-shrink: 0;
  margin-top: 2px;
  opacity: 0.8;
}

/* 分割线 */
.footer-divider {
  height: 1px;
  background: linear-gradient(
    to right,
    transparent,
    rgba(255, 255, 255, 0.2) 20%,
    rgba(255, 255, 255, 0.2) 80%,
    transparent
  );
  margin-bottom: 32px;
}

/* 版权信息 */
.footer-copyright {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.copyright-text {
  flex: 1;
}

.copyright-main {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 8px 0;
  font-weight: 500;
}

.copyright-divider {
  margin: 0 12px;
  opacity: 0.5;
}

.copyright-sub {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
  font-style: italic;
  letter-spacing: 0.3px;
}

.copyright-sub em {
  font-style: italic;
}


/* 响应式设计 */
@media (max-width: 1024px) {
  .footer-main {
    grid-template-columns: repeat(2, 1fr);
    gap: 32px;
  }

  .footer-brand {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .app-footer {
    padding: 40px 0 0;
    margin-top: 60px;
  }

  .footer-main {
    grid-template-columns: 1fr;
    gap: 32px;
    margin-bottom: 32px;
  }

  .footer-copyright {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .copyright-text {
    text-align: center;
  }

  .copyright-main {
    font-size: 13px;
  }

  .copyright-sub {
    font-size: 12px;
  }
}

/* 美化滚动到底部的动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app-footer {
  animation: fadeInUp 0.6s ease-out;
}
</style>
