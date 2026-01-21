<template>
  <div class="common-layout">
    <HeaderBar />
    
    <div class="food-page-container">
      <!-- 顶部 Banner 与搜索 -->
      <div class="banner-section">
        <div class="banner-content">
          <h1 class="page-title">寻味河北</h1>
          <p class="page-subtitle">探索地道风味 · 发现身边美食</p>
          
          <div class="search-box-wrapper">
            <div class="location-trigger" @click="detectLocation">
              <el-icon><Location /></el-icon>
              <span>{{ currentLocation }}</span>
            </div>
            <div class="divider"></div>
            <el-icon class="search-icon"><Search /></el-icon>
            <input 
              v-model="searchQuery" 
              type="text" 
              placeholder="搜索美食、餐厅..." 
              @keyup.enter="handleSearch"
            />
            <button class="search-btn" @click="handleSearch">搜索</button>
          </div>
        </div>
      </div>

      <div class="main-content-area">
        <!-- 特色美食推荐 (横向滚动卡片) -->
        <div class="section featured-section">
          <div class="section-header">
            <div class="header-left">
              <h2 class="section-title">必吃榜单</h2>
              <span class="section-desc">本地人推荐的地道风味</span>
            </div>
            <a href="#" class="more-link">查看更多 <el-icon><ArrowRight /></el-icon></a>
          </div>
          <div class="food-grid">
            <div v-for="food in featuredFoods" :key="food.id" class="food-card">
              <div class="food-img-box">
                <img :src="food.image" :alt="food.name" />
                <div class="food-overlay">
                  <span class="food-tag">特色</span>
                </div>
              </div>
              <div class="food-info">
                <h3>{{ food.name }}</h3>
                <p>{{ food.description }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 饭店列表 -->
        <div class="section restaurant-section">
          <div class="section-header">
            <div class="header-left">
              <h2 class="section-title">热门餐厅</h2>
              <span class="section-desc">探寻城市角落的美味惊喜</span>
            </div>
          </div>
          
          <div class="filter-bar">
            <span 
              v-for="tab in filterTabs" 
              :key="tab"
              class="filter-chip"
              :class="{ active: activeTab === tab }"
              @click="activeTab = tab"
            >
              {{ tab }}
            </span>
          </div>

          <div class="restaurant-list">
            <div v-for="restaurant in filteredRestaurants" :key="restaurant.id" class="restaurant-card">
              <div class="res-img-wrapper">
                <img :src="restaurant.image" :alt="restaurant.name" />
                <div class="res-rating-badge">{{ restaurant.rating }}分</div>
              </div>
              
              <div class="res-content">
                <div class="res-header">
                  <div class="res-title-row">
                    <h3>{{ restaurant.name }}</h3>
                    <el-tag size="small" type="danger" effect="dark" round v-if="restaurant.isTop" class="top-tag">
                      <el-icon><Trophy /></el-icon> 必吃榜
                    </el-tag>
                  </div>
                  <div class="res-price">
                    <span class="currency">¥</span>
                    <span class="amount">{{ restaurant.pricePerPerson }}</span>
                    <span class="unit">/人</span>
                  </div>
                </div>
                
                <div class="res-meta-row">
                  <div class="res-stars">
                    <el-rate 
                      v-model="restaurant.rating" 
                      disabled 
                      show-score 
                      text-color="#ff9900"
                      score-template="{value}"
                      size="small"
                    />
                  </div>
                  <span class="separator">|</span>
                  <span class="meta-text">{{ restaurant.cuisine }}</span>
                  <span class="separator">|</span>
                  <span class="meta-text">{{ restaurant.area }}</span>
                </div>

                <div class="res-tags-row">
                  <span class="feature-tag">味道赞</span>
                  <span class="feature-tag">环境好</span>
                  <span class="feature-tag" v-if="restaurant.pricePerPerson < 100">性价比高</span>
                </div>
                
                <div class="res-footer">
                  <div class="res-address">
                    <el-icon><LocationInformation /></el-icon>
                    {{ restaurant.address }}
                    <span class="distance">距您 {{ restaurant.distance }}km</span>
                  </div>
                  <button class="book-btn" @click="handleBooking(restaurant.name)">
                    立即预订
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Search, Location, ArrowRight, LocationInformation, Trophy } from '@element-plus/icons-vue'
import { getUserCity } from '@/api/user'
import { ElMessage } from 'element-plus'

const route = useRoute()

const searchQuery = ref('')
const currentLocation = ref('定位中')
const activeTab = ref('全部')
const filterTabs = ['全部', '本帮菜', '烧烤', '火锅', '小吃快餐', '创意菜', '自助餐']

