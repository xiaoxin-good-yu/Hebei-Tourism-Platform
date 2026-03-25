<template>
  <div class="common-layout">
    <HeaderBar class="fixed-header" />
    
    <!-- 顶部装饰背景 -->
    <div class="page-header-bg">
      <div class="header-overlay"></div>
      <div class="header-content">
        <h1 class="page-title">探索精彩世界</h1>
        <p class="page-subtitle">发现身边的美景，享受惬意时光</p>
      </div>
    </div>

    <div class="main-container">
      <!-- 悬浮搜索筛选面板 -->
      <div class="filter-panel">
        <!-- 搜索栏 -->
        <div class="search-row">
          <div class="location-trigger" @click="detectLocation">
            <el-icon class="loc-icon"><Location /></el-icon>
            <span class="loc-text">{{ currentLocation }}</span>
            <el-icon class="arrow-icon"><ArrowDown /></el-icon>
          </div>
          <div class="divider"></div>
          <div class="search-input-wrapper">
            <el-icon class="search-prefix"><Search /></el-icon>
            <input 
              v-model="query" 
              placeholder="搜索景点名称、城市..." 
              class="search-input"
              @keyup.enter="applyFilters"
            />
          </div>
          <button class="search-button" @click="applyFilters">搜索</button>
        </div>

        <!-- 筛选条件 -->
        <div class="filter-options">
          <div class="filter-group">
            <span class="filter-label">距离：</span>
            <div class="filter-chips">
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
          <div class="filter-group">
            <span class="filter-label">主题：</span>
            <div class="filter-chips">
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
          <div class="filter-group">
            <span class="filter-label">排序：</span>
            <div class="filter-chips">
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

      <!-- 结果列表 -->
      <div class="results-container" v-infinite-scroll="loadMore" :infinite-scroll-disabled="disabled" :infinite-scroll-distance="50">
        <transition-group name="list" tag="div" class="card-grid">
          <div v-for="item in data" :key="item.id" class="scenic-card" @click="goToDetail(item.id)">
            <div class="card-cover">
              <img :src="item.image || defaultImage" alt="scenic" loading="lazy" />
              <div class="card-overlay">
                <div class="overlay-tags">
                  <span v-if="item.is5A" class="tag-5a">5A景区</span>
                  <span v-if="item.distance" class="tag-distance">距您 {{ item.distance }}km</span>
                </div>
              </div>
              <div class="like-btn" @click="(e) => toggleCollect(e, item)" :class="{ active: item.isCollected }">
                <el-icon v-if="item.isCollected"><StarFilled /></el-icon>
                <el-icon v-else><Star /></el-icon>
              </div>
            </div>
            
            <div class="card-body">
              <div class="card-main">
                <h3 class="card-title">{{ item.name }}</h3>
                <div class="card-rating-row">
                  <el-rate
                    v-model="item.rating"
                    disabled
                    show-score
                    text-color="#ff9900"
                    score-template="{value}分"
                    size="small"
                  />
                  <span class="comment-count">999+点评</span>
                </div>
              </div>
              
              <div class="card-location">
                <el-icon><LocationInformation /></el-icon>
                {{ item.location }}
              </div>

              <div class="card-tags">
                <span v-for="t in item.types.slice(0, 3)" :key="t" class="feature-tag">{{ t }}</span>
              </div>

              <div class="card-bottom">
                <div class="price-box">
                  <template v-if="!item.free">
                    <span class="currency">¥</span>
                    <span class="amount">{{ item.price }}</span>
                    <span class="unit">起</span>
                  </template>
                  <span v-else class="free-text">免费预约</span>
                </div>
                <button class="action-btn">立即预订</button>
              </div>
            </div>
          </div>
        </transition-group>
        
        <div v-if="loading" class="loading-status">加载中...</div>
        <div v-if="noMore && data.length > 0" class="no-more-status">没有更多了</div>
        
        <div v-if="data.length === 0 && !loading" class="empty-state">
          <img src="@/assets/images/login.jpg" class="empty-img" alt="empty" />
          <p>暂无符合条件的景点，换个关键词试试吧~</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Location, Search, ArrowDown, Star, StarFilled, LocationInformation } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getUserCity } from '@/api/user'
import { getViewList, collectView, checkCollection, type ViewCollectDTO } from '@/api/view'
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
  isCollected: boolean
}

const query = ref('')
const currentLocation = ref('定位中')
const currentCoords = ref('') // 存储经纬度坐标 "经度,纬度"
const distanceOptions = ['不限', '5km', '10km', '20km', '50km', '100km', '200km', '500km']
const selectedDistance = ref('不限')
const typeOptions = [
  '公园乐园', '动植物园', '风景名胜', '海滩', '滑雪场', '展览馆'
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
  '公园乐园': 1,
  '动植物园': 2,
  '风景名胜': 3,
  '海滩': 4,
  '滑雪场': 5,
  '展览馆': 6
}

