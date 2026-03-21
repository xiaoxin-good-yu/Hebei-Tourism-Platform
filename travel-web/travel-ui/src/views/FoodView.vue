<template>
  <div class="common-layout">
    <HeaderBar class="fixed-header" />
    
    <!-- 顶部装饰背景 -->
    <div class="page-header-bg">
      <div class="header-overlay"></div>
      <div class="header-content">
        <h1 class="page-title">寻味河北</h1>
        <p class="page-subtitle">探索地道风味 · 发现身边美食</p>
      </div>
    </div>

    <div class="main-container">
      <!-- 悬浮搜索筛选面板 -->
      <div class="filter-panel">
        <div class="search-row">
          <!-- 城市选择 -->
          <el-popover
            placement="bottom-start"
            :width="popoverWidth"
            trigger="click"
            popper-class="city-popover-card"
            :show-arrow="false"
            :offset="10"
          >
            <template #reference>
              <div class="location-trigger">
                <el-icon class="loc-icon"><Location /></el-icon>
                <span class="loc-text">{{ currentLocation }}</span>
                <el-icon class="arrow-icon"><ArrowDown /></el-icon>
              </div>
            </template>

            <div class="city-selector-content">
              <div class="location-row" @click="useCurrentLocation">
                <div class="loc-label">当前位置</div>
                <div class="loc-value">
                  <el-icon><Position /></el-icon>
                  {{ locationCity }}
                </div>
              </div>
              
              <div class="province-section">
                <div class="section-title">河北省城市列表</div>
                <div class="selector-body">
                  <!-- Left: Cities -->
                  <div class="city-column">
                    <div 
                      v-for="city in HEBEI_CITIES" 
                      :key="city.name"
                      class="city-item"
                      :class="{ active: activeCity && activeCity.name === city.name }"
                      @mouseenter="handleCityClick(city)"
                    >
                      <span>{{ city.name }}</span>
                      <el-icon class="arrow"><ArrowRight /></el-icon>
                    </div>
                  </div>
                  
                  <!-- Right: Districts -->
                  <div class="district-column">
                    <template v-if="activeCity">
                      <div class="district-header">
                        <span class="curr-city">{{ activeCity.name }}</span>
                        <span class="sub-text">选择具体区县</span>
                      </div>
                      <div class="district-grid">
                        <div class="district-item all-item" @click="selectCity(activeCity.name, activeCity.adcode)">
                          全城
                        </div>
                        <div 
                          v-for="dist in activeCity.districts" 
                          :key="dist.adcode" 
                          class="district-item"
                          @click="selectCity(dist.name, dist.adcode)"
                        >
                          {{ dist.name }}
                        </div>
                      </div>
                    </template>
                    <div class="district-placeholder" v-else>
                      <el-icon class="placeholder-icon"><MapLocation /></el-icon>
                      <div>请点击左侧城市选择区域</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-popover>

          <div class="divider"></div>
          <div class="search-input-wrapper">
            <el-icon class="search-prefix"><Search /></el-icon>
            <input 
              v-model="searchQuery" 
              type="text" 
              placeholder="搜索美食、餐厅..." 
              class="search-input"
              @keyup.enter="handleSearch"
            />
          </div>
          <button class="search-button" @click="handleSearch">搜索</button>
        </div>
      </div>

      <!-- 特色美食推荐 (已隐藏，只保留热门餐厅) -->
      <!-- <div class="section-container">
        <div class="section-header">
          <div class="header-left">
            <h2 class="section-title">必吃榜单</h2>
            <span class="section-desc">本地人推荐的地道风味</span>
          </div>
          <span class="more-link" @click="openFoodDialog">查看更多 <el-icon><ArrowRight /></el-icon></span>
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
      </div> -->

      <!-- 热门餐厅列表 -->
      <div class="section-container" id="restaurant-section">
        <div class="section-header">
          <div class="header-left">
            <h2 class="section-title">热门餐厅</h2>
            <span class="section-desc">探寻城市角落的美味惊喜</span>
          </div>
        </div>

        <div class="filter-bar">
          <span class="filter-label">分类：</span>
          <div class="filter-chips">
            <span 
              v-for="tab in filterTabs" 
              :key="tab"
              class="chip"
              :class="{ active: activeTab === tab }"
              @click="activeTab = tab"
            >
              {{ tab }}
            </span>
          </div>
        </div>

        <div class="restaurant-list" v-loading="loading">
          <div v-for="restaurant in filteredRestaurants" :key="restaurant.id" class="restaurant-card" @click="goToDetail(restaurant.id)">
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
                <button class="book-btn" @click.stop="goToDetail(restaurant.id)">
                  查看详情
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="pagination-container" v-if="totalRestaurants > 0">
          <el-pagination
            v-model:current-page="pageNum"
            :page-size="10"
            :total="totalRestaurants"
            layout="prev, pager, next"
            @current-change="fetchRestaurants"
          />
        </div>
      </div>

      <!-- 更多美食弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        width="80%"
        :show-close="false"
        class="food-dialog"
        align-center
        destroy-on-close
      >
        <template #header="{ close }">
          <div class="dialog-header-bg">
            <div class="dialog-header-content">
              <h3>燕赵风味图鉴</h3>
              <p>汇集河北各地经典美食，探寻舌尖上的非遗记忆</p>
            </div>
            <button class="close-btn" @click="close">
              <el-icon><Close /></el-icon>
            </button>
          </div>
        </template>
        
        <div class="dialog-body">
          <div class="dialog-food-grid">
            <div v-for="food in allFeaturedFoods" :key="food.id" class="dialog-food-card">
              <div class="dialog-img-box">
                <img :src="food.image" :alt="food.name" loading="lazy" />
              </div>
              <div class="dialog-card-content">
                <div class="card-top">
                  <h4>{{ food.name }}</h4>
                </div>
                <p class="desc">{{ food.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Search, Location, ArrowRight, LocationInformation, Trophy, ArrowDown, MapLocation, Position } from '@element-plus/icons-vue'
import { getUserCity } from '@/api/user'
import { getRestaurantList, type RestaurantItem } from '@/api/food'
import { ElMessage } from 'element-plus'
import { HEBEI_CITIES, type City } from '@/constants/cities'

const route = useRoute()
const router = useRouter()

const goToDetail = (id: string | number) => {
  router.push(`/food/${id}`)
}

const popoverWidth = ref(600)
const updatePopoverWidth = () => {
  const width = window.innerWidth
  if (width < 640) {
    popoverWidth.value = width - 40
  } else {
    popoverWidth.value = 600
  }
}

onMounted(() => {
  updatePopoverWidth()
  window.addEventListener('resize', updatePopoverWidth)
})

onUnmounted(() => {
  window.removeEventListener('resize', updatePopoverWidth)
})
const searchQuery = ref('')
const currentLocation = ref('定位中') // Display text (City Name)
const userCoordinates = ref('') // Coordinates (lat,lng)
const locationCity = ref('上海')
const locationAdCode = ref('')
const activeCity = ref<City | null>(null)
const selectedAdCode = ref('')

const activeTab = ref('全部')
const filterTabs = ['全部', '地方菜', '烧烤', '火锅', '西餐', '快餐', '自助']
const typeMap: Record<string, number> = {
  '全部': 0,
  '地方菜': 1,
  '烧烤': 2,
  '火锅': 3,
  '西餐': 4,
  '快餐': 5,
  '自助': 6
}

// Mock Data for Featured Food
const dialogVisible = ref(false)

const allFeaturedFoods = ref([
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

const featuredFoods = computed(() => allFeaturedFoods.value.slice(0, 4))

const openFoodDialog = () => {
  console.log('Opening food dialog...')
  try {
    dialogVisible.value = true
  } catch (e) {
    console.error('Error opening dialog:', e)
    ElMessage.error('无法打开弹窗')
  }
}

// Fetch Data for Restaurants
const restaurants = ref<RestaurantItem[]>([])
const loading = ref(false)
const totalRestaurants = ref(0)
const pageNum = ref(1)

let currentSearchId = 0;

const fetchRestaurants = async () => {
  if (!selectedAdCode.value) return;
  
  const searchId = ++currentSearchId;
  loading.value = true;
  try {
    const params = {
      name: searchQuery.value || undefined,
      adCode: selectedAdCode.value,
      pageNum: pageNum.value,
      currentLocation: userCoordinates.value || '', // Use coordinates if available
      type: typeMap[activeTab.value] === 0 ? undefined : typeMap[activeTab.value]
    };
    
    const res = await getRestaurantList(params);
    if (searchId !== currentSearchId) return;

    if (res.code === 200 && res.data) {
      restaurants.value = res.data.list;
      totalRestaurants.value = res.data.total;
    } else {
      ElMessage.error(res.msg || '获取餐厅列表失败');
    }
  } catch (error) {
    if (searchId !== currentSearchId) return;
    console.error('Failed to fetch restaurants:', error);
    ElMessage.error('获取餐厅列表失败');
  } finally {
    if (searchId === currentSearchId) {
      loading.value = false;
    }
  }
};

watch(activeTab, () => {
  pageNum.value = 1;
  fetchRestaurants();
});

const filteredRestaurants = computed(() => restaurants.value)

const handleSearch = () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  ElMessage.success(`正在搜索：${searchQuery.value}`)
  pageNum.value = 1;
  fetchRestaurants();
  scrollToRestaurants()
}

const scrollToRestaurants = () => {
  const element = document.getElementById('restaurant-section')
  if (element) {
    element.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

const fetchCity = async () => {
  try {
    const cityInfo = await getUserCity()
    if (cityInfo && cityInfo.city) {
      locationCity.value = cityInfo.city
      locationAdCode.value = cityInfo.adcode
      
      selectedAdCode.value = cityInfo.adcode
      currentLocation.value = cityInfo.city
      
      // Trigger initial load
      fetchRestaurants()
    }
  } catch (error) {
    console.error('Failed to fetch city info:', error)
    // Fallback if everything fails
    currentLocation.value = '上海'
    fetchRestaurants()
  }
}

const handleCityClick = (city: City) => {
  activeCity.value = city
}

const selectCity = (name: string, adcode: string) => {
  currentLocation.value = name
  selectedAdCode.value = adcode
  activeCity.value = null
  document.body.click() // 关闭 Popover
  console.log('Selected city:', name, adcode)
  pageNum.value = 1;
  fetchRestaurants();
}

const useCurrentLocation = async () => {
  currentLocation.value = locationCity.value
  selectedAdCode.value = locationAdCode.value
  document.body.click()
  // Refresh coordinates and search
  await getGeoLocation()
  pageNum.value = 1;
  fetchRestaurants();
}

// Geolocation
const getGeoLocation = () => {
  return new Promise((resolve) => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          userCoordinates.value = `${position.coords.latitude},${position.coords.longitude}`
          console.log('User coordinates obtained:', userCoordinates.value)
          resolve(true)
        },
        (error) => {
          console.warn('Geolocation failed', error)
          resolve(false)
        },
        { 
          enableHighAccuracy: true, 
          timeout: 10000, 
          maximumAge: 0 
        }
      )
    } else {
      resolve(false)
    }
  })
}

