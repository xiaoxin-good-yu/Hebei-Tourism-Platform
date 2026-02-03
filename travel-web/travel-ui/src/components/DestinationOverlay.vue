<template>
  <transition name="slide-up">
    <div v-if="visible" class="overlay-container">
      <!-- 关闭按钮 -->
      <div class="close-btn" @click="close">
        <el-icon><Close /></el-icon>
      </div>

      <div class="scroll-container">
        <!-- 头部 Banner -->
        <div class="hero-section">
          <div class="hero-content">
            <div class="location-badge">
              <el-icon><Location /></el-icon> 从 {{ fromCity }} 出发
            </div>
            <h1 class="destination-title">{{ destination }}</h1>
            <p class="destination-subtitle">距离您约 {{ distance }} 公里 · 预计 {{ minTime }} 可达</p>
            <p class="destination-desc">
              {{ destinationDesc }}
            </p>
          </div>
          <div class="hero-mask"></div>
        </div>

        <div class="content-wrapper">
          <!-- 交通出行板块 -->
          <div class="section-card traffic-section">
            <h2 class="section-title">
              <el-icon class="title-icon"><Van /></el-icon>
              交通出行方案
            </h2>
            <div class="traffic-grid">
              <div class="traffic-card recommended">
                <div class="card-tag">最推荐</div>
                <div class="traffic-icon train">
                  <el-icon><Van /></el-icon>
                </div>
                <div class="traffic-info">
                  <div class="traffic-header">
                    <span class="traffic-name">高铁/动车</span>
                    <span class="traffic-duration">约 2.5 小时</span>
                  </div>
                  <div class="traffic-tags">
                    <span class="tag">舒适</span>
                    <span class="tag">准时</span>
                  </div>
                  <div class="traffic-price">
                    <span class="currency">¥</span>128 <span class="unit">起</span>
                  </div>
                </div>
                <div class="traffic-action">
                  <el-button type="primary" round>立即购票</el-button>
                </div>
              </div>

              <div class="traffic-card">
                <div class="traffic-icon car">
                  <el-icon><Guide /></el-icon>
                </div>
                <div class="traffic-info">
                  <div class="traffic-header">
                    <span class="traffic-name">自驾前往</span>
                    <span class="traffic-duration">约 4.5 小时</span>
                  </div>
                   <div class="traffic-tags">
                    <span class="tag gray">自由</span>
                    <span class="tag gray">灵活</span>
                  </div>
                  <div class="traffic-price">
                    <span class="label">过路费约</span> <span class="currency">¥</span>200
                  </div>
                </div>
                <div class="traffic-action">
                  <el-button round>开始导航</el-button>
                </div>
              </div>

              <div class="traffic-card">
                <div class="traffic-icon bus">
                  <el-icon><Ticket /></el-icon>
                </div>
                <div class="traffic-info">
                  <div class="traffic-header">
                    <span class="traffic-name">长途大巴</span>
                    <span class="traffic-duration">约 5.5 小时</span>
                  </div>
                   <div class="traffic-tags">
                    <span class="tag gray">经济</span>
                  </div>
                  <div class="traffic-price">
                    <span class="currency">¥</span>90 <span class="unit">起</span>
                  </div>
                </div>
                <div class="traffic-action">
                  <el-button round>查询班次</el-button>
                </div>
              </div>
            </div>
          </div>

          <!-- 周边推荐板块 -->
          <div class="section-card recommend-section">
            <div class="tabs-header">
              <div 
                v-for="tab in tabs" 
                :key="tab.key"
                class="tab-item"
                :class="{ active: activeTab === tab.key }"
                @click="activeTab = tab.key"
              >
                {{ tab.label }}
              </div>
            </div>

            <div class="tab-content">
              <!-- 景点推荐 -->
              <transition name="fade" mode="out-in">
                <div v-if="activeTab === 'scenic'" class="grid-list">
                  <div v-for="item in scenicList" :key="item.id" class="detail-card">
                    <div class="card-image-wrapper">
                      <img :src="item.image" class="card-image" />
                      <div class="rating-badge">{{ item.rating }}分</div>
                    </div>
                    <div class="card-info">
                      <div class="card-name">{{ item.name }}</div>
                      <div class="card-tags">
                        <span class="info-tag">5A景区</span>
                        <span class="info-tag">历史古迹</span>
                      </div>
                      <div class="card-bottom">
                        <div class="card-price">
                          <span v-if="item.price > 0">¥{{ item.price }}</span>
                          <span v-else>免费</span>
                        </div>
                        <el-button text type="primary" size="small">查看详情</el-button>
                      </div>
                    </div>
                  </div>
                </div>
              
                <!-- 酒店推荐 -->
                <div v-else-if="activeTab === 'hotel'" class="grid-list">
                  <div v-for="item in hotelList" :key="item.id" class="detail-card">
                    <div class="card-image-wrapper">
                      <img :src="item.image" class="card-image" />
                      <div class="level-badge">{{ item.level }}</div>
                    </div>
                    <div class="card-info">
                      <div class="card-name">{{ item.name }}</div>
                      <div class="card-tags">
                        <span class="info-tag">免费停车</span>
                        <span class="info-tag">含早餐</span>
                      </div>
                      <div class="card-bottom">
                        <div class="card-price">¥{{ item.price }} <span class="unit">起</span></div>
                        <el-button text type="primary" size="small">预订</el-button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 美食推荐 -->
                <div v-else-if="activeTab === 'food'" class="grid-list">
                  <div v-for="item in foodList" :key="item.id" class="detail-card">
                    <div class="card-image-wrapper">
                      <img :src="item.image" class="card-image" />
                    </div>
                    <div class="card-info">
                      <div class="card-name">{{ item.name }}</div>
                      <div class="card-tags">
                        <span class="info-tag">{{ item.cuisine }}</span>
                        <span class="info-tag">老字号</span>
                      </div>
                      <div class="card-bottom">
                        <div class="card-price">¥{{ item.price }}/人</div>
                        <el-button text type="primary" size="small">导航进店</el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </transition>
            </div>
          </div>
        </div>
        
        <!-- 底部占位，防止内容贴底 -->
        <div class="footer-spacer"></div>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Close, Location, Van, Guide, Ticket } from '@element-plus/icons-vue'

