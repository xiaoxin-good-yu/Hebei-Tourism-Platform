<template>
  <div class="common-layout">
    <el-container class="page-container" direction="vertical">
      <HeaderBar />
      <el-main class="main-content">
        <div class="scenic-container">
          <!-- 顶部搜索筛选面板 -->
          <div class="top-panel">
            <div class="panel-content">
              <!-- 左侧搜索区域 -->
              <div class="search-section">
                <div class="search-wrapper">
                  <div class="location-selector" @click="detectLocation">
                    <el-icon class="location-icon"><Location /></el-icon>
                    <span class="location-text">{{ currentLocation }}</span>
                    <el-icon class="arrow-icon"><ArrowDown /></el-icon>
                    <div class="divider"></div>
                  </div>
                  <el-input 
                    v-model="query" 
                    placeholder="搜索景点名称、城市..." 
                    class="custom-input"
                    @keyup.enter="applyFilters"
                  />
                  <el-button type="primary" class="search-btn" @click="applyFilters">
                    <el-icon class="search-icon"><Search /></el-icon>
                  </el-button>
                </div>
              </div>

              <!-- 右侧筛选区域 -->
              <div class="filter-section">
                <div class="filter-group">
                  <div class="filter-row">
                    <span class="label">距离</span>
                    <div class="options">
                      <span 
                        v-for="opt in distanceOptions" 
                        :key="opt"
                        class="chip"
                        :class="{ active: selectedDistance === opt }"
                        @click="selectedDistance = opt; applyFilters()"
                      >
                        {{ opt }}
                      </span>
                    </div>
                  </div>
                  <div class="filter-row">
                    <span class="label">主题</span>
                    <div class="options">
                      <span 
                        v-for="opt in typeOptions" 
                        :key="opt"
                        class="chip"
                        :class="{ active: selectedType === opt }"
                        @click="toggleType(opt)"
                      >
                        {{ opt }}
                      </span>
                    </div>
                  </div>
                  <div class="filter-row">
                    <span class="label">排序</span>
                    <div class="options">
                      <span 
                        v-for="opt in rankingOptions" 
                        :key="opt"
                        class="chip"
                        :class="{ active: selectedRanking === opt }"
                        @click="selectedRanking = opt; applyFilters()"
                      >
                        {{ opt }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 结果列表 -->
          <div class="results-section">
            <el-scrollbar>
              <div class="results-content">
                <transition-group name="list" tag="div" class="card-grid">
                  <div v-for="item in data" :key="item.id" class="scenic-card" @click="goToDetail(item.id)">
                    <div class="card-image">
                      <img :src="item.image || defaultImage" alt="scenic" />
                      <div class="card-badges">
                        <span v-if="item.is5A" class="badge badge-5a">5A景区</span>
                      </div>
                      <div class="image-overlay"></div>
                    </div>
                    
                    <div class="card-content">
                      <div class="card-header">
                        <h3 class="card-title">{{ item.name }}</h3>
                        <div class="card-rating">
                          <span class="score">{{ item.rating.toFixed(1) }}</span>
                          <span class="score-text">超赞</span>
                        </div>
                      </div>
                      
                      <div class="card-meta">
                        <span class="meta-item">{{ item.location }} · 距您 {{ item.distance }}km</span>
                        <div class="tags">
                          <span v-for="t in item.types.slice(0, 3)" :key="t" class="tag">{{ t }}</span>
                        </div>
                      </div>

                      <div class="card-footer">
                        <div class="price-info">
                          <template v-if="!item.free">
                            <span class="currency">¥</span>
                            <span class="amount">{{ item.price }}</span>
                            <span class="unit">起</span>
                          </template>
                          <span v-else class="free-badge">免费开放</span>
                        </div>
                        <el-button class="book-btn" round>查看详情</el-button>
                      </div>
                    </div>
                  </div>
                </transition-group>
                
                <div class="pagination-wrapper">
                  <el-pagination
                    background
                    layout="prev, pager, next, jumper"
                    :total="total"
                    :page-size="pageSize"
                    v-model:current-page="currentPage"
                    @current-change="handlePageChange"
                  />
                </div>

                <el-empty v-if="data.length === 0" description="暂无符合条件的景点" :image-size="200" />
              </div>
            </el-scrollbar>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Location, Search, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getUserCity } from '@/api/user'