const data = ref<Scenic[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const noMore = computed(() => {
  return total.value > 0 && data.value.length >= total.value
})
const disabled = computed(() => loading.value || noMore.value)

/**
 * 加载景点数据
 * 后端采用了双重保障策略计算距离：
 * 1. 优先使用高德驾车路径规划接口（准确，考虑路况）
 * 2. 若接口调用失败或无结果，降级使用 Haversine 公式计算直线距离（兜底，保证有数据）
 */
let currentSearchId = 0;

const loadData = async (isLoadMore = false) => {
  if (isLoadMore && loading.value) return
  
  const searchId = ++currentSearchId;
  loading.value = true
  try {
    const keyword = query.value || ''
    
    // 构造位置参数：优先使用精确坐标，如果坐标为空且定位已完成，则尝试使用城市名
    // 后端已支持自动将城市名转换为坐标进行计算
    const locationParam = currentCoords.value || (currentLocation.value === '定位中' ? '' : currentLocation.value)
    
    // 参数映射
    const categoryParam = selectedType.value ? typeMap[selectedType.value] : undefined
    const distanceTypeParam = distanceMap[selectedDistance.value] || 1 // 默认为1(不限)
    const sortTypeParam = sortMap[selectedRanking.value] || 1 // 默认为1(综合排序)

    const res = await getViewList(keyword, currentPage.value, locationParam, categoryParam, distanceTypeParam, sortTypeParam)
    
    if (searchId !== currentSearchId) return;

    if (res.code === 200) {
      const records = res.data?.list || []
      
      // 注意：此处 total 暂时硬编码为 1000 以支持无限滚动体验，后续可对接真实 total
      // total.value = 1000
      // 修正为真实 total 或保持 mock
      // 这里先假设 res.data.total 存在
      const realTotal = res.data?.total || 1000
      total.value = realTotal
      
      const newItems = records.map((item: ViewListVO) => {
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
          image: item.url || defaultImage,
          isCollected: false
        }
      })

      // 获取收藏状态
      const viewIds = newItems.map(item => item.id)
      if (viewIds.length > 0) {
        try {
          const collectedRes = await checkCollection(viewIds)
          if (collectedRes.code === 200 && collectedRes.data) {
            const collectedSet = new Set(collectedRes.data)
            newItems.forEach(item => {
              item.isCollected = collectedSet.has(item.id)
            })
          }
        } catch (err) {
          console.error('Failed to check collection status', err)
        }
      }

      if (isLoadMore) {
        data.value.push(...newItems)
      } else {
        data.value = newItems
      }
    }
  } catch (error) {
    if (searchId !== currentSearchId) return;
    console.error('Failed to load scenic spots', error)
    ElMessage.error('获取景点列表失败')
  } finally {
    if (searchId === currentSearchId) {
      loading.value = false
    }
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
          loadData(false)
        },
        async (error) => {
          console.warn('Geolocation failed, falling back to IP location', error)
          // 定位失败，使用 IP 城市作为兜底
          const { city } = await getUserCity()
          currentLocation.value = city || '上海'
          // 即使只有城市名，后端现在也能通过地理编码计算距离
          loadData(false)
        },
        { timeout: 5000 }
      )
    } else {
      // 浏览器不支持定位
      const { city } = await getUserCity()
      currentLocation.value = city || '上海'
      loadData(false)
    }
  } catch {
    currentLocation.value = '上海'
    loadData(false)
  }
}

const detectLocation = async () => {
  ElMessage.info('正在刷新位置...')
  await fetchCity()
  ElMessage.success(`当前定位：${currentLocation.value}`)
}

const loadMore = () => {
  if (disabled.value) return
  currentPage.value += 1
  loadData(true)
}

const handleSearch = () => {
  currentPage.value = 1
  loadData(false)
}

const handlePageChange = (page: number) => {
  // Deprecated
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

const toggleCollect = async (e: Event, item: Scenic) => {
  e.stopPropagation()
  try {
    const dto: ViewCollectDTO = {
      viewId: item.id,
      isCollect: !item.isCollected
    }
    const res = await collectView(dto)
    if (res.code === 200) {
      item.isCollected = !item.isCollected
      ElMessage.success(item.isCollected ? '收藏成功' : '已取消收藏')
    }
  } catch (err) {
    console.error('Collect failed', err)
    ElMessage.error('操作失败')
  }
}

const goToDetail = (id: string) => {
  router.push(`/scenic/${id}`)
}
</script>

<style scoped>
/* 全局重置与基础样式 */
.common-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
  display: flex;
  flex-direction: column;
}