// Mock Data for Featured Food
const featuredFoods = ref([
  {
    id: 1,
    name: '张家口莜面窝窝',
    description: '口感劲道，营养丰富，张家口传统面食一绝。',
    image: 'https://images.unsplash.com/photo-1626804475297-411dbe3b4f9d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 2,
    name: '廊坊香河豆腐丝',
    description: '清香爽口，佐酒佳肴，制作工艺独特。',
    image: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 3,
    name: '驴肉火烧',
    description: '外酥里嫩，肉香浓郁，河间著名小吃。',
    image: 'https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 4,
    name: '沧州狮子头',
    description: '色泽红润，肥而不腻，国宴级名菜。',
    image: 'https://images.unsplash.com/photo-1563245372-f21724e3856d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  }
])

// Mock Data for Restaurants
const restaurants = ref([
  {
    id: 1,
    name: '直隶美食城',
    address: '邯郸市邯山区中华南大街89号',
    rating: 4.8,
    pricePerPerson: 88,
    cuisine: '本帮菜',
    area: '邯山区',
    distance: 2.5,
    isTop: true,
    image: 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80'
  },
  {
    id: 2,
    name: '保定会馆',
    address: '保定市竞秀区朝阳北大街',
    rating: 4.9,
    pricePerPerson: 120,
    cuisine: '冀菜',
    area: '竞秀区',
    distance: 1.2,
    isTop: true,
    image: 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80'
  },
  {
    id: 3,
    name: '唐山宴',
    address: '唐山市路南区建设南路',
    rating: 4.7,
    pricePerPerson: 150,
    cuisine: '小吃快餐',
    area: '路南区',
    distance: 5.0,
    isTop: false,
    image: 'https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80'
  },
  {
    id: 4,
    name: '正宗河间驴肉',
    address: '沧州市河间市',
    rating: 4.6,
    pricePerPerson: 45,
    cuisine: '小吃快餐',
    area: '河间市',
    distance: 12.0,
    isTop: false,
    image: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80'
  }
])

const filteredRestaurants = computed(() => {
  if (activeTab.value === '全部') return restaurants.value
  return restaurants.value.filter(r => r.cuisine.includes(activeTab.value) || (activeTab.value === '小吃快餐' && ['小吃快餐'].includes(r.cuisine)))
})

const handleSearch = () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  ElMessage.success(`正在搜索：${searchQuery.value}`)
}

const handleBooking = (name: string) => {
  ElMessage.success(`已为您发起预订：${name}`)
}

const fetchCity = async () => {
  try {
    const { city } = await getUserCity()
    currentLocation.value = city || '上海'
  } catch {
    currentLocation.value = '上海'
  }
}

const detectLocation = async () => {
  ElMessage.info('正在刷新位置...')
  await fetchCity()
}

onMounted(() => {
  fetchCity()
  if (route.query.keyword) {
    searchQuery.value = route.query.keyword as string
    handleSearch()
  }
})
</script>

<style scoped>
.common-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.food-page-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-bottom: 60px;
}

/* Banner Section */
.banner-section {
  width: 100%;
  height: 400px;
  background: linear-gradient(rgba(0,0,0,0.2), rgba(0,0,0,0.4)), url('https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-1.2.1&auto=format&fit=crop&w=1920&q=80') center/cover no-repeat;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  margin-bottom: -40px; /* Overlap effect */
  z-index: 1;
}

.banner-content {
  text-align: center;
  color: white;
  width: 100%;
  max-width: 800px;
  padding: 0 20px;
  transform: translateY(-20px);
}

.page-title {
  font-size: 56px;
  font-weight: 800;
  margin-bottom: 12px;
  text-shadow: 0 4px 12px rgba(0,0,0,0.4);
  letter-spacing: 4px;
}

.page-subtitle {
  font-size: 22px;
  margin-bottom: 48px;
  opacity: 0.95;
  font-weight: 300;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.search-box-wrapper {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  height: 64px;
  border-radius: 32px;
  display: flex;
  align-items: center;
  padding: 0 8px 0 28px;
  box-shadow: 0 12px 32px rgba(0,0,0,0.15);
  max-width: 720px;
  margin: 0 auto;
  transition: transform 0.3s;
}

.search-box-wrapper:hover {
  transform: translateY(-2px);
  background: #fff;
}

.location-trigger {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #333;
  font-weight: 600;
  font-size: 15px;
  white-space: nowrap;
}

.divider {
  width: 1px;
  height: 24px;
  background: #e0e0e0;
  margin: 0 20px;
}

.search-icon {
  font-size: 20px;
  color: #909399;
  margin-right: 12px;
}

.search-box-wrapper input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 16px;
  color: #333;
  height: 100%;
  background: transparent;
}