import { getViewList } from '@/api/view'
import type { ViewListVO } from '@/api/view'
import defaultImage from '@/assets/images/login.jpg'

const route = useRoute()
const router = useRouter()

type Scenic = {
  id: string
  name: string
  location: string
  distance: number
  rating: number
  price: number
  types: string[]
  is5A: boolean
  free: boolean
  todayAvailable: boolean
  image: string
}

const query = ref('')
const currentLocation = ref('定位中')
const currentCoords = ref('') // 存储经纬度坐标 "经度,纬度"
const distanceOptions = ['不限', '5km', '10km', '20km', '50km', '100km', '200km', '500km']
const selectedDistance = ref('不限')
const typeOptions = [
  '公园广场', '动植物园', '风景名胜', '海滨浴场', '滑雪场', '展览馆'
]
// 使用 string | null 表示单选，null 表示未选中
const selectedType = ref<string | null>(null)
const rankingOptions = ['综合排序', '评分最高', '价格最低', '距离最近']
const selectedRanking = ref('综合排序')

// 映射字典
const distanceMap: Record<string, number> = {
  '不限': 1,
  '5km': 2,
  '10km': 3,
  '20km': 4,
  '50km': 5,
  '100km': 6,
  '200km': 7,
  '500km': 8
}

const sortMap: Record<string, number> = {
  '综合排序': 1,
  '评分最高': 2,
  '价格最低': 3,
  '距离最近': 4
}

const typeMap: Record<string, number> = {
  '公园广场': 1,
  '动植物园': 2,
  '风景名胜': 3,
  '海滨浴场': 4,
  '滑雪场': 5,
  '展览馆': 6
}

const data = ref<Scenic[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

/**
 * 加载景点数据
 * 后端采用了双重保障策略计算距离：
 * 1. 优先使用高德驾车路径规划接口（准确，考虑路况）
 * 2. 若接口调用失败或无结果，降级使用 Haversine 公式计算直线距离（兜底，保证有数据）
 */
const loadData = async () => {
  loading.value = true
  try {
    const keyword = query.value || ''
    
    // 构造位置参数：优先使用精确坐标，如果坐标为空且定位已完成，则尝试使用城市名
    // 后端已支持自动将城市名转换为坐标进行计算
    const locationParam = currentCoords.value || (currentLocation.value === '定位中' ? '' : currentLocation.value)
    
    // 参数映射
    const typeParam = selectedType.value ? typeMap[selectedType.value] : undefined
    const distanceTypeParam = distanceMap[selectedDistance.value] || 1 // 默认为1(不限)
    const sortTypeParam = sortMap[selectedRanking.value] || 1 // 默认为1(综合排序)

    const res = await getViewList(keyword, currentPage.value, locationParam, typeParam, distanceTypeParam, sortTypeParam)
    if (res.code === 200) {
      const records = res.data?.list || []
      
      // 注意：此处 total 暂时硬编码为 1000 以支持无限滚动体验，后续可对接真实 total
      total.value = 1000
      
      data.value = records.map((item: ViewListVO) => {
        // 拼接位置信息：市 · 县/区
        let locationText = '未知'
        if (item.cityName && item.adName) {
          locationText = item.cityName === item.adName ? item.cityName : `${item.cityName} · ${item.adName}`
        } else {
          locationText = item.cityName || item.adName || '未知'
        }

        return {
          id: item.id,
          name: item.name,
          location: locationText,
          // 后端返回单位是米，转换为千米并保留1位小数
          distance: item.distance ? parseFloat((item.distance / 1000).toFixed(1)) : 0,
          rating: parseFloat(item.rating) || 4.5,
          price: parseFloat(item.cost) || 0,
          types: [], // 后端暂未返回类型标签
          is5A: false, 
          free: item.cost === '0' || !item.cost,
          todayAvailable: true,
          image: item.url || defaultImage
        }
      })
    }
  } catch (error) {
    console.error('Failed to load scenic spots', error)
    ElMessage.error('获取景点列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 获取用户当前城市/位置
 * 尝试浏览器原生定位获取精确坐标，失败则回退到 IP 城市定位
 */
const fetchCity = async () => {
  try {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        async (position) => {
          // 成功获取经纬度
          const { latitude, longitude } = position.coords
          currentCoords.value = `${longitude.toFixed(6)},${latitude.toFixed(6)}`
          
          // 获取城市名称用于 UI 显示
          const { city } = await getUserCity()
          currentLocation.value = city || '定位中'
          
          // 携带坐标刷新数据
          loadData()
        },
        async (error) => {
          console.warn('Geolocation failed, falling back to IP location', error)
          // 定位失败，使用 IP 城市作为兜底
          const { city } = await getUserCity()
          currentLocation.value = city || '上海'
          // 即使只有城市名，后端现在也能通过地理编码计算距离
          loadData()
        },
        { timeout: 5000 }
      )
    } else {
      // 浏览器不支持定位
      const { city } = await getUserCity()
      currentLocation.value = city || '上海'
      loadData()
    }
  } catch {
    currentLocation.value = '上海'
    loadData()
  }
}

const detectLocation = async () => {
  ElMessage.info('正在刷新位置...')
  await fetchCity()
  ElMessage.success(`当前定位：${currentLocation.value}`)
}

const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadData()
  document.querySelector('.results-section .el-scrollbar__wrap')?.scrollTo({ top: 0 })
}

onMounted(() => {
  if (route.query.keyword) {
    query.value = route.query.keyword as string
  }
  // 由 fetchCity 负责触发首次数据加载
  fetchCity()
})

const applyFilters = handleSearch
const toggleType = (t: string) => {
  if (selectedType.value === t) {
    selectedType.value = null
  } else {
    selectedType.value = t
  }
  applyFilters()
}

const goToDetail = (id: string) => {
  router.push(`/scenic/${id}`)
}
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
  background-color: #f6f9fc;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.main-content {
  padding: 24px 0;
  display: flex;
  justify-content: center;
}

