<template>
  <div class="common-layout">
    <el-container class="page-container" direction="vertical">
      <HeaderBar />
      <el-main class="main-content">
        <div class="map-container">
           <div id="attraction-map-container" class="map-view"></div>
           
           <div class="search-panel">
             <el-input
               v-model="searchQuery"
               placeholder="搜索景点名称..."
               class="search-input"
               clearable
               @keyup.enter="handleSearch"
             >
               <template #append>
                 <el-button :icon="Search" @click="handleSearch" />
               </template>
             </el-input>
             
             <div class="results-list" v-loading="loading">
               <div v-if="attractions.length === 0 && !loading" class="empty-text">
                 没有找到相关景点
               </div>
               <div 
                 v-for="item in attractions" 
                 :key="item.id" 
                 class="result-item"
                 @click="focusMap(item)"
               >
                 <el-image :src="item.url" class="item-img" fit="cover">
                   <template #error>
                     <div class="image-slot">
                       <el-icon><Picture /></el-icon>
                     </div>
                   </template>
                 </el-image>
                 <div class="item-info">
                   <div class="item-name">{{ item.name }}</div>
                   <div class="item-desc">
                     <el-icon><Location /></el-icon> {{ item.cityName }} {{ item.adName }}
                   </div>
                 </div>
               </div>
               
               <div class="pagination-wrapper" v-if="total > 0">
                 <el-pagination
                   small
                   layout="prev, pager, next"
                   :total="total"
                   :page-size="10"
                   v-model:current-page="currentPage"
                   @current-change="handlePageChange"
                 />
               </div>
             </div>
           </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { Search, Location, Picture } from '@element-plus/icons-vue'
import HeaderBar from '@/components/HeaderBar.vue'
import AMapLoader from '@amap/amap-jsapi-loader'
import { getViewList, type ViewListVO } from '@/api/view'
import { useRouter } from 'vue-router'

const router = useRouter()

// Declare AMap security config
declare global {
  interface Window {
    _AMapSecurityConfig: { securityJsCode: string }
    AMap: any
  }
}

window._AMapSecurityConfig = {
  securityJsCode: '1fbe261cba5f2b12ed91f037ec003898',
}

let map: any = null
let markers: any[] = []

const searchQuery = ref('')
const currentPage = ref(1)
const total = ref(0)
const attractions = ref<ViewListVO[]>([])
const loading = ref(false)

const loadAttractions = async () => {
  loading.value = true
  try {
    const res = await getViewList(searchQuery.value, currentPage.value)
    if (res && res.data) {
      attractions.value = res.data.list || []
      total.value = res.data.total || 0
      updateMapMarkers()
    }
  } catch (error) {
    console.error('Failed to fetch attractions:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadAttractions()
}

const handlePageChange = (val: number) => {
  currentPage.value = val
  loadAttractions()
}

const updateMapMarkers = () => {
  if (!map || !window.AMap) return
  
  // Clear old markers
  map.remove(markers)
  markers = []
  
  if (attractions.value.length === 0) return
  
  // Add new markers
  attractions.value.forEach(item => {
    if (!item.location) return
    const [lng, lat] = item.location.split(',').map(Number)
    if (lng === undefined || lat === undefined || isNaN(lng) || isNaN(lat)) return
    
    const marker = new window.AMap.Marker({
      position: new window.AMap.LngLat(lng, lat),
      title: item.name
    })
    
    marker.on('click', () => {
      focusMap(item)
      // Open info window
      const infoWindow = new window.AMap.InfoWindow({
        content: `
          <div style="padding:10px;max-width:250px;">
            <h4 style="margin:0 0 8px 0;font-size:16px;color:#333;">${item.name}</h4>
            <p style="margin:0 0 8px 0;font-size:12px;color:#666;">${item.cityName} ${item.adName}</p>
            <button onclick="window.location.href='/scenic/${item.id}'" style="background:#1890ff;color:#fff;border:none;padding:5px 10px;border-radius:4px;cursor:pointer;">查看详情</button>
          </div>
        `,
        offset: new window.AMap.Pixel(0, -30)
      })
      infoWindow.open(map, marker.getPosition())
    })
    
    markers.push(marker)
  })
  
  map.add(markers)
  
  // Fit map to show all markers if any exist
  if (markers.length > 0) {
    map.setFitView(markers, false, [50, 50, 50, 350])
  }
}

const focusMap = (item: ViewListVO) => {
  if (!map || !item.location) return
  const [lng, lat] = item.location.split(',').map(Number)
  if (lng !== undefined && lat !== undefined && !isNaN(lng) && !isNaN(lat)) {
    map.setZoomAndCenter(14, [lng, lat])
  }
}

onMounted(() => {
  AMapLoader.load({
    key: "93d4ac7c4786553142265cc79021f942", 
    version: "2.0", 
    plugins: ['AMap.ToolBar', 'AMap.Scale'],
  }).then((AMap) => {
    window.AMap = AMap
    map = new AMap.Map("attraction-map-container", {
      viewMode: '2D',
      zoom: 8,
      center: [114.51486, 38.042307], // Shijiazhuang
      mapStyle: "amap://styles/normal",
    })
    
    map.addControl(new AMap.ToolBar())
    map.addControl(new AMap.Scale())
    
    loadAttractions()
  }).catch((e) => {
    console.error(e)
  })
})

onUnmounted(() => {
  if (map) {
    map.destroy()
  }
})
</script>

<style scoped>
.common-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.page-container {
  height: 100%;
}

.main-content {
  padding: 0;
  flex: 1;
  display: flex;
  position: relative;
}

.map-container {
  width: 100%;
  height: 100%;
  position: relative;
}

.map-view {
  width: 100%;
  height: 100%;
}

.search-panel {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 320px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  max-height: calc(100% - 40px);
  z-index: 10;
  overflow: hidden;
}

.search-input {
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
}

.results-list {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}

.empty-text {
  padding: 20px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}

.result-item {
  display: flex;
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.3s;
}

.result-item:hover {
  background-color: #f5f7fa;
}

.item-img {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  margin-right: 12px;
  flex-shrink: 0;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

.item-info {
  flex: 1;
  overflow: hidden;
}

.item-name {
  font-size: 14px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-desc {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination-wrapper {
  padding: 12px;
  display: flex;
  justify-content: center;
  border-top: 1px solid #ebeef5;
}
</style>
