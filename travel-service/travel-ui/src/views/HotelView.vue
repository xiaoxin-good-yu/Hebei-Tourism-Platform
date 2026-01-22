<template>
  <div class="common-layout">
    <el-container class="page-container" direction="vertical">
      <HeaderBar />
      
      <el-main class="main-content-wrapper">
        <div class="hotel-page-container">
          <!-- 顶部搜索栏 - 悬浮胶囊样式 -->
          <div class="search-banner">
            <div class="search-box">
            <el-popover
                placement="bottom-start"
                :width="600"
                trigger="click"
                popper-class="city-popover-card"
                :show-arrow="false"
                :offset="10"
              >
                <template #reference>
                  <div class="search-field city-field">
                    <div class="label">目的地</div>
                    <div class="value">
                      <el-icon class="icon"><MapLocation /></el-icon>
                      <span>{{ searchForm.city }}</span>
                    </div>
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
                          :class="{ active: activeCity?.name === city.name }"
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
                            <div class="district-item all-item" @click="selectCity(activeCity.name)">
                              全城
                            </div>
                            <div 
                              v-for="dist in activeCity.districts" 
                              :key="dist" 
                              class="district-item"
                              @click="selectCity(dist)"
                            >
                              {{ dist }}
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
              
              <div class="search-field date-field">
                <!-- Custom Display -->
                <div class="date-display-content">
                  <div class="label">入住退房日期</div>
                  <div class="value">
                    <el-icon class="icon"><Calendar /></el-icon>
                    <span>{{ formattedStartDate }} - {{ formattedEndDate }}</span>
                    <span class="tag">{{ stayDays }}晚</span>
                  </div>
                </div>
                
                <!-- Invisible Picker Overlay -->
                <el-date-picker
                  v-model="dateRange"
                  type="daterange"
                  class="date-picker-overlay"
                  start-placeholder="入住日期"
                  end-placeholder="退房日期"
                  :clearable="false"
                  popper-class="hotel-date-picker-popper"
                  format="YYYY/MM/DD"
                  value-format="YYYY-MM-DD"
                  @change="handleDateChange"
                />
              </div>
              <div class="divider"></div>

              <div class="search-field people-field">
                <div class="label">入住人数</div>
                <div class="value">
                  <el-icon class="icon"><User /></el-icon>
                  <el-input v-model="searchForm.people" class="transparent-input" placeholder="人数" />
                </div>
              </div>
              <div class="divider"></div>

              <div class="search-field keyword-field">
                <div class="label">关键词</div>
                <div class="value">
                  <el-input v-model="searchForm.keyword" class="transparent-input" placeholder="位置 / 品牌 / 酒店" />
                </div>
              </div>

              <el-button type="primary" class="search-btn" round>
                <el-icon class="search-icon"><Search /></el-icon>
                搜索
              </el-button>
            </div>
          </div>

          <!-- 主体内容区域 -->
          <div class="content-body">
            <!-- 左侧筛选栏 -->
            <aside class="filters-sidebar">
              <!-- 地图入口 -->
              <div class="map-card">
                <div class="map-content">
                  <el-icon class="map-icon"><MapLocation /></el-icon>
                  <span>地图找房</span>
                </div>
              </div>

              <!-- 价格筛选 -->
              <div class="filter-group">
                <div class="group-title">价格范围</div>
                <div class="price-slider">
                  <el-slider v-model="priceRange" range :max="3000" :step="100" />
                  <div class="price-range-text">¥{{ priceRange[0] }} - ¥{{ priceRange[1] }}+</div>
                </div>
              </div>

              <!-- 热门筛选 -->
              <div class="filter-group">
                <div class="group-title">热门筛选</div>
                <div class="checkbox-grid">
                  <el-checkbox-group v-model="selectedFilters">
                    <el-checkbox label="免费取消" class="custom-checkbox" />
                    <el-checkbox label="立即确认" class="custom-checkbox" />
                    <el-checkbox label="含早餐" class="custom-checkbox" />
                    <el-checkbox label="免费停车" class="custom-checkbox" />
                    <el-checkbox label="游泳池" class="custom-checkbox" />
                    <el-checkbox label="健身房" class="custom-checkbox" />
                  </el-checkbox-group>
                </div>
              </div>

              <!-- 住宿类型 -->
              <div class="filter-group">
                <div class="group-title">住宿类型</div>
                <div class="checkbox-grid">
                  <el-checkbox-group v-model="selectedFilters">
                    <el-checkbox label="豪华酒店" class="custom-checkbox" />
                    <el-checkbox label="经济型" class="custom-checkbox" />
                    <el-checkbox label="民宿公寓" class="custom-checkbox" />
                    <el-checkbox label="度假村" class="custom-checkbox" />
                  </el-checkbox-group>
                </div>
              </div>
              
               <!-- 品牌 -->
               <div class="filter-group">
                <div class="group-title">品牌连锁</div>
                <div class="checkbox-grid">
                  <el-checkbox-group v-model="selectedFilters">
                    <el-checkbox label="喜来登" class="custom-checkbox" />
                    <el-checkbox label="希尔顿" class="custom-checkbox" />
                    <el-checkbox label="万豪" class="custom-checkbox" />
                    <el-checkbox label="全季" class="custom-checkbox" />
                    <el-checkbox label="亚朵" class="custom-checkbox" />
                  </el-checkbox-group>
                </div>
              </div>
            </aside>

            <!-- 右侧酒店列表 -->
            <main class="hotel-list-section">
              <!-- 顶部工具条 -->
              <div class="list-toolbar">
                <div class="result-count">
                  共找到 <span>{{ hotels.length }}</span> 家好评酒店
                </div>
                <div class="sort-tabs">
                  <span class="sort-item active">推荐排序</span>
                  <span class="sort-item">评分最高</span>
                  <span class="sort-item">价格最低</span>
                  <span class="sort-item">距离最近</span>
                </div>
              </div>

              <!-- 酒店列表 -->
              <div class="hotel-list">
                <div class="hotel-card" v-for="hotel in hotels" :key="hotel.id">
                  <div class="card-left">
                    <img :src="hotel.image" :alt="hotel.name" class="hotel-img" />
                    <div class="favorite-btn">
                      <el-icon><Star /></el-icon>
                    </div>
                  </div>
                  
                  <div class="card-middle">
                    <div class="hotel-header">
                      <h3 class="hotel-name">{{ hotel.name }}</h3>
                      <div class="hotel-badges">
                        <span class="badge diamond" v-if="hotel.level.includes('豪华')">
                          <el-icon><Trophy /></el-icon> {{ hotel.level }}
                        </span>
                        <span class="badge" v-else>{{ hotel.level }}</span>
                      </div>
                    </div>

                    <div class="hotel-rating-row">
                      <div class="score-badge">{{ hotel.rating }}</div>
                      <div class="rating-info">
                        <span class="rating-text">超棒</span>
                        <span class="review-count">{{ hotel.reviews }}条点评</span>
                      </div>
                    </div>

                    <div class="hotel-location">
                      <el-icon><MapLocation /></el-icon>
                      {{ hotel.location }}
                      <span class="map-link">查看地图</span>
                    </div>

                    <div class="hotel-tags">
                      <span class="tag" v-for="tag in hotel.tags" :key="tag">{{ tag }}</span>
                    </div>
                  </div>

                  <div class="card-right">
                    <div class="price-section">
                      <div class="original-price" v-if="hotel.originalPrice > hotel.price">¥{{ hotel.originalPrice }}</div>
                      <div class="current-price">
                        <span class="symbol">¥</span>
                        <span class="num">{{ hotel.price }}</span>
                        <span class="unit">起</span>
                      </div>
                      <div class="tax-info">已含税费</div>
                    </div>
                    <div class="action-section">
                      <el-button type="primary" class="book-btn" round>查看详情</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </main>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Search, MapLocation, User, Calendar, Star, Trophy, Position, ArrowRight } from '@element-plus/icons-vue'