const props = defineProps<{
  visible: boolean,
  destination: string,
  fromCity: string
}>()

const emit = defineEmits(['update:visible'])

const close = () => {
  emit('update:visible', false)
}

// Mock Data logic
const distance = ref(280) // Mock distance
const minTime = ref('2.5小时')
const destinationDesc = ref('承德避暑山庄，又名“承德离宫”或“热河行宫”，是清代皇帝夏天避暑和处理政务的场所。它坐落于河北省承德市中心北部，武烈河西岸一带狭长的谷地上，是世界文化遗产，国家AAAAA级旅游景区。')

const activeTab = ref('scenic')
const tabs = [
  { key: 'scenic', label: '必游景点' },
  { key: 'hotel', label: '推荐住宿' },
  { key: 'food', label: '地道美食' }
]

// Mock List Data (Ideally this would be filtered by destination)
const scenicList = [
  { id: 1, name: '避暑山庄', rating: 4.9, price: 90, image: 'https://images.unsplash.com/photo-1599571234909-29ed5d1321d6?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' },
  { id: 2, name: '普陀宗乘之庙', rating: 4.7, price: 80, image: 'https://images.unsplash.com/photo-1548013146-72479768bada?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' },
  { id: 3, name: '棒槌山', rating: 4.5, price: 50, image: 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' },
  { id: 4, name: '塞罕坝', rating: 4.8, price: 130, image: 'https://images.unsplash.com/photo-1472214103451-9374bd1c798e?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' }
]

const hotelList = [
  { id: 1, name: '云山饭店', level: '豪华型', price: 680, image: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' },
  { id: 2, name: '山庄宾馆', level: '舒适型', price: 320, image: 'https://images.unsplash.com/photo-1582719508461-905c673771fd?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' },
  { id: 3, name: '悦榕庄', level: '奢华型', price: 1200, image: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' }
]

const foodList = [
  { id: 1, name: '满族八大碗', cuisine: '特色菜', price: 88, image: 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' },
  { id: 2, name: '驴打滚', cuisine: '小吃', price: 15, image: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' },
  { id: 3, name: '羊汤', cuisine: '汤类', price: 25, image: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80' }
]
</script>

<style scoped>
.overlay-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  z-index: 2000;
  /* display: flex; flex-direction: column;  Removed since we use scroll-container */
}

.scroll-container {
  width: 100%;
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  position: relative;
  scroll-behavior: smooth;
}

.close-btn {
  position: fixed; /* Keep fixed to be always visible */
  top: 24px;
  right: 24px;
  width: 44px;
  height: 44px;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 2002;
  color: white;
  font-size: 24px;
  transition: all 0.3s;
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255,255,255,0.1);
}

.close-btn:hover {
  background: rgba(0, 0, 0, 0.6);
  transform: rotate(90deg);
}

.hero-section {
  height: 45vh; /* Increased height for better visual */
  min-height: 400px;
  position: relative;
  background-image: url('https://images.unsplash.com/photo-1472214103451-9374bd1c798e?ixlib=rb-1.2.1&auto=format&fit=crop&w=1920&q=80');
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  /* Sticky effect if desired, but normal flow is fine for now */
}

.hero-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,0.2) 0%, rgba(0,0,0,0.4) 60%, rgba(0,0,0,0.8) 100%);
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
  transform: translateY(-20px);
  max-width: 800px;
  padding: 0 20px;
}

.location-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8px);
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  margin-bottom: 20px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.destination-title {
  font-size: 56px;
  font-weight: 800;
  margin: 0 0 12px;
  letter-spacing: 6px;
  text-shadow: 0 4px 16px rgba(0,0,0,0.3);
}

