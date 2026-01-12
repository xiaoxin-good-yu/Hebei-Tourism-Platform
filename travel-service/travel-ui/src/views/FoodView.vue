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
            <h2 class="section-title">河北必吃</h2>
            <a href="#" class="more-link">查看更多 <el-icon><ArrowRight /></el-icon></a>
          </div>
          <div class="food-scroll-container">
            <div v-for="food in featuredFoods" :key="food.id" class="food-card">
              <div class="food-img">
                <img :src="food.image" :alt="food.name" />
                <div class="food-tag">特色</div>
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
            <h2 class="section-title">热门餐厅推荐</h2>
            <div class="filter-tabs">
              <span 
                v-for="tab in filterTabs" 
                :key="tab"
                :class="{ active: activeTab === tab }"
                @click="activeTab = tab"
              >
                {{ tab }}
              </span>
            </div>
          </div>

          <div class="restaurant-list">
            <div v-for="restaurant in filteredRestaurants" :key="restaurant.id" class="restaurant-item">
              <div class="res-img-wrapper">
                <img :src="restaurant.image" :alt="restaurant.name" />
                <div class="res-score">{{ restaurant.rating }}分</div>
              </div>
              <div class="res-details">
                <div class="res-header">
                  <h3>{{ restaurant.name }}</h3>
                  <el-tag size="small" type="warning" effect="dark" v-if="restaurant.isTop">必吃榜</el-tag>
                </div>
                
                <div class="res-meta">
                  <div class="res-stars">
                    <el-rate 
                      v-model="restaurant.rating" 
                      disabled 
                      show-score 
                      text-color="#ff9900"
                      score-template="{value}"
                    />
                  </div>
                  <span class="price-per">¥{{ restaurant.pricePerPerson }}/人</span>
                </div>

                <div class="res-tags">
                  <span class="res-tag">{{ restaurant.cuisine }}</span>
                  <span class="res-tag location-tag">{{ restaurant.area }}</span>
                  <span class="res-tag distance">{{ restaurant.distance }}km</span>
                </div>
                
                <div class="res-address">
                  <el-icon><LocationInformation /></el-icon>
                  {{ restaurant.address }}
                </div>
              </div>
              <div class="res-action">
                <button class="book-btn" @click="handleBooking(restaurant.name)">预订座位</button>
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
import HeaderBar from '@/components/HeaderBar.vue'
import { Search, Location, ArrowRight, LocationInformation } from '@element-plus/icons-vue'
import { getUserCity } from '@/api/user'
import { ElMessage } from 'element-plus'

const searchQuery = ref('')
const currentLocation = ref('定位中')
const activeTab = ref('全部')
const filterTabs = ['全部', '本帮菜', '烧烤', '火锅', '小吃快餐']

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
  ElMessage.success(`正在搜索：${searchQuery.value}`)
}

const handleBooking = (name: string) => {
  ElMessage.success(`已为您发起预订：${name}`)
}

const fetchCity = async () => {
  try {
    const city = await getUserCity()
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
})
</script>

<style scoped>
.common-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f8f9fa;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.food-page-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* Banner Section */
.banner-section {
  width: 100%;
  height: 360px;
  background: linear-gradient(rgba(0,0,0,0.3), rgba(0,0,0,0.5)), url('https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-1.2.1&auto=format&fit=crop&w=1920&q=80') center/cover no-repeat;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  margin-bottom: 40px;
}

.banner-content {
  text-align: center;
  color: white;
  width: 100%;
  max-width: 800px;
  padding: 0 20px;
}

.page-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
  text-shadow: 0 4px 8px rgba(0,0,0,0.3);
  letter-spacing: 4px;
}

.page-subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
  font-weight: 300;
}

.search-box-wrapper {
  background: white;
  height: 60px;
  border-radius: 30px;
  display: flex;
  align-items: center;
  padding: 0 10px 0 24px;
  box-shadow: 0 8px 20px rgba(0,0,0,0.15);
  max-width: 700px;
  margin: 0 auto;
}

.location-trigger {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #333;
  font-weight: 500;
  font-size: 15px;
  white-space: nowrap;
}

.divider {
  width: 1px;
  height: 20px;
  background: #eee;
  margin: 0 16px;
}

.search-icon {
  font-size: 20px;
  color: #999;
  margin-right: 12px;
}

.search-box-wrapper input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 16px;
  color: #333;
  height: 100%;
}

.search-btn {
  background: #ff5722;
  color: white;
  border: none;
  height: 44px;
  padding: 0 32px;
  border-radius: 22px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}

.search-btn:hover {
  background: #e64a19;
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(230, 74, 25, 0.3);
}

/* Main Content */
.main-content-area {
  width: 100%;
  max-width: 1200px;
  padding: 0 20px 60px;
}

.section {
  margin-bottom: 60px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 24px;
}

.section-title {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  position: relative;
  padding-left: 16px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6px;
  height: 24px;
  background: #ff5722;
  border-radius: 3px;
}

.more-link {
  color: #909399;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  transition: color 0.3s;
}

.more-link:hover {
  color: #ff5722;
}

/* Featured Food Scroll */
.food-scroll-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.food-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  transition: all 0.3s;
  cursor: pointer;
}

.food-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.1);
}

.food-img {
  width: 100%;
  height: 180px;
  position: relative;
}

.food-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.food-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  backdrop-filter: blur(4px);
}

.food-info {
  padding: 16px;
}

.food-info h3 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.food-info p {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Restaurant List */
.filter-tabs {
  display: flex;
  gap: 20px;
}

.filter-tabs span {
  font-size: 15px;
  color: #606266;
  cursor: pointer;
  padding-bottom: 6px;
  position: relative;
  transition: all 0.3s;
}

.filter-tabs span.active {
  color: #ff5722;
  font-weight: 600;
}

.filter-tabs span.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background: #ff5722;
  border-radius: 2px;
}

.restaurant-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.restaurant-item {
  display: flex;
  background: white;
  border-radius: 12px;
  padding: 20px;
  gap: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  transition: all 0.3s;
  border: 1px solid transparent;
}

.restaurant-item:hover {
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  border-color: #f0f0f0;
}

.res-img-wrapper {
  width: 200px;
  height: 140px;
  border-radius: 8px;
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

.restaurant-item:hover .res-img-wrapper img {
  transform: scale(1.05);
}

.res-score {
  position: absolute;
  bottom: 0;
  right: 0;
  background: rgba(255, 87, 34, 0.9);
  color: white;
  padding: 4px 8px;
  border-top-left-radius: 8px;
  font-weight: bold;
  font-size: 14px;
}

.res-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.res-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.res-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #333;
}

.res-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.price-per {
  font-size: 15px;
  color: #666;
  font-weight: 500;
}

.res-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.res-tag {
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #e4e7ed;
}

.res-tag.distance {
  margin-left: auto;
  background: transparent;
  border: none;
  color: #909399;
}

.res-address {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 13px;
}

.res-action {
  display: flex;
  align-items: center;
}

.book-btn {
  background: linear-gradient(135deg, #ff8a65 0%, #ff5722 100%);
  color: white;
  border: none;
  padding: 0 24px;
  height: 40px;
  border-radius: 20px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(255, 87, 34, 0.2);
  transition: all 0.3s;
}

.book-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(255, 87, 34, 0.3);
}

@media (max-width: 768px) {
  .food-scroll-container {
    grid-template-columns: repeat(2, 1fr);
  }
  .restaurant-item {
    flex-direction: column;
  }
  .res-img-wrapper {
    width: 100%;
    height: 180px;
  }
  .res-action {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