import { getUserCity } from '@/api/user'
import { HEBEI_CITIES, type City } from '@/constants/cities'

const route = useRoute()

const searchForm = ref({
  city: '定位中',
  dates: '',
  people: '2成人',
  keyword: ''
})

// Date Logic
const today = new Date()
const tomorrow = new Date(today)
tomorrow.setDate(today.getDate() + 1)

const dateRange = ref<[Date, Date]>([today, tomorrow])

const formatDate = (date: Date | string) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getMonth() + 1}月${d.getDate()}日`
}

const formattedStartDate = computed(() => {
  return dateRange.value?.[0] ? formatDate(dateRange.value[0]) : ''
})

const formattedEndDate = computed(() => {
  return dateRange.value?.[1] ? formatDate(dateRange.value[1]) : ''
})

const stayDays = computed(() => {
  if (!dateRange.value?.[0] || !dateRange.value?.[1]) return 0
  const start = new Date(dateRange.value[0])
  const end = new Date(dateRange.value[1])
  const diffTime = Math.abs(end.getTime() - start.getTime())
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
})

const handleDateChange = (val: any) => {
  console.log('Date changed:', val)
  // Ensure we have valid dates
  if (val && val.length === 2) {
    // Force update if needed, though v-model should handle it
  }
}

// Sync to searchForm (optional)
watch(dateRange, () => {
  searchForm.value.dates = `${formattedStartDate.value} - ${formattedEndDate.value}`
}, { immediate: true })

const locationCity = ref('上海') // Default fallback
const activeCity = ref<City | null>(null) // Currently hovered/selected city in the list

const fetchCity = async () => {
  try {
    const { city } = await getUserCity()
    locationCity.value = city || '上海'
    // If it's initial load and we haven't set a city yet, use location
    if (searchForm.value.city === '定位中') {
      searchForm.value.city = locationCity.value
    }
  } catch {
    locationCity.value = '上海'
    if (searchForm.value.city === '定位中') {
      searchForm.value.city = '上海'
    }
  }
}

const handleCityClick = (city: City) => {
  activeCity.value = city
}

const selectCity = (cityName: string) => {
  searchForm.value.city = cityName
  // Close popover logic is handled by Element Plus if we click outside, 
  // but for explicit close we might need a ref to popover. 
  // However, usually selecting an item should close it.
  // We can use document.body.click() hack or a proper visible binding if needed.
  // For now, let's just set the value.
}

const useCurrentLocation = () => {
  searchForm.value.city = locationCity.value
}

onMounted(() => {
  fetchCity()
  if (route.query.keyword) {
    searchForm.value.keyword = route.query.keyword as string
  }
})

const priceRange = ref([0, 3000])
const selectedFilters = ref<string[]>([])

// Mock Data
const hotels = ref([
  {
    id: 1,
    name: '上海浦东喜来登由由大酒店',
    image: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.8,
    reviews: 2883,
    level: '豪华型',
    location: '浦东新区 · 距离市中心 4.5km',
    tags: ['环境优雅', '服务周到', 'SPA', '泳池'],
    roomType: '高级大床房',
    capacity: '2人',
    price: 850,
    originalPrice: 1000
  },
  {
    id: 2,
    name: '上海静安瑞吉酒店',
    image: 'https://images.unsplash.com/photo-1582719508461-905c673771fd?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.9,
    reviews: 6614,
    level: '豪华型',
    location: '静安区 · 距离市中心 1.2km',
    tags: ['管家服务', '海派摩登', '行政酒廊'],
    roomType: '豪华双床房',
    capacity: '2人',
    price: 1200,
    originalPrice: 1500
  },
  {
    id: 3,
    name: '上海外滩W酒店',
    image: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.7,
    reviews: 3200,
    level: '豪华型',
    location: '虹口区 · 距离外滩 0.5km',
    tags: ['时尚设计', '网红打卡', '江景房'],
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
    location: '黄浦区 · 外滩核心区',
    tags: ['历史悠久', '奢华体验', '爵士乐'],
    roomType: '费尔蒙大床房',
    capacity: '2人',
    price: 2800,
    originalPrice: 3200
  },
  {
    id: 5,
    name: '上海迪士尼乐园酒店',
    image: 'https://images.unsplash.com/photo-1560624052-449f5ddf0c31?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
    rating: 4.8,
    reviews: 5000,
    level: '主题乐园',
    location: '浦东新区 · 迪士尼度假区',
    tags: ['亲子首选', '童话世界', '接驳车'],
    roomType: '豪华花园景观房',
    capacity: '2大1小',
    price: 3500,
    originalPrice: 4000
  }
])
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
  background-color: #f6f9fc;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.main-content-wrapper {
  padding: 0;
  overflow: visible;
}

.hotel-page-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-bottom: 60px;
}

/* 顶部搜索栏 - 悬浮胶囊 */
.search-banner {
  width: 100%;
  background: #fff;
  padding: 24px 0;
  box-shadow: 0 4px 20px rgba(0,0,0,0.03);
  display: flex;
  justify-content: center;
  position: sticky;
  top: 0;
  z-index: 100;
}

.search-box {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 50px;
  display: flex;
  align-items: center;
  padding: 8px;
  box-shadow: 0 8px 30px rgba(0,0,0,0.06);
  transition: all 0.3s ease;
}

.search-box:hover {
  box-shadow: 0 12px 40px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.search-field {
  padding: 4px 24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s;
  border-radius: 32px;
}

.search-field:hover {
  background: #f5f7fa;
}

.label {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
  margin-bottom: 2px;
}

.value {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.icon {
  font-size: 16px;
  color: #409eff;
}

.tag {
  background: #ecf5ff;
  color: #409eff;
  font-size: 12px;
  padding: 1px 6px;
  border-radius: 4px;
  margin-left: 4px;
}

.divider {
  width: 1px;
  height: 32px;
  background: #ebeef5;
}

.transparent-input {
  width: 140px;
}

.transparent-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background: transparent;
  padding: 0;
}

.transparent-input :deep(.el-input__inner) {
  font-weight: 600;
  color: #303133;
}

.search-btn {
  height: 52px;
  border-radius: 40px;
  padding: 0 32px;
  font-size: 16px;
  font-weight: 600;
  margin-left: 12px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

.search-btn:hover {
  transform: scale(1.02);
}

/* 主体内容 */
.content-body {
  width: 1200px;
  margin-top: 32px;
  display: flex;
  gap: 32px;
  padding: 0 20px;
}

/* 侧边栏 */
.filters-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.map-card {
  height: 120px;
  background-image: url('@/assets/images/login.jpg'); /* 可以换成地图背景图 */
  background-size: cover;
  background-position: center;
  border-radius: 16px;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.map-card::before {
  content: '';
  position: absolute;
  top:0; left:0; right:0; bottom:0;
  background: rgba(0,0,0,0.2);
}

.map-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.15);
}

.map-content {
  position: relative;
  background: #fff;
  padding: 8px 20px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #303133;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
}

.filter-group {
  margin-bottom: 32px;
}

.group-title {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 16px;
}

.price-range-text {
  text-align: right;
  font-size: 14px;
  color: #606266;
  margin-top: 8px;
  font-weight: 500;
}

.checkbox-grid {
  display: flex;
  flex-direction: column;
}

.checkbox-grid :deep(.el-checkbox-group) {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 8px;
}

.custom-checkbox {
  margin-right: 0;
  height: auto;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  justify-content: flex-start;
}

/* 列表区域 */
.hotel-list-section {
  flex: 1;
}

.list-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 16px 24px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.result-count {
  font-size: 14px;
  color: #606266;
}

.result-count span {
  font-weight: 700;
  color: #303133;
  font-size: 16px;
}

.sort-tabs {
  display: flex;
  gap: 24px;
}

.sort-item {
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  position: relative;
  padding-bottom: 4px;
  transition: all 0.2s;
}

.sort-item:hover {
  color: #409eff;
}

.sort-item.active {
  color: #409eff;
  font-weight: 600;
}

.sort-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: #409eff;
  border-radius: 2px;
}

/* 酒店卡片 */
.hotel-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hotel-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  gap: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.hotel-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.08);
  border-color: #e4e7ed;
}

.card-left {
  position: relative;
  width: 260px;
  height: 190px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
}

.hotel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.hotel-card:hover .hotel-img {
  transform: scale(1.05);
}

.favorite-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 32px;
  height: 32px;
  background: rgba(255,255,255,0.9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #909399;
  transition: all 0.2s;
}

.favorite-btn:hover {
  color: #ff9900;
  transform: scale(1.1);
}

.card-middle {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.hotel-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.hotel-name {
  font-size: 20px;
  font-weight: 700;
  color: #1f2f3d;
  margin: 0;
}

.hotel-badges {
  display: flex;
  gap: 6px;
}

.badge {
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  background: #f4f4f5;
  color: #909399;
}

.badge.diamond {
  background: linear-gradient(135deg, #303133 0%, #606266 100%);
  color: #ffd700;
  display: flex;
  align-items: center;
  gap: 2px;
}

.hotel-rating-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.score-badge {
  background: #409eff;
  color: #fff;
  font-weight: 800;
  font-size: 16px;
  padding: 4px 8px;
  border-radius: 8px 8px 8px 2px;
}

.rating-info {
  display: flex;
  flex-direction: column;
}

.rating-text {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
  line-height: 1.2;
}

.review-count {
  font-size: 12px;
  color: #909399;
}

.hotel-location {
  font-size: 14px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 16px;
}

.map-link {
  color: #409eff;
  margin-left: 8px;
  cursor: pointer;
  text-decoration: underline;
}

.hotel-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: auto;
}

.tag {
  font-size: 12px;
  color: #606266;
  border: 1px solid #dcdfe6;
  padding: 2px 8px;
  border-radius: 4px;
}

.card-right {
  width: 160px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: flex-end;
  border-left: 1px dashed #ebeef5;
  padding-left: 20px;
}

.price-section {
  text-align: right;
  margin-bottom: 12px;
}

.original-price {
  text-decoration: line-through;
  color: #c0c4cc;
  font-size: 13px;
}

.current-price {
  color: #f56c6c;
  display: flex;
  align-items: baseline;
  justify-content: flex-end;
}

.symbol {
  font-size: 14px;
  font-weight: 600;
}

.num {
  font-size: 28px;
  font-weight: 800;
  line-height: 1;
  margin: 0 2px;
}

.unit {
  font-size: 12px;
  color: #909399;
}

.tax-info {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.book-btn {
  width: 100%;
  font-weight: 600;
  background: #409eff;
  border: none;
  height: 40px;
  transition: all 0.2s;
}

.book-btn:hover {
  background: #66b1ff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

@media (max-width: 1200px) {
  .content-body {
    width: 100%;
    padding: 0 16px;
  }
}

@media (max-width: 992px) {
  .search-box {
    flex-wrap: wrap;
    border-radius: 24px;
    padding: 16px;
    justify-content: center;
    gap: 8px;
  }
  
  .search-field {
    padding: 8px 16px;
    width: calc(50% - 12px);
  }
  
  .divider { display: none; }
  
  .search-btn {
    width: 100%;
    margin-left: 0;
    margin-top: 12px;
  }

  .content-body {
    flex-direction: column;
  }

  .filters-sidebar {
    width: 100%;
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
  }

  .map-card {
    width: 100%;
  }

  .filter-group {
    flex: 1;
    min-width: 200px;
    margin-bottom: 0;
  }
}

@media (max-width: 768px) {
  .search-field {
    width: 100%;
  }

  .hotel-card {
    flex-direction: column;
    gap: 16px;
  }

  .card-left {
    width: 100%;
    height: 220px;
  }

  .card-right {
    width: 100%;
    border-left: none;
    border-top: 1px dashed #ebeef5;
    padding-left: 0;
    padding-top: 16px;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
  }

  .price-section {
    margin-bottom: 0;
    text-align: left;
  }

  .current-price {
    justify-content: flex-start;
  }

  .action-section {
    width: 120px;
  }
}
</style>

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

/* Date Picker Overlay Styles */
.date-field {
  position: relative;
}

.date-picker-overlay {
  position: absolute !important;
  top: 0;
  left: 0;
  width: 100% !important;
  height: 100% !important;
  opacity: 0;
  z-index: 10;
  cursor: pointer;
  padding: 0 !important;
}

.date-picker-overlay :deep(.el-input__wrapper) {
  width: 100%;
  height: 100%;
  padding: 0;
  cursor: pointer;
}

/* Custom Date Picker Popup Styling */
.hotel-date-picker-popper {
  border-radius: 12px !important;
  box-shadow: 0 8px 40px rgba(0,0,0,0.12) !important;
  border: none !important;
  overflow: hidden;
}

.hotel-date-picker-popper .el-date-table td.today span {
  font-weight: 700;
  color: #409eff;
}

.hotel-date-picker-popper .el-date-table td.current:not(.disabled) span {
  background-color: #409eff;
  border-radius: 50%;
}

.hotel-date-picker-popper .el-picker-panel__shortcut {
  color: #606266;
}

.hotel-date-picker-popper .el-picker-panel__shortcut:hover {
  color: #409eff;
}
</style>