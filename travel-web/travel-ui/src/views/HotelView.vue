<template>
  <div class="common-layout">
    <el-container class="page-container" direction="vertical">
      <HeaderBar />
      
      <el-main class="main-content-wrapper">
        <div class="hotel-page-container">
          <!-- 顶部搜索栏 - 悬浮胶囊样式 -->
          <div class="hero-header">
             <div class="hero-bg"></div>
             <div class="hero-content">
                <h1 class="page-title">探索理想下榻之处</h1>
                <p class="page-subtitle">为您精选高品质酒店，享受舒适旅程</p>
             </div>
          </div>
          
          <div class="search-section-wrapper">
             <div class="search-box">
            <el-popover
                placement="bottom-start"
                :width="popoverWidth"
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
                  <el-input v-model="searchForm.keyword" class="transparent-input" placeholder="位置 / 品牌 / 酒店" @keyup.enter="searchHotels" />
                </div>
              </div>

              <el-button type="primary" class="search-btn" round @click="searchHotels">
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

              <!-- 统一的筛选大卡片 -->
              <div class="filters-container-card">
                <!-- 价格筛选 -->
                <div class="filter-group">
                  <div class="group-title">价格范围</div>
                  <div class="price-slider">
                    <el-slider v-model="priceRange" range :max="3000" :step="100" />
                    <div class="price-range-text">¥{{ priceRange[0] }} - ¥{{ priceRange[1] }}+</div>
                  </div>
                </div>

                <!-- 热门筛选 (已移除) -->

                <!-- 住宿类型 -->
                <div class="filter-group">
                  <div class="group-title">住宿类型</div>
                  <div class="checkbox-grid">
                    <el-checkbox-group v-model="typeFilters">
                      <el-checkbox label="豪华酒店" class="custom-checkbox" />
                      <el-checkbox label="宾馆酒店" class="custom-checkbox" />
                      <el-checkbox label="五星级宾馆" class="custom-checkbox" />
                      <el-checkbox label="四星级宾馆" class="custom-checkbox" />
                      <el-checkbox label="三星级宾馆" class="custom-checkbox" />
                      <el-checkbox label="经济型连锁酒店" class="custom-checkbox" />
                      <el-checkbox label="旅馆招待所" class="custom-checkbox" />
                      <el-checkbox label="青年旅舍" class="custom-checkbox" />
                    </el-checkbox-group>
                  </div>
                </div>
                
                 <!-- 品牌 -->
                 <div class="filter-group">
                  <div class="group-title">品牌连锁</div>
                  <div class="checkbox-grid">
                    <el-checkbox-group v-model="brandFilters">
                      <el-checkbox label="汉庭" class="custom-checkbox" />
                      <el-checkbox label="如家" class="custom-checkbox" />
                      <el-checkbox label="维也纳" class="custom-checkbox" />
                      <el-checkbox label="全季" class="custom-checkbox" />
                      <el-checkbox label="格林豪泰" class="custom-checkbox" />
                      <el-checkbox label="七天连锁" class="custom-checkbox" />
                    </el-checkbox-group>
                  </div>
                </div>
              </div>
            </aside>

            <!-- 右侧酒店列表 -->
            <main class="hotel-list-section">
              <!-- 顶部工具条 -->
              <div class="list-toolbar">
                <div class="result-count">
                  共找到 <span>{{ totalHotels }}</span> 家好评酒店
                </div>
                <div class="sort-tabs">
                  <span class="sort-item" :class="{ active: sortType === 0 }" @click="sortType = 0">推荐排序</span>
                  <span class="sort-item" :class="{ active: sortType === 1 }" @click="sortType = 1">评分最高</span>
                  <span class="sort-item" :class="{ active: sortType === 2 }" @click="sortType = 2">价格最低</span>
                  <span class="sort-item" :class="{ active: sortType === 3 }" @click="sortType = 3">距离最近</span>
                </div>
              </div>

              <!-- 酒店列表 -->
              <div class="hotel-list" v-infinite-scroll="loadMore" :infinite-scroll-disabled="disabled" :infinite-scroll-distance="50">
                <div class="hotel-card" v-for="hotel in hotels" :key="hotel.hotelId || hotel.id || Math.random()">
                  <div class="card-left">
                    <img :src="hotel.imageUrl" :alt="hotel.hotelName" class="hotel-img" />
                    <div class="favorite-btn" @click.stop="toggleCollection(hotel)" :class="{ active: hotel.isCollected }">
                      <el-icon v-if="hotel.isCollected"><StarFilled /></el-icon>
                      <el-icon v-else><Star /></el-icon>
                    </div>
                  </div>
                  
                  <div class="card-middle">
                    <div class="hotel-header">
                      <h3 class="hotel-name">{{ hotel.hotelName }}</h3>
                      <div class="hotel-badges">
                        <span class="badge diamond" v-if="hotel.typecode && hotel.typecode.includes('豪华')">
                          <el-icon><Trophy /></el-icon> {{ hotel.typecode }}
                        </span>
                        <span class="badge" v-else>{{ hotel.typecode }}</span>
                      </div>
                    </div>

                    <div class="hotel-rating-row">
                      <div class="score-badge">{{ hotel.rating }}</div>
                      <div class="rating-info">
                        <span class="rating-text">超棒</span>
                        <!-- <span class="review-count">{{ hotel.reviews }}条点评</span> -->
                      </div>
                    </div>

                    <div class="hotel-location">
                      <el-icon><MapLocation /></el-icon>
                      {{ hotel.cityName }} · {{ hotel.adName }} · {{ hotel.address }}
                      <span class="map-link" @click.stop="openMap(hotel)">查看地图</span>
                    </div>

                    <div class="hotel-tags">
                      <!-- Use characteristic as tag or brand -->
                      <!-- <span class="tag" v-for="tag in hotel.tags" :key="tag">{{ tag }}</span> -->
                    </div>
                  </div>

                  <div class="card-right">
                    <div class="price-section">
                      <!-- <div class="original-price" v-if="hotel.originalPrice > hotel.price">¥{{ hotel.originalPrice }}</div> -->
                      <div class="current-price">
                        <span class="symbol">¥</span>
                        <span class="num">{{ hotel.cost }}</span>
                        <span class="unit">起</span>
                      </div>
                      <div class="tax-info">已含税费</div>
                    </div>
                    <div class="action-section">
                      <el-button type="primary" class="book-btn" round @click="navigateToDetail(hotel)">查看详情</el-button>
                    </div>
                  </div>
                </div>
                
                <div v-if="loading" class="loading-status">加载中...</div>
                <div v-if="isError" class="error-status" @click="loadMore">加载失败，点击重试</div>
                <div v-if="noMore && hotels.length > 0" class="no-more-status">没有更多了</div>
                <el-empty v-if="!loading && !isError && hotels.length === 0" description="暂无符合条件的酒店" />
              </div>
            </main>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Search, MapLocation, User, Calendar, Star, StarFilled, Trophy, Position, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getUserCity } from '@/api/user'
