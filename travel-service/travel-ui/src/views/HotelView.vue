<script setup lang="ts">
import { ref, onMounted } from 'vue'
import HeaderBar from '@/components/HeaderBar.vue'
import { Search, MapLocation, User, Calendar } from '@element-plus/icons-vue'
import { getUserCity } from '@/api/user'

const searchForm = ref({
  city: '定位中',
  dates: '',
  people: '1间, 1成人, 0儿童',
  keyword: ''
})

const fetchCity = async () => {
  try {
    const city = await getUserCity()
    searchForm.value.city = city || '上海'
  } catch {
    searchForm.value.city = '上海'
  }
}

onMounted(() => {
  fetchCity()
})

const priceRange = ref([0, 2200])
const selectedFilters = ref<string[]>([])
const sortOption = ref('welcome')

// Mock Data
const hotels = ref([
  {
    id: 1,
    name: '上海浦东喜来登由由大酒店',
    image: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.6,
    reviews: 2883,
    level: '豪华型',
    location: '近陆家嘴滨江中心 · 新国际博览中心',
    tags: ['环境优雅舒服', '服务热情款待'],
    roomType: '高级大床房',
    capacity: '2人',
    price: 850,
    originalPrice: 1000
  },
  {
    id: 2,
    name: '上海静安瑞吉酒店',
    image: 'https://images.unsplash.com/photo-1582719508461-905c673771fd?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.7,
    reviews: 6614,
    level: '豪华型',
    location: '近静安寺 · 静安寺/南京西路',
    tags: ['传承经典管家服务', '缔造海派摩登居停'],
    roomType: '豪华双床房',
    capacity: '2人',
    price: 1200,
    originalPrice: 1500
  },
  {
    id: 3,
    name: '上海外滩W酒店',
    image: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.8,
    reviews: 3200,
    level: '豪华型',
    location: '北外滩 · 黄浦江景',
    tags: ['时尚设计', '网红打卡'],
    roomType: '奇妙客房',
    capacity: '2人',
    price: 2100,
    originalPrice: 2500
  },
  {
    id: 4,
    name: '上海和平饭店',
    image: 'https://images.unsplash.com/photo-1561501900-3701fa6a0864?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.9,
    reviews: 1500,
    level: '历史经典',
    location: '外滩 · 南京路步行街',
    tags: ['历史悠久', '奢华体验'],
    roomType: '费尔蒙大床房',
    capacity: '2人',
    price: 2800,
    originalPrice: 3200
  },
  {
    id: 5,
    name: '上海迪士尼乐园酒店',
    image: 'https://images.unsplash.com/photo-1560624052-449f5ddf0c31?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.7,
    reviews: 5000,
    level: '主题乐园',
    location: '迪士尼度假区',
    tags: ['亲子首选', '童话世界'],
    roomType: '豪华花园景观房',
    capacity: '2大1小',
    price: 3500,
    originalPrice: 4000
  }
])
</script>