.scenic-container {
  width: 100%;
  max-width: 1200px;
  padding: 0 20px;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px); /* 减去 Header 高度 */
}

/* Top Panel */
.top-panel {
  background: #ffffff;
  border-radius: 16px;
  padding: 16px 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.03);
  margin-bottom: 24px;
}

.panel-content {
  display: flex;
  gap: 32px;
  align-items: flex-start;
}

.search-section {
  flex-shrink: 0;
  width: 260px;
  padding-top: 4px; /* 微调对齐 */
}

.search-wrapper {
  display: flex;
  align-items: center;
  background: #f7f9fc;
  border-radius: 12px;
  padding: 4px 4px 4px 12px;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.search-wrapper:focus-within {
  background: #ffffff;
  border-color: #e4e7ed;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.location-selector {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #374151;
  font-weight: 600;
  font-size: 14px;
  padding-right: 10px;
  user-select: none;
  white-space: nowrap;
}

.location-icon { font-size: 16px; color: #3b82f6; }
.arrow-icon { font-size: 12px; color: #9ca3af; margin-left: 2px; }

.divider {
  width: 1px;
  height: 14px;
  background: #e5e7eb;
  margin-left: 10px;
}

.custom-input {
  flex: 1;
  min-width: 0;
}

.custom-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background: transparent;
  padding: 0 8px;
}

.custom-input :deep(.el-input__inner) {
  font-size: 14px;
  height: 32px;
  color: #374151;
}

.search-btn {
  height: 32px;
  width: 32px;
  padding: 0;
  border-radius: 8px;
  font-size: 14px;
  background: #3b82f6;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  transition: all 0.2s;
  flex-shrink: 0;
}

.search-btn:hover {
  background: #2563eb;
  transform: scale(1.05);
}

.search-btn:active {
  transform: scale(0.95);
}

/* Filters */
.filter-section {
  flex: 1;
  min-width: 0;
  padding-left: 32px;
  border-left: 1px solid #f0f2f5;
}

.results-section {
  flex: 1;
  min-height: 0;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.label {
  width: 32px;
  font-size: 13px;
  color: #9ca3af;
  font-weight: 500;
  flex-shrink: 0;
  text-align: right;
}

.options {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  flex: 1;
}

.chip {
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  background: transparent;
  transition: all 0.2s;
  user-select: none;
}

.chip:hover {
  color: #3b82f6;
  background: rgba(59, 130, 246, 0.05);
}

.chip.active {
  color: #3b82f6;
  background: rgba(59, 130, 246, 0.1);
  font-weight: 600;
}

.filter-extras {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f3f4f6;
}

.custom-checkbox {
  margin-right: 12px !important;
  border-radius: 8px !important;
  border-color: #e5e7eb !important;
  background: #fff;
}

.custom-checkbox.is-checked {
  border-color: #3b82f6 !important;
  background-color: #eff6ff !important;
}

.results-content {
  padding-bottom: 20px;
}

/* Cards */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); /* Responsive grid */
  gap: 24px;
  /* padding-bottom: 40px;  Removed */
}

.scenic-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.02);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
  cursor: pointer;
  border: 1px solid rgba(0,0,0,0.04);
}