import { fetchHotelList, type HotelVO, collectHotel, checkCollection, type HotelCollectDTO } from '@/api/hotel'
import { HEBEI_CITIES, type City } from '@/constants/cities'

const route = useRoute()
const router = useRouter()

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

// Search Form
const searchForm = ref({
  city: '定位中',
  dates: '',
  people: '2成人',
  keyword: ''
})

// Query Parameters State
const pageNum = ref(1)
const currentLocation = ref('')
const selectedAdCode = ref('') // Stores the adCode of the selected city/district

// Filter States
const hotFilters = ref<string[]>([])
const typeFilters = ref<string[]>([])
const brandFilters = ref<string[]>([])
const priceRange = ref([0, 3000])
const sortType = ref(0) // 0: Recommend, 1: Rating, 2: Price Low, 3: Distance

// Mappings (Mock IDs for backend)
const CHARACTERISTIC_MAP: Record<string, number> = {
  '免费取消': 1, '立即确认': 2, '含早餐': 3, '免费停车': 4, '游泳池': 5, '健身房': 6
}
const BRAND_MAP: Record<string, number> = {
  '汉庭': 1, '如家': 2, '维也纳': 3, '全季': 4, '格林豪泰': 5, '七天连锁': 6
}
const TYPE_CODE_MAP: Record<string, string> = {
  '豪华酒店': '100101',
  '宾馆酒店': '100100',
  '五星级宾馆': '100102',
  '四星级宾馆': '100103',
  '三星级宾馆': '100104',
  '经济型连锁酒店': '100105',
  '旅馆招待所': '100200',
  '青年旅舍': '100201'
}