.fixed-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

/* 顶部背景区 */
.page-header-bg {
  position: relative;
  height: 280px;
  background-image: url('https://images.unsplash.com/photo-1493246507139-91e8fad9978e?q=80&w=2070&auto=format&fit=crop');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.header-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.15); /* 降低遮罩浓度 */
  /* 移除模糊效果，保持图片清晰 */
}

.header-content {
  text-align: center;
  z-index: 1;
  transform: translateY(-20px);
  color: white;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.page-title {
  font-size: 42px;
  font-weight: 800;
  color: white;
  margin-bottom: 12px;
  letter-spacing: 1px;
}

.page-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.95);
  font-weight: 500;
  letter-spacing: 0.5px;
}

/* 主容器 */
.main-container {
  max-width: 1200px;
  width: 100%;
  margin: -36px auto 40px; /* 向上重叠背景 */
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
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f1f5f9;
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

.loc-icon { font-size: 18px; color: #3b82f6; }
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
  border-color: #3b82f6;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.search-button {
  height: 48px;
  padding: 0 32px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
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
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

.search-button:active {
  transform: translateY(1px);
}

.filter-options {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-group {
  display: flex;
  align-items: flex-start;
}

.filter-label {
  width: 60px;
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
  padding-top: 6px;
  flex-shrink: 0;
}

.filter-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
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
  background: #eff6ff;
  color: #3b82f6;
  font-weight: 600;
  box-shadow: 0 0 0 1px #3b82f6;
}

/* 结果列表容器 */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

/* 卡片样式 */
.scenic-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
}

.scenic-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
}

.card-cover {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.scenic-card:hover .card-cover img {
  transform: scale(1.1);
}

.card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,0.2) 0%, transparent 40%, rgba(0,0,0,0.6) 100%);
  pointer-events: none;
}

.overlay-tags {
  position: absolute;
  bottom: 12px;
  left: 12px;
  display: flex;
  gap: 8px;
}

.tag-5a {
  background: rgba(251, 191, 36, 0.9);
  color: #78350f;
  font-size: 11px;
  font-weight: 800;
  padding: 4px 8px;
  border-radius: 4px;
  backdrop-filter: blur(4px);
}

.tag-distance {
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  font-size: 11px;
  padding: 4px 8px;
  border-radius: 4px;
  backdrop-filter: blur(4px);
}

.like-btn {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #94a3b8;
  transition: all 0.2s;
  cursor: pointer;
}

.like-btn:hover {
  background: #fff;
  color: #ef4444;
  transform: scale(1.1);
}

.like-btn.active {
  color: #e6a23c;
  background: #fff;
}

.card-body {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-main {
  margin-bottom: 8px;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 6px 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-rating-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-count {
  font-size: 12px;
  color: #94a3b8;
}

.card-location {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #64748b;
  margin-bottom: 12px;
}

.card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 16px;
}

.feature-tag {
  font-size: 11px;
  color: #0ea5e9;
  background: #e0f2fe;
  padding: 2px 8px;
  border-radius: 4px;
}

.card-bottom {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.price-box {
  display: flex;
  align-items: baseline;
}

.currency {
  font-size: 14px;
  color: #f43f5e;
  font-weight: 600;
}

.amount {
  font-size: 24px;
  color: #f43f5e;
  font-weight: 800;
  margin: 0 2px;
  font-family: 'DIN Alternate', sans-serif;
}

.unit {
  font-size: 12px;
  color: #94a3b8;
}

.free-text {
  color: #10b981;
  font-weight: 700;
  font-size: 16px;
}

.action-btn {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}

.action-btn:hover {
  background: #2563eb;
}

.pagination-area {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 0;
  color: #94a3b8;
}

.empty-img {
  width: 200px;
  height: auto;
  margin-bottom: 20px;
  opacity: 0.8;
}

/* 响应式 */
@media (max-width: 768px) {
  .page-header-bg {
    height: 200px;
  }
  
  .page-title { font-size: 28px; }
  
  .main-container {
    padding: 0 12px;
    margin-top: -40px;
  }
  
  .filter-panel {
    padding: 16px;
    border-radius: 16px;
  }
  
  .search-row {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .location-trigger {
    justify-content: space-between;
    background: #f8fafc;
  }
  
  .divider { display: none; }
  
  .search-input { height: 40px; }
  .search-button { height: 40px; width: 100%; }
  
  .filter-group {
    flex-direction: column;
    gap: 8px;
  }
  
  .filter-label { width: auto; }
  
  .card-grid {
    grid-template-columns: 1fr;
  }
}

.loading-status,
.no-more-status {
  text-align: center;
  padding: 16px;
  color: #909399;
  font-size: 14px;
}
</style>
