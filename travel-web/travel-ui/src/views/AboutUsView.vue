<template>
  <div class="common-layout">
    <el-container class="page-container">
      <HeaderBar />
      <el-main class="main-content">
        <!-- Hero Section -->
        <div class="about-hero">
          <div class="hero-content">
            <h1>关于我们</h1>
            <p>致力于为您提供最优质的河北旅游体验</p>
          </div>
        </div>

        <!-- Platform Introduction -->
        <div class="section intro-section">
          <div class="container">
            <el-row :gutter="40" align="middle">
              <el-col :xs="24" :md="12">
                <div class="intro-text">
                  <h2>遇见河北，发现不一样的美</h2>
                  <div class="title-line-left"></div>
                  <p>
                    河北旅游平台是一个专注于河北省内旅游资源的综合性服务平台。我们汇集了全省优质的景点、酒店、美食和旅游攻略，旨在为每一位游客提供便捷、舒心、个性化的旅行服务。
                  </p>
                  <p>
                    无论您是想探索承德避暑山庄的皇家气派，还是感受北戴河的浪漫海滨，亦或是体验太行山的雄奇险秀，我们都能为您提供详尽的资讯和贴心的预订服务。
                  </p>
                </div>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-image 
                  src="https://images.unsplash.com/photo-1529921847247-8b0f3eb5243c?auto=format&fit=crop&q=80&w=800" 
                  class="intro-image"
                  fit="cover"
                />
              </el-col>
            </el-row>
          </div>
        </div>

        <!-- Our Features -->
        <div class="section features-section">
          <div class="container">
            <div class="section-header">
              <h2>平台特色</h2>
              <div class="title-line"></div>
            </div>
            
            <el-row :gutter="30">
              <el-col :xs="24" :sm="8" v-for="(feature, index) in features" :key="index">
                <div class="feature-card">
                  <div class="feature-icon">
                    <el-icon><component :is="feature.icon" /></el-icon>
                  </div>
                  <h3>{{ feature.title }}</h3>
                  <p>{{ feature.desc }}</p>
                </div>
              </el-col>
            </el-row>
          </div>
        </div>

        <!-- Contact Section -->
        <div class="section contact-section">
          <div class="container">
            <div class="section-header">
              <h2>联系我们</h2>
              <div class="title-line"></div>
            </div>
            
            <el-row :gutter="40" justify="center">
              <el-col :xs="24" :sm="12" :md="8">
                <div class="contact-card">
                  <el-icon class="contact-icon"><Service /></el-icon>
                  <h4>客户服务</h4>
                  <p>400-123-4567</p>
                  <span>周一至周日 8:00-22:00</span>
                </div>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8">
                <div class="contact-card">
                  <el-icon class="contact-icon"><Message /></el-icon>
                  <h4>商务合作</h4>
                  <p>business@hebeitravel.com</p>
                  <span>期待与您的合作</span>
                </div>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8">
                <div class="contact-card">
                  <el-icon class="contact-icon"><Location /></el-icon>
                  <h4>公司地址</h4>
                  <p>河北省石家庄市长安区</p>
                  <span>中山东路123号</span>
                </div>
              </el-col>
            </el-row>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { Compass, Medal, Monitor, Service, Message, Location } from '@element-plus/icons-vue'
import HeaderBar from '@/components/HeaderBar.vue'

const features = [
  {
    icon: 'Compass',
    title: '海量旅游资源',
    desc: '覆盖全省11个地市，上千个优质景点、酒店、餐厅信息，让您的行程规划更加丰富多彩。'
  },
  {
    icon: 'Medal',
    title: '品质服务保障',
    desc: '严格筛选入驻商家，真实的用户评价体系，为您提供放心、舒心的预订和游玩体验。'
  },
  {
    icon: 'Monitor',
    title: '智能行程规划',
    desc: '基于大数据和人工智能技术，为您量身定制个性化的旅游线路和攻略推荐。'
  }
]
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
  background-color: #fff;
}

.page-container {
  display: flex;
  flex-direction: column;
}