// Data
const hotels = ref<HotelVO[]>([])
const totalHotels = ref(0)
const loading = ref(false)
const isError = ref(false)

const noMore = computed(() => {
  // 如果 totalHotels 为 0 且列表为空，也认为没有更多，防止无限触发
  if (totalHotels.value === 0 && hotels.value.length === 0) return true
  return totalHotels.value > 0 && hotels.value.length >= totalHotels.value
})
const disabled = computed(() => loading.value || noMore.value || isError.value)

// ... Date Logic (Keep existing code) ...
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
  searchHotels() // Refresh on date change
}

// Sync to searchForm
watch(dateRange, () => {
  searchForm.value.dates = `${formattedStartDate.value} - ${formattedEndDate.value}`
}, { immediate: true })

const locationCity = ref('上海') 
const locationAdCode = ref('') // AdCode from IP location
const activeCity = ref<City | null>(null)

// City Selection Logic
const fetchCity = async () => {
  try {
    const res = await getUserCity()
    locationCity.value = res.city || '上海'
    locationAdCode.value = res.adcode || ''
    
    // Initial load: Only set to location if searchForm.city is default "定位中"
    // AND if there are no query params (user didn't navigate back with preserved state)
    if (searchForm.value.city === '定位中' && !route.query.city) {
      searchForm.value.city = locationCity.value
      selectedAdCode.value = locationAdCode.value
      // Force update URL but do not trigger navigation/reload
      const newQuery = {
        ...route.query,
        city: searchForm.value.city,
        adCode: selectedAdCode.value
      }
      router.replace({ query: newQuery })
      
      // Explicitly trigger loadHotels with the new adCode
      loadHotels(false)
    }
  } catch {
    if (searchForm.value.city === '定位中') {
       locationCity.value = '上海'
       searchForm.value.city = '上海'
       selectedAdCode.value = '310100' // Default AdCode for Shanghai
       loadHotels(false)
    }
  }
}

const handleCityClick = (city: City) => {
  activeCity.value = city
}

const selectCity = (name: string, adcode: string) => {
  searchForm.value.city = name
  selectedAdCode.value = adcode
  activeCity.value = null // Close dropdown logic (if implemented)
  document.body.click() // Close popover hack
  searchHotels()
}

const useCurrentLocation = () => {
  searchForm.value.city = locationCity.value
  selectedAdCode.value = locationAdCode.value
  document.body.click()
  searchHotels()
}

// Geolocation
const getGeoLocation = () => {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (position) => {
        currentLocation.value = `${position.coords.latitude},${position.coords.longitude}`
      },
      (error) => {
        console.warn('Geolocation failed', error)
        // Fallback or empty
      }
    )
  }
}

// Sync state to URL
const updateUrlState = () => {
  router.replace({
    query: {
      ...route.query,
      city: searchForm.value.city,
      adCode: selectedAdCode.value,
      keyword: searchForm.value.keyword,
      dates: searchForm.value.dates,
      people: searchForm.value.people
    }
  })
}