onMounted(async () => {
  // 1. Try to get geolocation first
  await getGeoLocation()
  
  // 2. Then fetch city info (this will trigger initial fetchRestaurants)
  await fetchCity()
  
  if (route.query.keyword) {
    searchQuery.value = route.query.keyword as string
    handleSearch()
  }
})
</script>

<style>
/* Global Popover Styles */
.city-popover-card {
  padding: 0 !important;
  border-radius: 12px !important;
  box-shadow: 0 8px 40px rgba(0,0,0,0.12) !important;
  border: none !important;
  overflow: hidden;
}

.city-selector-content {
  background: #fff;
  display: flex;
  flex-direction: column;
}

.location-row {
  padding: 16px 20px;
  background: #f9fafb;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  border-bottom: 1px solid #ebeef5;
  transition: background 0.2s;
}

.location-row:hover {
  background: #f0f2f5;
}

.loc-label {
  font-size: 13px;
  color: #909399;
}

.loc-value {
  display: flex;
  align-items: center;
  gap: 4px;
  font-weight: 600;
  color: #409eff;
  font-size: 15px;
}

.province-section {
  padding: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.section-title {
  padding: 12px 20px;
  font-size: 13px;
  font-weight: 600;
  color: #909399;
  background: #fff;
  border-bottom: 1px solid #f2f6fc;
}

.selector-body {
  display: flex;
  height: 400px;
}

.city-column {
  width: 160px;
  overflow-y: auto;
  border-right: 1px solid #f2f6fc;
  background: #fcfcfc;
}

.city-item {
  padding: 12px 20px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.2s;
}

.city-item:hover {
  background: #ecf5ff;
  color: #409eff;
}

.city-item.active {
  background: #fff;
  color: #409eff;
  font-weight: 600;
  position: relative;
  box-shadow: inset 3px 0 0 #409eff;
}

.city-item .arrow {
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.2s;
}

.city-item:hover .arrow,
.city-item.active .arrow {
  opacity: 1;
}

.district-column {
  flex: 1;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.district-header {
  padding: 16px 24px;
  border-bottom: 1px dashed #ebeef5;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.curr-city {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
}

.sub-text {
  font-size: 12px;
  color: #909399;
}

.district-grid {
  padding: 20px 24px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  overflow-y: auto;
  align-content: flex-start;
}

.district-item {
  padding: 8px 16px;
  background: #f5f7fa;
  border-radius: 6px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.district-item:hover {
  background: #ecf5ff;
  color: #409eff;
  border-color: #d9ecff;
}

.district-item.all-item {
  background: #ecf5ff;
  color: #409eff;
  font-weight: 600;
}

.district-placeholder {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 14px;
  gap: 12px;
}

.placeholder-icon {
  font-size: 48px;
  color: #e4e7ed;
}

.city-column::-webkit-scrollbar,
.district-grid::-webkit-scrollbar {
  width: 6px;
}

.city-column::-webkit-scrollbar-thumb,
.district-grid::-webkit-scrollbar-thumb {
  background: #e4e7ed;
  border-radius: 3px;
}

.city-column::-webkit-scrollbar-track,
.district-grid::-webkit-scrollbar-track {
  background: transparent;
}
</style>

<style scoped>
.common-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
  display: flex;
  flex-direction: column;
}

.fixed-header {
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

/* 顶部背景区 */
.page-header-bg {
  position: relative;
  height: 280px;
  background-image: url('https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-1.2.1&auto=format&fit=crop&w=1920&q=80');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.15);
}

.header-content {
  text-align: center;
  z-index: 1;
  transform: translateY(-20px);
  color: white;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.page-title {
  font-size: 48px;
  font-weight: 800;
  color: white;
  margin-bottom: 12px;
  letter-spacing: 2px;
}

.page-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.95);
  font-weight: 500;
  letter-spacing: 1px;
}

/* 主容器 */
.main-container {
  max-width: 1200px;
  width: 100%;
  margin: -36px auto 40px;
  padding: 0 20px;
  z-index: 10;
  position: relative;
  box-sizing: border-box;
}

/* 筛选面板 */
.filter-panel {
  background: #ffffff;
  border-radius: 20px;
  padding: 24px 32px;
  box-shadow: 0 10px 40px -10px rgba(0, 0, 0, 0.08);
  margin-bottom: 32px;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.location-trigger {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}

.location-trigger:hover {
  background: #f8fafc;
}

.loc-icon { font-size: 18px; color: #ff7e5f; }
.loc-text { font-weight: 600; color: #334155; font-size: 15px; }
.arrow-icon { font-size: 12px; color: #94a3b8; }

.divider {
  width: 1px;
  height: 24px;
  background: #e2e8f0;
}

.search-input-wrapper {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
}

.search-prefix {
  position: absolute;
  left: 12px;
  font-size: 18px;
  color: #94a3b8;
}

.search-input {
  width: 100%;
  height: 48px;
  padding: 0 16px 0 40px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 16px;
  color: #334155;
  outline: none;
  transition: all 0.2s;
  background: #f8fafc;
}

.search-input:focus {
  border-color: #ff7e5f;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(255, 126, 95, 0.1);
}

.search-button {
  height: 48px;
  padding: 0 32px;
  background: linear-gradient(135deg, #ff7e5f 0%, #feb47b 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.1s, box-shadow 0.2s;
}

.search-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 126, 95, 0.3);
}

.filter-bar {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.filter-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
  margin-right: 12px;
  white-space: nowrap;
}

.filter-chips {
  display: flex;
  flex-wrap: nowrap;
  gap: 10px;
  overflow-x: auto;
  padding: 4px;
  /* Hide scrollbar but keep functionality */
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.filter-chips::-webkit-scrollbar {
  display: none;
}

.chip {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  color: #475569;
  cursor: pointer;
  background: #f1f5f9;
  transition: all 0.2s;
  user-select: none;
}

.chip:hover {
  background: #e2e8f0;
  color: #334155;
}

.chip.active {
  background: #fff5f2;
  color: #ff7e5f;
  font-weight: 600;
  box-shadow: 0 0 0 1px #ff7e5f;
}

/* Section Common */
.section-container {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.section-title {
  font-size: 24px;
  font-weight: 800;
  color: #1e293b;
  margin: 0;
}

.section-desc {
  font-size: 13px;
  color: #64748b;
  background: #f1f5f9;
  padding: 4px 12px;
  border-radius: 20px;
}

.more-link {
  color: #64748b;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  transition: color 0.2s;
}

.more-link:hover {
  color: #ff7e5f;
}

/* Food Grid */
.food-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.food-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.food-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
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
  transform: scale(1.1);
}

.food-overlay {
  position: absolute;
  top: 12px;
  left: 12px;
}

.food-tag {
  background: rgba(255, 255, 255, 0.95);
  color: #ff7e5f;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.food-info {
  padding: 16px;
}

.food-info h3 {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}

.food-info p {
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Restaurant List */
.restaurant-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 200px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  margin-bottom: 20px;
}

.restaurant-card {
  display: flex;
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  gap: 24px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  border: 1px solid transparent;
}

.restaurant-card:hover {
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
  border-color: #f1f5f9;
}

.res-img-wrapper {
  width: 240px;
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
  background: rgba(255, 255, 255, 0.95);
  color: #ff7e5f;
  padding: 4px 8px;
  border-radius: 8px;
  font-weight: 800;
  font-size: 14px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  backdrop-filter: blur(4px);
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
  color: #1e293b;
  margin: 0;
}

.res-price {
  color: #f43f5e;
}

.currency { font-size: 14px; font-weight: 600; }
.amount { font-size: 24px; font-weight: 800; font-family: 'DIN Alternate', sans-serif; }
.unit { font-size: 12px; color: #94a3b8; }

.res-meta-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.separator {
  color: #e2e8f0;
  font-size: 12px;
}

.meta-text {
  font-size: 14px;
  color: #64748b;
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
  background: #fff1f2;
  color: #f43f5e;
}

.res-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed #e2e8f0;
  padding-top: 16px;
}

.res-address {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #94a3b8;
  font-size: 13px;
}

.distance {
  margin-left: 8px;
  padding-left: 8px;
  border-left: 1px solid #e2e8f0;
}

.book-btn {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 0 24px;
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
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

@media (max-width: 992px) {
  .food-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 768px) {
  .page-header-bg { height: 240px; }
  .page-title { font-size: 32px; }
  .main-container { padding: 0 12px; }
  
  .filter-panel { padding: 16px; }
  .search-row { flex-direction: column; align-items: stretch; gap: 12px; }
  .location-trigger { justify-content: space-between; background: #f8fafc; }
  .divider { display: none; }
  .search-button { width: 100%; }
  
  .food-grid { grid-template-columns: 1fr; }
  
  .restaurant-card { flex-direction: column; padding: 16px; }
  .res-img-wrapper { width: 100%; height: 180px; }
  .res-footer { flex-direction: column; gap: 12px; align-items: flex-start; }
  .res-address { width: 100%; justify-content: space-between; }
  .book-btn { width: 100%; }
}

/* 弹窗样式 */
:deep(.food-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  padding: 0;
}

:deep(.el-dialog__header) {
  padding: 0;
  margin: 0;
}

:deep(.el-dialog__body) {
  padding: 0;
}

.dialog-header-bg {
  height: 200px;
  background: linear-gradient(120deg, #ff9a9e 0%, #fecfef 99%, #fecfef 100%), url('https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-1.2.1&auto=format&fit=crop&w=1920&q=80');
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 30px 40px;
}

.dialog-header-bg::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.7) 0%, rgba(0,0,0,0.2) 100%);
}

.dialog-header-content {
  position: relative;
  z-index: 2;
  color: white;
}

.dialog-header-content h3 {
  font-size: 36px;
  font-weight: 800;
  margin: 0 0 8px 0;
  letter-spacing: 1px;
}

.dialog-header-content p {
  font-size: 16px;
  opacity: 0.9;
  margin: 0;
}

.close-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.3);
  color: white;
  font-size: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  z-index: 10;
}

.close-btn:hover {
  background: rgba(255,255,255,0.4);
  transform: rotate(90deg);
}

.dialog-body {
  padding: 40px;
  background: #f8fafc;
  max-height: 60vh;
  overflow-y: auto;
}

/* Custom Scrollbar for Dialog Body */
.dialog-body::-webkit-scrollbar {
  width: 8px;
}
.dialog-body::-webkit-scrollbar-track {
  background: transparent;
}
.dialog-body::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 4px;
}

.dialog-food-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 24px;
}

.dialog-food-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  border: 1px solid #f1f5f9;
}

.dialog-food-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 20px -5px rgba(0, 0, 0, 0.1);
}

.dialog-img-box {
  height: 160px;
  position: relative;
  overflow: hidden;
}

.dialog-img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.dialog-food-card:hover .dialog-img-box img {
  transform: scale(1.1);
}

.dialog-card-content {
  padding: 16px 16px 20px;
  display: flex;
  flex-direction: column;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.card-top h4 {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
  flex: 1;
  line-height: 1.4;
}

.desc {
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
  margin-bottom: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 38px;
}
</style>