.main-content {
  padding: 0;
  display: flex;
  flex-direction: column;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  width: 100%;
  box-sizing: border-box;
}

/* Hero Section */
.about-hero {
  height: 450px;
  background-image: linear-gradient(rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5)), url('https://images.unsplash.com/photo-1543097692-fa13c6cd8595?auto=format&fit=crop&q=80&w=1920');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}

.hero-content h1 {
  font-size: 56px;
  font-weight: bold;
  margin-bottom: 24px;
  letter-spacing: 6px;
  text-shadow: 0 4px 12px rgba(0,0,0,0.4);
}

.hero-content p {
  font-size: 22px;
  opacity: 0.9;
  letter-spacing: 3px;
}

/* Common Section Styles */
.section {
  padding: 80px 0;
}

.section-header {
  text-align: center;
  margin-bottom: 60px;
}

.section-header h2 {
  font-size: 36px;
  color: #303133;
  margin-bottom: 16px;
  font-weight: 600;
}

.title-line {
  width: 60px;
  height: 4px;
  background: #1890ff;
  margin: 0 auto;
  border-radius: 2px;
}

.title-line-left {
  width: 60px;
  height: 4px;
  background: #1890ff;
  margin-bottom: 30px;
  border-radius: 2px;
}

/* Intro Section */
.intro-section {
  background-color: #fff;
}

.intro-text {
  padding-right: 40px;
}

.intro-text h2 {
  font-size: 36px;
  color: #303133;
  margin-bottom: 20px;
  font-weight: 600;
}

.intro-text p {
  font-size: 16px;
  color: #606266;
  line-height: 2;
  margin-bottom: 20px;
  text-align: justify;
}

.intro-image {
  width: 100%;
  height: 400px;
  border-radius: 16px;
  box-shadow: 0 20px 40px rgba(0,0,0,0.1);
  transition: transform 0.5s ease;
}

.intro-image:hover {
  transform: translateY(-10px);
}

/* Features Section */
.features-section {
  background-color: #f8f9fa;
}

.feature-card {
  background: #fff;
  padding: 50px 30px;
  border-radius: 16px;
  text-align: center;
  transition: all 0.4s ease;
  height: 100%;
  box-sizing: border-box;
  box-shadow: 0 10px 30px rgba(0,0,0,0.05);
}

.feature-card:hover {
  transform: translateY(-15px);
  box-shadow: 0 20px 40px rgba(24,144,255,0.1);
}

.feature-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 24px;
  background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 40px;
  box-shadow: 0 10px 20px rgba(24,144,255,0.3);
}

.feature-card h3 {
  font-size: 22px;
  color: #303133;
  margin-bottom: 16px;
  font-weight: 600;
}

.feature-card p {
  font-size: 15px;
  color: #606266;
  line-height: 1.8;
}

/* Contact Section */
.contact-section {
  background-color: #fff;
}

.contact-card {
  text-align: center;
  padding: 40px 20px;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.contact-card:hover {
  border-color: #1890ff;
  box-shadow: 0 10px 30px rgba(24,144,255,0.1);
}

.contact-icon {
  font-size: 48px;
  color: #1890ff;
  margin-bottom: 20px;
}

.contact-card h4 {
  font-size: 20px;
  color: #303133;
  margin-bottom: 16px;
}

.contact-card p {
  font-size: 18px;
  color: #1890ff;
  font-weight: 600;
  margin-bottom: 8px;
}

.contact-card span {
  font-size: 14px;
  color: #909399;
}

/* Responsive */
@media (max-width: 768px) {
  .about-hero {
    height: 300px;
  }
  .hero-content h1 {
    font-size: 36px;
  }
  .hero-content p {
    font-size: 18px;
  }
  .section {
    padding: 50px 0;
  }
  .intro-text {
    padding-right: 0;
    margin-bottom: 40px;
  }
  .feature-card {
    margin-bottom: 30px;
  }
  .contact-card {
    margin-bottom: 20px;
  }
}
</style>
