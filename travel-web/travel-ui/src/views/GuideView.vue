<template>
  <div class="common-layout">
    <el-container class="page-container">
      <HeaderBar />
      <el-main class="main-content">
        <div class="guide-banner">
          <div class="banner-text">
            <h1>发现河北之美</h1>
            <p>精心为您准备的河北深度游玩攻略</p>
          </div>
        </div>

        <div class="content-wrapper">
          <div class="section-title">
            <h2>热门攻略</h2>
            <div class="title-line"></div>
          </div>

          <el-row :gutter="24" class="guide-grid">
            <el-col :xs="24" :sm="12" :md="8" :lg="8" v-for="(guide, index) in guides" :key="index">
              <el-card class="guide-card" shadow="hover" :body-style="{ padding: '0px' }">
                <div class="card-image-wrapper">
                  <el-image :src="guide.image" class="card-image" fit="cover" />
                  <div class="card-tag">{{ guide.tag }}</div>
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ guide.title }}</h3>
                  <p class="card-desc">{{ guide.desc }}</p>
                  <div class="card-meta">
                    <div class="meta-item">
                      <el-icon><Calendar /></el-icon> {{ guide.days }}天
                    </div>
                    <div class="meta-item">
                      <el-icon><View /></el-icon> {{ guide.views }} 浏览
                    </div>
                  </div>
                  <el-button type="primary" class="read-btn" round plain>阅读全文</el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Calendar, View } from '@element-plus/icons-vue'
import HeaderBar from '@/components/HeaderBar.vue'

const guides = ref([
  {
    title: '承德避暑山庄：皇家园林的夏日清凉之旅',
    desc: '避暑山庄是中国三大古建筑群之一，它的最大特色是山中有园，园中有山。这份攻略带你三天两夜玩转避暑山庄及周围寺庙。',
    image: 'https://images.unsplash.com/photo-1543097692-fa13c6cd8595?auto=format&fit=crop&q=80&w=800',
    tag: '皇家园林',
    days: 3,
    views: '1.2w'
  },
  {
    title: '秦皇岛北戴河：邂逅最美海岸线',
    desc: '阳光、沙滩、海浪，北戴河是北方著名的滨海度假胜地。推荐鸽子窝公园看日出，碧螺塔酒吧公园体验夜生活。',
    image: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&q=80&w=800',
    tag: '滨海度假',
    days: 2,
    views: '9850'
  },
  {
    title: '张家口草原天路：自驾者的天堂',
    desc: '被誉为中国版的"66号公路"，沿途风景如画，风车、草原、梯田交相辉映，是周末自驾游的绝佳选择。',
    image: 'https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&q=80&w=800',
    tag: '自驾摄影',
    days: 2,
    views: '2.5w'
  },
  {
    title: '保定野三坡：太行山脉的绿色明珠',
    desc: '野三坡以"雄、险、奇、幽"的自然景观和古老的历史文物交相辉映，百里峡更是被誉为"天下第一峡"。',
    image: 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&q=80&w=800',
    tag: '自然山水',
    days: 2,
    views: '8600'
  },
  {
    title: '石家庄正定古城：寻访千年古韵',
    desc: '正定古城历史悠久，文物古迹众多，"九楼四塔八大寺、二十四座金牌坊"，带你感受浓厚的历史文化底蕴。',
    image: 'https://images.unsplash.com/photo-1513622470522-26c31154f8a9?auto=format&fit=crop&q=80&w=800',
    tag: '历史人文',
    days: 1,
    views: '6400'
  },
  {
    title: '邯郸白石山：北方最美的地质公园',
    desc: '白石山拥有全国独一无二的大理岩峰林地貌，惊险刺激的玻璃栈道，让你体验云端漫步的快感。',
    image: 'https://images.unsplash.com/photo-1469474968028-56623f02e42e?auto=format&fit=crop&q=80&w=800',
    tag: '登山探险',
    days: 2,
    views: '1.1w'
  }
])
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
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

.guide-banner {
  height: 400px;
  background-image: linear-gradient(rgba(0, 0, 0, 0.4), rgba(0, 0, 0, 0.4)), url('https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&q=80&w=1920');
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}

.banner-text h1 {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 20px;
  letter-spacing: 4px;
  text-shadow: 0 4px 8px rgba(0,0,0,0.3);
}

.banner-text p {
  font-size: 20px;
  opacity: 0.9;
  letter-spacing: 2px;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 20px;
  width: 100%;
  box-sizing: border-box;
}

.section-title {
  text-align: center;
  margin-bottom: 50px;
}

.section-title h2 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 15px;
  font-weight: 600;
}

.title-line {
  width: 60px;
  height: 4px;
  background: #1890ff;
  margin: 0 auto;
  border-radius: 2px;
}

.guide-grid {
  row-gap: 30px;
}

.guide-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.guide-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1) !important;
}

.card-image-wrapper {
  position: relative;
  height: 220px;
  overflow: hidden;
}

.card-image {
  width: 100%;
  height: 100%;
  transition: transform 0.5s ease;
}

.guide-card:hover .card-image {
  transform: scale(1.05);
}

.card-tag {
  position: absolute;
  top: 16px;
  left: 16px;
  background: rgba(24, 144, 255, 0.9);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  backdrop-filter: blur(4px);
}

.card-content {
  padding: 24px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 12px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 20px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #909399;
  font-size: 13px;
  margin-bottom: 20px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.read-btn {
  width: 100%;
}

@media (max-width: 768px) {
  .guide-banner {
    height: 300px;
  }
  .banner-text h1 {
    font-size: 32px;
  }
  .banner-text p {
    font-size: 16px;
  }
  .content-wrapper {
    padding: 40px 15px;
  }
}
</style>