const toggleCollection = async (hotel: HotelVO) => {
  const id = hotel.hotelId || String(hotel.id)
  if (!id) return
  try {
    await collectHotel({ 
      hotelId: id, 
      isCollect: !hotel.isCollected 
    })
    hotel.isCollected = !hotel.isCollected
    ElMessage.success(hotel.isCollected ? '收藏成功' : '已取消收藏')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

// Main Search Function
const loadHotels = async (isLoadMore = false) => {
  if (loading.value) return
  loading.value = true
  isError.value = false
  try {
    // Parse inputs
    const people = parseInt(searchForm.value.people) || 2
    
    // Get single characteristic/brand (first selected)
    // const firstHotFilter = hotFilters.value[0]
    // const characteristic = firstHotFilter ? CHARACTERISTIC_MAP[firstHotFilter] : undefined
    const characteristic = undefined;
    // Map selected brands to IDs (Array for List<Integer>)
    const brand = brandFilters.value.length > 0 
      ? brandFilters.value.map(name => BRAND_MAP[name]).filter((id): id is number => !!id)
      : undefined

    // Map selected type names to type codes (Array for List<String>)
    const typeCode = typeFilters.value.length > 0 
      ? typeFilters.value.map(name => TYPE_CODE_MAP[name]).filter((code): code is string => !!code)
      : undefined

    const res = await fetchHotelList({
      adCode: selectedAdCode.value || '130100', // Default to Shijiazhuang if empty
      pageNum: pageNum.value,
      currentLocation: currentLocation.value,
      startHousingTime: dateRange.value?.[0] ? new Date(dateRange.value[0]).toISOString().split('T')[0] : undefined,
      endHousingTime: dateRange.value?.[1] ? new Date(dateRange.value[1]).toISOString().split('T')[0] : undefined,
      peopleNum: people,
      name: searchForm.value.keyword,
      minPrice: priceRange.value[0],
      maxPrice: priceRange.value[1],
      characteristic,
      typeCodeList: typeCode, // 参数名修改为 typeCodeList 以匹配后端 @RequestParam List<String> typeCodeList
      brandList: brand,
      sortType: sortType.value
    })
    
    if (res.code === 200 && res.data) {
      // Handle the nested structure from backend: data.data.list
      const resultData = res.data as any
      let newHotels: HotelVO[] = []
      let total = 0

      if (resultData.list) {
        newHotels = resultData.list
        total = resultData.total
      } else {
        // Fallback if structure matches interface
        newHotels = res.data.list || []
        total = res.data.total || 0
      }

      if (isLoadMore) {
        hotels.value.push(...newHotels)
      } else {
        hotels.value = newHotels
      }
      totalHotels.value = total

      // Check collection status
      const currentList = newHotels
      const ids = currentList.map(h => h.hotelId || String(h.id)).filter(id => !!id)
      
      if (ids.length > 0) {
        try {
          const collectRes = await checkCollection(ids)
          if (collectRes.code === 200 && collectRes.data) {
             const collectedSet = new Set(collectRes.data)
             currentList.forEach(h => {
                const id = h.hotelId || String(h.id)
                h.isCollected = collectedSet.has(id)
             })
          }
        } catch (e) {
           console.error('Check collection failed', e)
        }
      }
    } else {
      // 接口返回非200，视为错误
      isError.value = true
      // ElMessage.error(res.msg || '获取酒店列表失败')
    }
  } catch (e) {
    console.error(e)
    isError.value = true
  } finally {
    loading.value = false
  }
}

const searchHotels = () => {
  updateUrlState() // Persist state to URL
  pageNum.value = 1
  isError.value = false // 手动搜索重置错误
  // 如果是筛选条件变化，可以清空列表，也可以不清空（覆盖）
  // hotels.value = [] 
  loadHotels(false)
}

const loadMore = () => {
  if (noMore.value || loading.value) return
  pageNum.value += 1
  loadHotels(true)
}

const handlePageChange = (val: number) => {
  // Deprecated for infinite scroll, but keeping function signature if needed
}

const navigateToDetail = (hotel: HotelVO) => {
  const id = hotel.hotelId || hotel.id
  console.log('Navigating to detail for hotel:', id, hotel)
  if (id) {
    router.push({ 
        name: 'hotel-detail', 
        params: { id },
        query: {
            city: searchForm.value.city,
            adCode: selectedAdCode.value,
            keyword: searchForm.value.keyword,
            // Pass raw dates for better parsing
            startDate: dateRange.value?.[0] ? new Date(dateRange.value[0]).toISOString().split('T')[0] : undefined,
            endDate: dateRange.value?.[1] ? new Date(dateRange.value[1]).toISOString().split('T')[0] : undefined
        }
    })
  } else {
    console.warn('Hotel ID missing:', hotel)
    alert('无法跳转：该酒店数据缺失ID，请联系管理员。详情见控制台。')
  }
}

const openMap = (hotel: HotelVO) => {
  if (!hotel.location) {
    ElMessage.warning('该酒店暂无位置信息')
    return
  }
  const url = `https://uri.amap.com/marker?position=${hotel.location}&name=${encodeURIComponent(hotel.hotelName)}`
  window.open(url, '_blank')
}

// Watchers for filters
watch([priceRange, hotFilters, typeFilters, brandFilters, sortType], () => {
  pageNum.value = 1
  searchHotels()
})

onMounted(() => {
  // 1. Restore from query params if available
  let hasQuery = false
  if (route.query.city) {
      searchForm.value.city = route.query.city as string
      hasQuery = true
  }
  if (route.query.adCode) {
      selectedAdCode.value = route.query.adCode as string
      hasQuery = true
  }
  if (route.query.keyword) {
    searchForm.value.keyword = route.query.keyword as string
    hasQuery = true
  }
  if (route.query.people) {
    searchForm.value.people = route.query.people as string
    hasQuery = true
  }

  // 2. Fetch user location (Async)
  // This will trigger loadHotels internally if NO query params exist (see fetchCity logic)
  fetchCity()
  getGeoLocation()
  
  // 3. If we have query params (restored state), we must trigger search manually here
  // because fetchCity will skip triggering it in this case.
  if (hasQuery && !loading.value) {
     loadHotels(false)
  }
  
  // If NO query params, we do NOTHING here. We wait for fetchCity to complete and trigger the search.
  // This avoids using the default '130100' (Shijiazhuang) before the actual location (e.g. Zhangjiakou) is fetched.
})

// ... Mock Data Removed ...
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Helvetica Neue", Helvetica, Arial, sans-serif;
}

.page-container {
  min-height: 100vh;
}

.main-content-wrapper {
  padding: 0;
  display: flex;
  flex-direction: column;
  overflow: visible;
}

.hotel-page-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

/* Hero Header */
.hero-header {
  width: 100%;
  height: 280px;
  position: relative;
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  align-items: center;
}

.hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('https://images.unsplash.com/photo-1566073771259-6a8506099945?ixlib=rb-1.2.1&auto=format&fit=crop&w=1920&q=80');
  background-size: cover;
  background-position: center;
  filter: brightness(0.7);
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  color: #fff;
  margin-bottom: 40px;
}