<template>
  <div class="common-layout">
    <HeaderBar />
    
    <div class="hotel-page-container">
      <!-- 顶部搜索栏 -->
      <div class="search-section-wrapper">
        <div class="search-section">
          <div class="search-input-group city-group">
            <el-icon class="search-icon"><MapLocation /></el-icon>
            <el-input v-model="searchForm.city" placeholder="城市" class="no-border-input" />
            <span class="separator"></span>
          </div>
          
          <div class="search-input-group date-group">
            <el-icon class="search-icon"><Calendar /></el-icon>
            <div class="date-display">
              <span class="date-text">1月8日(周四)</span>
              <span class="divider">-</span>
              <span class="date-text">1月9日(周五)</span>
              <span class="nights-tag">1晚</span>
            </div>
            <span class="separator"></span>
          </div>

          <div class="search-input-group people-group">
            <el-icon class="search-icon"><User /></el-icon>
            <el-input v-model="searchForm.people" placeholder="人数" class="no-border-input" />
            <span class="separator"></span>
          </div>

          <div class="search-input-group keyword-group">
            <el-input v-model="searchForm.keyword" placeholder="位置/品牌/酒店 (选填)" class="no-border-input" />
          </div>

          <el-button type="primary" class="search-btn" :icon="Search">搜索</el-button>
        </div>
      </div>

      <!-- 主体内容区域 -->
      <div class="main-content">
        <!-- 左侧筛选栏 -->
        <aside class="filters-sidebar custom-scrollbar">
          <!-- 地图入口 -->
          <div class="map-entry">
            <div class="map-preview">
              <el-icon><MapLocation /></el-icon>
              <span>在地图上展示</span>
            </div>
          </div>

          <!-- 价格筛选 -->
          <div class="filter-section">
            <div class="section-header">
              <span class="title">价格(¥0 - ¥2,200+)</span>
            </div>
            <div class="price-slider">
              <el-slider v-model="priceRange" range :max="2200" :step="100" />
            </div>
            <div class="price-tags">
              <el-tag effect="plain" class="price-tag">¥0 - ¥200</el-tag>
              <el-tag effect="plain" class="price-tag">¥200 - ¥350</el-tag>
              <el-tag effect="plain" class="price-tag">¥350 - ¥450</el-tag>
              <el-tag effect="plain" class="price-tag">¥450 - ¥550</el-tag>
              <el-tag effect="plain" class="price-tag">¥550 - ¥950</el-tag>
              <el-tag effect="plain" class="price-tag">¥950 - ¥1,600</el-tag>
              <el-tag effect="plain" class="price-tag">¥1,600 - ¥2,200</el-tag>
              <el-tag effect="plain" class="price-tag">> ¥2,200</el-tag>
            </div>
          </div>

          <!-- 热门筛选 -->
          <div class="filter-section">
            <div class="section-header"><span class="title">热门筛选</span></div>
            <el-checkbox-group v-model="selectedFilters" class="filter-checkbox-group">
              <el-checkbox label="上榜酒店" />
              <el-checkbox label="全季" />
              <el-checkbox label="酒店" />
              <el-checkbox label="免费停车" />
              <el-checkbox label="健身房" />
              <el-checkbox label="游泳池" />
              <el-checkbox label="商务中心" />
              <el-checkbox label="会议室" />
              <el-checkbox label="洗衣服务" />
              <el-checkbox label="接送机" />
            </el-checkbox-group>
            <div class="more-link">更多</div>
          </div>

          <!-- 星级/钻级 -->
          <div class="filter-section">
            <div class="section-header"><span class="title">星级/钻级</span></div>
            <el-checkbox-group v-model="selectedFilters" class="filter-checkbox-group">
              <el-checkbox label="二星级及以下/经济" />
              <el-checkbox label="三星级/舒适" />
              <el-checkbox label="四星级/高档" />
              <el-checkbox label="五星级/豪华" />
            </el-checkbox-group>
          </div>

          <!-- 住宿类型 -->
          <div class="filter-section">
            <div class="section-header"><span class="title">住宿类型</span></div>
            <el-checkbox-group v-model="selectedFilters" class="filter-checkbox-group">
              <el-checkbox label="酒店" />
              <el-checkbox label="民宿" />
              <el-checkbox label="公寓" />
              <el-checkbox label="客栈" />
            </el-checkbox-group>
          </div>
          
           <!-- 品牌 -->
           <div class="filter-section">
            <div class="section-header"><span class="title">品牌</span></div>
            <el-checkbox-group v-model="selectedFilters" class="filter-checkbox-group">
              <el-checkbox label="喜来登" />
              <el-checkbox label="希尔顿" />
              <el-checkbox label="万豪" />
              <el-checkbox label="全季" />
              <el-checkbox label="汉庭" />
              <el-checkbox label="如家" />
            </el-checkbox-group>
          </div>
        </aside>

        <!-- 右侧酒店列表 -->
        <main class="hotel-list-container">
          <!-- 顶部提示 -->
          <div class="list-header">
            <h3>找到 {{ hotels.length }} 家酒店</h3>
            <div class="sort-wrapper">
              <el-dropdown>
                <span class="el-dropdown-link">
                  欢迎度排序<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item>欢迎度排序</el-dropdown-item>
                    <el-dropdown-item>好评优先</el-dropdown-item>
                    <el-dropdown-item>低价优先</el-dropdown-item>
                    <el-dropdown-item>高价优先</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>

          <!-- 登录提示条 -->
          <div class="login-banner">
            <div class="banner-left">
              <img src="@/assets/logo.svg" alt="VIP" class="vip-icon" v-if="false"/> 
              <!-- 使用简单的图标替代 -->
              <el-icon color="#ff9900" size="20"><User /></el-icon>
              <span class="banner-text">登录解锁低价 享最高85折 · 4项免费权益</span>
            </div>
            <el-button type="primary" size="small" round>立即登录</el-button>
          </div>

          <!-- 酒店卡片 -->
          <div class="hotel-card" v-for="hotel in hotels" :key="hotel.id">
            <div class="card-image">
              <img :src="hotel.image" :alt="hotel.name" />
            </div>
            <div class="card-info">
              <div class="info-header">
                <h3 class="hotel-name">{{ hotel.name }}</h3>
                <div class="rating-box">
                  <span class="rating-score">{{ hotel.rating }}</span>
                  <span class="rating-text">很好</span>
                  <span class="review-count">{{ hotel.reviews }}条点评</span>
                  <span class="hotel-tags">"{{ hotel.tags[0] }}"</span>
                </div>
                <div class="location-row">
                  <el-icon><MapLocation /></el-icon>
                  <span>{{ hotel.location }}</span>
                  <a href="#" class="map-link">查看地图</a>
                </div>
              </div>
              
              <div class="room-preview">
                <div class="room-name">{{ hotel.roomType }} <el-icon><User /></el-icon></div>
                <div class="booking-info">19分钟前有人预订</div>
              </div>

              <div class="card-footer">
                <div class="price-box">
                  <div class="price-row">
                    <span class="currency">¥</span>
                    <span class="price">{{ hotel.price }}</span>
                    <span class="price-suffix">起</span>
                  </div>
                  <div class="login-price-tip">登录以查看会员价</div>
                </div>
                <div class="action-box">
                   <el-button type="primary" class="view-btn">查看详情</el-button>
                </div>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<style scoped>