.destination-subtitle {
  font-size: 18px;
  opacity: 0.95;
  font-weight: 400;
  margin-bottom: 16px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.destination-desc {
  font-size: 15px;
  line-height: 1.6;
  opacity: 0.9;
  max-width: 600px;
  margin: 0 auto;
  text-shadow: 0 1px 2px rgba(0,0,0,0.5);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Removed .content-scroll-area styles */

.content-wrapper {
  max-width: 1100px;
  margin: -80px auto 0; /* Increased negative margin */
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 0 24px;
}

.section-card {
  background: white;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 12px 40px rgba(0,0,0,0.08);
}

.section-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-title::before {
  display: none; /* Removed the blue bar */
}

.title-icon {
  background: #eff6ff;
  color: #3b82f6;
  padding: 8px;
  border-radius: 8px;
  font-size: 20px;
}

.traffic-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.traffic-card {
  background: #f8f9fa;
  border-radius: 20px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.traffic-card:hover {
  background: white;
  box-shadow: 0 12px 30px rgba(0,0,0,0.08);
  transform: translateY(-4px);
}

.traffic-card.recommended {
  background: #f0f7ff;
  border-color: #dbeafe;
}

.traffic-card.recommended:hover {
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.15);
}

.card-tag {
  position: absolute;
  top: 0;
  right: 0;
  background: #ff5722;
  color: white;
  font-size: 12px;
  padding: 4px 12px;
  border-bottom-left-radius: 12px;
  font-weight: 600;
}

.traffic-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #606266;
  box-shadow: 0 4px 12px rgba(0,0,0,0.04);
  margin-bottom: 4px;
}

.recommended .traffic-icon {
  color: #3b82f6;
  background: white;
}

.traffic-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.traffic-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.traffic-name {
  font-weight: 700;
  font-size: 17px;
  color: #1a1a1a;
}

.traffic-duration {
  font-size: 13px;
  color: #909399;
}

.traffic-tags {
  display: flex;
  gap: 6px;
}

.tag {
  font-size: 11px;
  background: #e1effe;
  color: #3b82f6;
  padding: 2px 8px;
  border-radius: 6px;
  font-weight: 500;
}

.tag.gray {
  background: #f0f2f5;
  color: #606266;
}

.traffic-price {
  margin-top: auto;
  font-size: 24px;
  font-weight: 700;
  color: #ff5722;
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.currency {
  font-size: 14px;
  font-weight: 600;
}

.unit, .label {
  font-size: 13px;
  color: #909399;
  font-weight: 400;
}

.label {
  margin-right: 4px;
}

.traffic-action {
  width: 100%;
}

.traffic-action .el-button {
  width: 100%;
  padding: 20px 0;
  font-weight: 600;
}

/* Tabs */
.tabs-header {
  display: flex;
  gap: 32px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 24px;
  padding: 0 8px;
}

.tab-item {
  font-size: 17px;
  color: #606266;
  padding-bottom: 16px;
  cursor: pointer;
  position: relative;
  transition: all 0.3s;
  font-weight: 500;
}

.tab-item:hover {
  color: #3b82f6;
}

.tab-item.active {
  color: #3b82f6;
  font-weight: 700;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 3px;
  background: #3b82f6;
  border-radius: 2px;
  transition: all 0.3s;
}

.tab-item.active:hover::after {
  width: 100%;
}

/* Grid List (Replaces Horizontal Scroll) */
.grid-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.detail-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #f0f0f0;
  transition: all 0.3s;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.detail-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.08);
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  padding-top: 75%; /* 4:3 Aspect Ratio */
  overflow: hidden;
}

.card-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.detail-card:hover .card-image {
  transform: scale(1.05);
}

.rating-badge, .level-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  color: #ff9900;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.level-badge {
  color: #3b82f6;
}

.card-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-name {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.info-tag {
  font-size: 11px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
}

.card-bottom {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-price {
  font-size: 18px;
  font-weight: 700;
  color: #ff5722;
}

.footer-spacer {
  height: 60px;
}

/* Animations */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.slide-up-enter-from,
.slide-up-leave-to {
  transform: translateY(100%);
  opacity: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 1024px) {
  .traffic-grid { grid-template-columns: repeat(2, 1fr); }
  .grid-list { grid-template-columns: repeat(3, 1fr); }
}

@media (max-width: 768px) {
  .traffic-grid { grid-template-columns: 1fr; }
  .grid-list { grid-template-columns: repeat(2, 1fr); }
  .content-wrapper { margin-top: -40px; padding: 0 16px; }
  .destination-title { font-size: 32px; }
  .destination-subtitle { font-size: 14px; }
  .destination-desc { font-size: 13px; -webkit-line-clamp: 3; }
  .hero-section { height: 40vh; min-height: 300px; }
}
</style>