.search-btn {
  background: linear-gradient(135deg, #ff7e5f 0%, #feb47b 100%);
  color: white;
  border: none;
  height: 48px;
  padding: 0 36px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(255, 126, 95, 0.3);
}

.search-btn:hover {
  transform: scale(1.02);
  box-shadow: 0 6px 16px rgba(255, 126, 95, 0.4);
}

/* Main Content */
.main-content-area {
  width: 100%;
  max-width: 1200px;
  padding: 0 24px 60px;
  position: relative;
  z-index: 2;
}

.section {
  margin-bottom: 40px;
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 8px 24px rgba(0,0,0,0.02);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
}

.header-left {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 12px;
}

.section-title {
  font-size: 24px;
  font-weight: 800;
  color: #1a1a1a;
  line-height: 1.2;
  margin-bottom: 0;
  padding-left: 0;
}

.section-title::before {
  display: none;
}

.section-desc {
  font-size: 13px;
  color: #ff7e5f;
  font-weight: 600;
  background: #fff5f2;
  padding: 4px 10px;
  border-radius: 20px;
  display: inline-block;
  line-height: 1;
}

.more-link {
  color: #606266;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  transition: all 0.3s;
  font-weight: 600;
  padding: 6px 12px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.05);
}

.more-link:hover {
  color: #ff7e5f;
  box-shadow: 0 4px 10px rgba(255, 126, 95, 0.15);
  transform: translateX(2px);
}

/* Featured Food Grid */
.food-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.food-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: none;
  border: 1px solid #ebeef5;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.food-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 32px rgba(0,0,0,0.08);
  border-color: transparent;
}

.food-img-box {
  width: 100%;
  height: 200px;
  position: relative;
  overflow: hidden;
}

.food-img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.food-card:hover .food-img-box img {
  transform: scale(1.08);
}

.food-overlay {
  position: absolute;
  top: 12px;
  left: 12px;
}

.food-tag {
  background: rgba(255, 255, 255, 0.9);
  color: #1a1a1a;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.food-info {
  padding: 20px;
}

.food-info h3 {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
  color: #1a1a1a;
}

.food-info p {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Filter Bar */
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.filter-chip {
  padding: 8px 20px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 20px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
}

.filter-chip:hover {
  color: #ff7e5f;
  border-color: #ff7e5f;
}

.filter-chip.active {
  background: linear-gradient(135deg, #ff7e5f 0%, #feb47b 100%);
  color: white;
  border-color: transparent;
  box-shadow: 0 4px 12px rgba(255, 126, 95, 0.2);
  font-weight: 600;
}

/* Restaurant List */
.restaurant-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.restaurant-card {
  display: flex;
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  gap: 24px;
  box-shadow: none;
  border: 1px solid #ebeef5;
  transition: all 0.3s;
}

.restaurant-card:hover {
  box-shadow: 0 12px 24px rgba(0,0,0,0.06);
  border-color: transparent;
  transform: translateY(-2px);
}

.res-img-wrapper {
  width: 220px;
  height: 160px;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  flex-shrink: 0;
}

.res-img-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.restaurant-card:hover .res-img-wrapper img {
  transform: scale(1.05);
}

.res-rating-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: white;
  color: #ff7e5f;
  padding: 4px 8px;
  border-radius: 8px;
  font-weight: 800;
  font-size: 14px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.res-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.res-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.res-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.res-title-row h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
}

.top-tag {
  font-weight: 600;
}

.res-price {
  color: #ff5722;
}

.currency { font-size: 14px; font-weight: 600; }
.amount { font-size: 24px; font-weight: 800; }
.unit { font-size: 12px; color: #909399; }

.res-meta-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.separator {
  color: #e4e7ed;
  font-size: 12px;
}

.meta-text {
  font-size: 14px;
  color: #606266;
}

.res-tags-row {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.feature-tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background: #fff5f2;
  color: #ff7e5f;
}

.res-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed #ebeef5;
  padding-top: 16px;
}

.res-address {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #909399;
  font-size: 13px;
}

.distance {
  margin-left: 8px;
  padding-left: 8px;
  border-left: 1px solid #e4e7ed;
}

.book-btn {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 0 20px;
  height: 36px;
  border-radius: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
}

.book-btn:hover {
  background: #2563eb;
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(59, 130, 246, 0.3);
}

@media (max-width: 992px) {
  .page-title { font-size: 42px; }
  .food-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 768px) {
  .banner-section { height: 320px; }
  .page-title { font-size: 32px; letter-spacing: 2px; }
  .page-subtitle { font-size: 16px; margin-bottom: 24px; }
  .search-box-wrapper { height: 52px; padding: 0 12px; }
  .divider { display: none; }
  .search-btn { padding: 0 20px; height: 36px; font-size: 14px; }
  
  .section-title { font-size: 24px; }
  .food-grid { grid-template-columns: 1fr; gap: 16px; }
  
  .restaurant-card { flex-direction: column; padding: 16px; gap: 16px; }
  .res-img-wrapper { width: 100%; height: 180px; }
  .res-footer { flex-direction: column; gap: 12px; align-items: flex-start; }
  .res-address { width: 100%; justify-content: space-between; }
  .book-btn { width: 100%; }
}
</style>