.common-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f4f6f9;
}

.hotel-page-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 顶部搜索栏样式 */
.search-section-wrapper {
  width: 100%;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  padding: 15px 0;
  display: flex;
  justify-content: center;
}

.search-section {
  width: 1200px;
  display: flex;
  align-items: center;
  border: 1px solid #287dfa;
  border-radius: 4px;
  padding: 5px;
  background-color: #fff;
}

.search-input-group {
  display: flex;
  align-items: center;
  padding: 0 10px;
  position: relative;
}

.city-group { width: 150px; }
.date-group { width: 280px; cursor: pointer; }
.people-group { width: 200px; }
.keyword-group { flex: 1; }

.no-border-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
}
.search-icon {
  font-size: 18px;
  color: #666;
  margin-right: 5px;
}
.separator {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  height: 20px;
  width: 1px;
  background-color: #ddd;
}

.date-display {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #333;
}
.nights-tag {
  background-color: #eef4fe;
  color: #287dfa;
  padding: 1px 6px;
  border-radius: 10px;
  font-size: 12px;
}

.search-btn {
  height: 48px;
  width: 100px;
  border-radius: 0 4px 4px 0;
  font-size: 16px;
  margin-right: -5px; /* 紧贴右侧 */
  margin-top: -5px;
  margin-bottom: -5px;
}

/* 主体布局 */
.main-content {
  width: 1200px;
  margin-top: 20px;
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

/* 左侧筛选栏 */
.filters-sidebar {
  width: 280px;
  background-color: #fff;
  border-radius: 4px;
  padding: 16px;
  /* 滚动效果关键样式 */
  position: sticky;
  top: 20px;
  max-height: calc(100vh - 40px);
  overflow-y: auto;
}

/* 自定义滚动条 */
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}

.map-entry {
  height: 100px;
  background-image: url('https://a.map.qq.com/google_cn/static/img/default.png'); /* 简易地图背景 */
  background-size: cover;
  border-radius: 4px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 20px;
  cursor: pointer;
}
.map-preview {
  background-color: #287dfa;
  color: white;
  padding: 8px 16px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
}

.filter-section {
  margin-bottom: 25px;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
}
.filter-section:last-child {
  border-bottom: none;
}

.section-header {
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
}
.section-header .title {
  font-weight: bold;
  font-size: 14px;
  color: #333;
}

.price-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}
.price-tag {
  cursor: pointer;
  background-color: #f5f7fa;
  border: none;
  color: #333;
}
.price-tag:hover {
  background-color: #eef4fe;
  color: #287dfa;
}

.filter-checkbox-group {
  display: flex;
  flex-direction: column;
}
.more-link {
  color: #287dfa;
  font-size: 12px;
  cursor: pointer;
  margin-top: 5px;
}

/* 右侧列表 */
.hotel-list-container {
  flex: 1;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
.list-header h3 {
  font-size: 18px;
  color: #333;
}

.login-banner {
  background: linear-gradient(90deg, #0086f6 0%, #28a0f5 100%);
  border-radius: 4px;
  padding: 10px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  color: white;
}
.banner-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 酒店卡片 */
.hotel-card {
  background-color: #fff;
  border-radius: 4px;
  padding: 16px;
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  transition: box-shadow 0.3s;
}
.hotel-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.card-image {
  width: 240px;
  height: 180px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}
.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.hotel-name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.rating-box {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 8px;
}
.rating-score {
  background-color: #287dfa;
  color: white;
  padding: 0 4px;
  border-radius: 2px;
  font-weight: bold;
}
.rating-text {
  color: #287dfa;
  font-weight: bold;
}
.review-count {
  color: #999;
  font-size: 13px;
}
.hotel-tags {
  color: #287dfa;
  font-size: 13px;
}

.location-row {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #666;
  font-size: 13px;
  margin-bottom: 15px;
}
.map-link {
  color: #287dfa;
  text-decoration: none;
}

.room-preview {
  margin-top: auto;
}
.room-name {
  font-weight: bold;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 5px;
}
.booking-info {
  color: #999;
  font-size: 12px;
  margin-top: 5px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-top: 15px;
  border-top: 1px dashed #eee;
  padding-top: 15px;
}

.price-box {
  text-align: right;
  margin-left: auto;
  margin-right: 20px;
}
.price-row {
  color: #ff5500;
  display: flex;
  align-items: baseline;
  justify-content: flex-end;
}
.currency { font-size: 14px; }
.price { font-size: 24px; font-weight: bold; }
.price-suffix { font-size: 12px; color: #999; margin-left: 2px; }
.login-price-tip {
  color: #287dfa;
  font-size: 12px;
  margin-top: 4px;
}

.view-btn {
  height: 40px;
  font-size: 14px;
}
</style>