.page-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: 1px;
  text-shadow: 0 2px 10px rgba(0,0,0,0.3);
}

.page-subtitle {
  font-size: 16px;
  font-weight: 400;
  opacity: 0.9;
  margin: 0;
  text-shadow: 0 1px 4px rgba(0,0,0,0.3);
}

/* Search Section Wrapper */
.search-section-wrapper {
  width: 100%;
  display: flex;
  justify-content: center;
  margin-top: -36px;
  z-index: 10;
  padding: 0 20px;
  flex-shrink: 0;
}

.search-box {
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid #ebeef5;
  border-radius: 16px;
  display: flex;
  align-items: center;
  padding: 12px 16px;
  box-shadow: 0 8px 30px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.search-box:hover {
  box-shadow: 0 12px 40px rgba(0,0,0,0.12);
  transform: translateY(-2px);
}

.search-field {
  padding: 4px 24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s;
  border-radius: 12px;
  position: relative;
}

.search-field:hover {
  background: #f5f7fa;
}

.label {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
  margin-bottom: 4px;
}

.value {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.icon {
  font-size: 18px;
  color: #3b82f6;
}

.tag {
  background: #e0f2fe;
  color: #0369a1;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  margin-left: 4px;
  font-weight: 500;
}

.divider {
  width: 1px;
  height: 32px;
  background: #ebeef5;
  margin: 0 4px;
}

.transparent-input {
  width: 160px;
}

.transparent-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background: transparent;
  padding: 0;
}

.transparent-input :deep(.el-input__inner) {
  font-weight: 600;
  color: #303133;
  font-size: 16px;
}

.search-btn {
  height: 56px;
  border-radius: 12px;
  padding: 0 40px;
  font-size: 18px;
  font-weight: 600;
  margin-left: 16px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
  letter-spacing: 1px;
}

.search-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.4);
}