.scenic-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px -4px rgba(0, 0, 0, 0.1);
}

.card-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.scenic-card:hover .card-image img {
  transform: scale(1.08);
}

.card-badges {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  gap: 8px;
  z-index: 2;
}

.badge {
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
  backdrop-filter: blur(4px);
}

.badge-5a {
  background: linear-gradient(135deg, #fbbf24 0%, #d97706 100%);
}

.badge-booking {
  background: linear-gradient(135deg, #34d399 0%, #059669 100%);
}

.image-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: linear-gradient(to top, rgba(0,0,0,0.3), transparent);
  pointer-events: none;
}

.card-content {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
  color: #111827;
  margin: 0;
  line-height: 1.4;
  flex: 1;
}

.card-rating {
  text-align: right;
  flex-shrink: 0;
  margin-left: 12px;
}

.score {
  display: block;
  font-size: 18px;
  font-weight: 800;
  color: #3b82f6;
  line-height: 1;
}

.score-text {
  font-size: 11px;
  color: #6b7280;
}

.card-meta {
  margin-bottom: 16px;
  flex: 1;
}

.meta-item {
  display: block;
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 8px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  background: #f3f4f6;
  color: #4b5563;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16px;
  border-top: 1px solid #f3f4f6;
}

.price-info {
  display: flex;
  align-items: baseline;
}

.currency {
  font-size: 14px;
  color: #ef4444;
  font-weight: 600;
}

.amount {
  font-size: 22px;
  color: #ef4444;
  font-weight: 800;
  margin: 0 2px;
}

.unit {
  font-size: 12px;
  color: #9ca3af;
}

.free-badge {
  font-size: 18px;
  font-weight: 700;
  color: #10b981;
}

.book-btn {
  padding: 8px 20px;
  height: 36px;
  font-size: 13px;
  font-weight: 600;
  background: #3b82f6;
  border-color: #3b82f6;
  color: #fff;
  transition: all 0.2s;
}

.book-btn:hover {
  background: #2563eb;
  border-color: #2563eb;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* Transitions */
.list-move,
.list-enter-active,
.list-leave-active {
  transition: all 0.5s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

.list-leave-active {
  position: absolute;
}

@media (max-width: 768px) {
  .scenic-container {
    padding: 0 10px;
  }
  
  .top-panel {
    padding: 16px;
    border-radius: 16px;
  }
  
  .search-wrapper {
    flex-direction: column;
    padding: 16px;
    border-radius: 16px;
    height: auto;
    align-items: stretch;
  }
  
  .location-selector {
    padding-right: 0;
    margin-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
    padding-bottom: 12px;
  }
  
  .divider { display: none; }
  
  .custom-input :deep(.el-input__inner) {
    height: 40px;
  }
  
  .search-btn {
    width: 100%;
    margin-top: 12px;
    height: 40px;
  }
  
  .filter-row {
    flex-direction: column;
    gap: 8px;
    padding: 8px 0;
  }
  
  .label {
    width: 100%;
    line-height: 20px;
    margin-bottom: 4px;
  }
  
  .filter-extras :deep(.el-checkbox-group) {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
  
  .filter-extras .custom-checkbox {
    margin-right: 0 !important;
    width: 100%;
  }
  
  .card-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .card-image {
    height: 200px;
  }
}
</style>