/* Content Body */
.content-body {
  width: 1200px;
  margin-top: 24px;
  display: flex;
  gap: 32px;
  padding: 0 20px;
  padding-bottom: 40px;
  align-items: flex-start; /* Important for sticky sidebar */
}

/* Sidebar */
.filters-sidebar {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 20px;
}

.filters-sidebar::-webkit-scrollbar { width: 0; background: transparent; }
.filters-sidebar { scrollbar-width: none; }

.filters-container-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.04);
  display: flex;
  flex-direction: column;
  gap: 28px;
  border: 1px solid #f0f0f0;
  min-height: 700px;
}

.map-card {
  height: 160px;
  border-radius: 16px;
  overflow: hidden;
  position: relative;
  cursor: pointer;
  background-image: url('https://images.unsplash.com/photo-1524661135-423995f22d0b?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80');
  background-size: cover;
  background-position: center;
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  flex-shrink: 0;
  border: 2px solid #fff;
}

.map-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.12);
}

.map-content {
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom, rgba(0,0,0,0) 0%, rgba(0,0,0,0.6) 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  gap: 12px;
}

.map-icon {
  font-size: 24px;
  background: #fff;
  color: #3b82f6;
  padding: 12px;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.filter-group {
  background: transparent;
  padding: 0;
}

.filter-group:not(:last-child) {
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 24px;
}

.group-title {
  font-size: 16px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 16px;
}

/* Chip Style Checkboxes */
.checkbox-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.checkbox-grid :deep(.el-checkbox-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.custom-checkbox {
  margin-right: 0 !important;
  height: 32px;
  padding: 0 12px;
  border-radius: 6px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  transition: all 0.2s;
}

.custom-checkbox.is-checked {
  background: #eff6ff;
  border-color: #3b82f6;
}

.custom-checkbox :deep(.el-checkbox__label) {
  font-size: 13px;
  color: #4b5563;
  padding-left: 6px;
}

.custom-checkbox.is-checked :deep(.el-checkbox__label) {
  color: #3b82f6;
  font-weight: 500;
}

.price-slider {
  padding: 0 12px;
}

.price-range-text {
  text-align: right;
  font-size: 14px;
  color: #3b82f6;
  margin-top: 12px;
  font-weight: 600;
}

/* Hotel List Section */
.hotel-list-section {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.list-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: transparent;
  padding: 0 8px;
}

.result-count {
  font-size: 15px;
  color: #6b7280;
}

.result-count span {
  font-weight: 700;
  color: #111827;
  font-size: 18px;
}

.sort-tabs {
  display: flex;
  gap: 32px;
  background: #fff;
  padding: 8px 24px;
  border-radius: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

.sort-item {
  font-size: 14px;
  color: #6b7280;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
  padding: 4px 0;
}

.sort-item:hover {
  color: #3b82f6;
}

.sort-item.active {
  color: #3b82f6;
  font-weight: 600;
}

.hotel-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 4px 8px 24px;
  height: 850px;
  overflow-y: auto;
  overscroll-behavior: contain;
}

.hotel-list::-webkit-scrollbar { width: 6px; }
.hotel-list::-webkit-scrollbar-thumb { background: #d1d5db; border-radius: 3px; }
.hotel-list::-webkit-scrollbar-track { background: transparent; }

.hotel-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  gap: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  transition: all 0.3s ease;
  border: 1px solid #f3f4f6;
}

.hotel-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 32px rgba(0,0,0,0.08);
  border-color: #e5e7eb;
}

.card-left {
  position: relative;
  width: 280px;
  height: 200px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
}

.hotel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.hotel-card:hover .hotel-img {
  transform: scale(1.08);
}

.favorite-btn {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 36px;
  height: 36px;
  background: rgba(255,255,255,0.95);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #9ca3af;
  transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.favorite-btn:hover {
  color: #ef4444;
  transform: scale(1.1);
}

.favorite-btn.active {
  color: #F7BA2A;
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
  font-size: 22px;
  font-weight: 700;
  color: #111827;
  margin: 0;
  line-height: 1.3;
}

.hotel-badges {
  display: flex;
  gap: 8px;
}

.badge {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background: #f3f4f6;
  color: #6b7280;
  font-weight: 500;
}

.badge.diamond {
  background: linear-gradient(135deg, #1f2937 0%, #374151 100%);
  color: #fcd34d;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.1);
}

.hotel-rating-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.score-badge {
  background: #3b82f6;
  color: #fff;
  font-weight: 700;
  font-size: 16px;
  padding: 4px 10px;
  border-radius: 8px 8px 8px 2px;
  box-shadow: 0 4px 10px rgba(59, 130, 246, 0.25);
}

.rating-info {
  display: flex;
  flex-direction: column;
}

.rating-text {
  font-weight: 600;
  color: #3b82f6;
  font-size: 15px;
}

.hotel-location {
  font-size: 14px;
  color: #4b5563;
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 20px;
}

.map-link {
  color: #3b82f6;
  margin-left: 8px;
  cursor: pointer;
  font-weight: 500;
}

.hotel-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: auto;
}

.tag {
  font-size: 12px;
  color: #6b7280;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  padding: 4px 10px;
  border-radius: 6px;
}

.card-right {
  width: 180px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: flex-end;
  padding-left: 24px;
  border-left: 1px dashed #e5e7eb;
}

.price-section {
  text-align: right;
  margin-bottom: 16px;
}

.original-price {
  text-decoration: line-through;
  color: #9ca3af;
  font-size: 13px;
  margin-bottom: 4px;
}

.current-price {
  color: #ef4444;
  display: flex;
  align-items: baseline;
  justify-content: flex-end;
  line-height: 1;
}

.symbol {
  font-size: 18px;
  font-weight: 600;
  margin-right: 2px;
}

.num {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -1px;
}

.unit {
  font-size: 13px;
  color: #6b7280;
  margin-left: 4px;
  font-weight: 400;
}

.tax-info {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 6px;
}

.action-section {
  width: 100%;
}

.book-btn {
  width: 100%;
  font-weight: 600;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  height: 44px;
  border-radius: 10px;
  font-size: 15px;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
  transition: all 0.2s;
}

.book-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.3);
}

@media (max-width: 1200px) {
  .content-body {
    width: 100%;
    padding: 0 20px;
  }
}

@media (max-width: 992px) {
  .search-box {
    flex-wrap: wrap;
    border-radius: 24px;
    padding: 20px;
    justify-content: center;
    gap: 12px;
  }
  
  .search-field {
    padding: 10px 16px;
    width: calc(50% - 12px);
    background: #f9fafb;
  }
  
  .divider { display: none; }
  
  .search-btn {
    width: 100%;
    margin-left: 0;
    margin-top: 16px;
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
    height: 120px;
  }

  .filter-group {
    flex: 1;
    min-width: 240px;
    margin-bottom: 0;
  }
}

@media (max-width: 768px) {
  .hero-header {
    height: 200px;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .search-section-wrapper {
    margin-top: -20px;
  }

  .search-field {
    width: 100%;
  }

  .hotel-card {
    flex-direction: column;
    gap: 16px;
    padding: 16px;
  }

  .card-left {
    width: 100%;
    height: 200px;
  }

  .card-right {
    width: 100%;
    border-left: none;
    border-top: 1px dashed #e5e7eb;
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

.loading-status,
.no-more-status,
.error-status {
  text-align: center;
  padding: 16px;
  color: #909399;
  font-size: 14px;
}

.error-status {
  color: #f56c6c;
  cursor: pointer;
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