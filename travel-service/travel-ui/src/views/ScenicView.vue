<template>
  <div class="common-layout">
    <el-container class="page-container">
      <HeaderBar />
      <el-main class="main-content">
        <div class="scenic-container">
          <div class="top-panel">
            <div class="search-bar">
              <div class="search-input-container">
                <div class="location-selector" @click="detectLocation">
                  <el-icon class="location-icon"><Location /></el-icon>
                  <span class="location-text">{{ currentLocation }}</span>
                  <div class="divider"></div>
                </div>
                <el-input 
                  v-model="query" 
                  placeholder="请输入景点名称" 
                  class="custom-input"
                  @keyup.enter="applyFilters"
                />
              </div>
              <el-button type="primary" class="search-btn" @click="applyFilters">搜索</el-button>
            </div>
            <div class="filters">
              <div class="filter-row">
                <div class="filter-label">位置</div>
                <div class="filter-options">
                  <div 
                    v-for="opt in distanceOptions" 
                    :key="opt"
                    class="filter-chip"
                    :class="{ active: selectedDistance === opt }"
                    @click="selectedDistance = opt; applyFilters()"
                  >
                    {{ opt }}
                  </div>
                  <div class="location-tip">承德市中心</div>
                </div>
              </div>
              <div class="filter-row">
                <div class="filter-label">类型</div>
                <div class="filter-options">
                  <div 
                    v-for="opt in typeOptions" 
                    :key="opt"
                    class="filter-chip"
                    :class="{ active: selectedTypes.has(opt) }"
                    @click="toggleType(opt)"
                  >
                    {{ opt }}
                  </div>
                </div>
              </div>
              <div class="filter-row">
                <div class="filter-label">排序</div>
                <div class="filter-options">
                  <div 
                    v-for="opt in rankingOptions" 
                    :key="opt"
                    class="filter-chip"
                    :class="{ active: selectedRanking === opt }"
                    @click="selectedRanking = opt; applyFilters()"
                  >
                    {{ opt }}
                  </div>
                </div>
              </div>
              <div class="filter-extra">
                <el-checkbox v-model="onlyChengde" @change="applyFilters">只看承德</el-checkbox>
                <el-checkbox v-model="todayAvailable" @change="applyFilters">可订今日</el-checkbox>
                <el-checkbox v-model="is5A" @change="applyFilters">5A</el-checkbox>
                <el-checkbox v-model="free" @change="applyFilters">免费票</el-checkbox>
              </div>
            </div>
          </div>
          <div class="results">
            <el-scrollbar height="65vh">
              <transition-group name="list-fade" tag="div">
                <div v-for="item in paged" :key="item.id" class="result-card">
                  <div class="card-img-wrapper">
                    <img class="cover" src="@/assets/images/login.jpg" alt="cover" />
                    <div class="img-overlay" v-if="item.is5A">
                      <span class="badge-5a">5A景区</span>
                    </div>
                  </div>
                  <div class="info">
                    <div class="info-header">
                      <div class="title-row">
                        <span class="title">{{ item.name }}</span>
                      </div>
                      <div class="price-box">
                        <template v-if="!item.free">
                          <span class="currency">¥</span>
                          <span class="amount">{{ item.price }}</span>
                          <span class="suffix">起</span>
                        </template>
                        <span class="amount free" v-else>免费</span>
                      </div>
                    </div>
                    
                    <div class="meta-row">
                      <div class="rating-box">
                        <span class="score">{{ item.rating.toFixed(1) }}</span>
                        <span class="score-label">分</span>
                        <span class="comment-count">棒极了</span>
                      </div>
                      <div class="divider-dot">·</div>
                      <span>距离 {{ item.distance }}km</span>
                      <div class="divider-dot">·</div>
                      <span>{{ item.location }}</span>
                    </div>

                    <div class="tags-row">
                      <span v-for="t in item.types" :key="t" class="custom-tag">{{ t }}</span>
                      <span v-if="item.todayAvailable" class="custom-tag green">今日可订</span>
                    </div>

                    <div class="action-row">
                      <el-button class="book-btn" type="primary">立即预订</el-button>
                    </div>
                  </div>
                </div>
              </transition-group>
            </el-scrollbar>
            <div class="pagination">
              <el-pagination
                background
                layout="prev, pager, next, sizes, total"
                :total="total"
                :current-page="currentPage"
                :page-size="pageSize"
                :page-sizes="[5,10,20,50]"
                @current-change="currentPage = $event"
                @size-change="pageSize = $event; currentPage = 1"
              />
            </div>
          </div>
          <div v-if="filtered.length === 0" class="empty">
            <el-empty description="未找到符合条件的景点" />
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import HeaderBar from '@/components/HeaderBar.vue'
import { Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getUserCity } from '@/api/user'

type Scenic = {
  id: number
  name: string
  location: string
  distance: number
  rating: number
  price: number
  types: string[]
  is5A: boolean
  free: boolean
  todayAvailable: boolean
}

const query = ref('')
const currentLocation = ref('定位中')
const distanceOptions = ['默认', '2km', '5km', '10km', '50km', '100km']
const selectedDistance = ref('默认')
const typeOptions = [
  '亲子', '观光游', '夜游景点', '名胜古迹', '展览',
  '主题乐园', '冬季滑雪', '户外活动', '动物园', '自然风光'
]
const selectedTypes = ref<Set<string>>(new Set())
const rankingOptions = ['综合排序', '好评优先', '热度高→低', '热度低→高', '距离近→远']
const selectedRanking = ref('综合排序')
const onlyChengde = ref(false)
const todayAvailable = ref(false)
const is5A = ref(false)
const free = ref(false)

const data = ref<Scenic[]>([
  { id: 1, name: '避暑山庄', location: '承德', distance: 3.2, rating: 4.8, price: 90, types: ['名胜古迹', '观光游'], is5A: true, free: false, todayAvailable: true },
  { id: 2, name: '野三坡百里峡', location: '保定', distance: 78, rating: 4.6, price: 120, types: ['自然风光', '户外活动'], is5A: true, free: false, todayAvailable: true },
  { id: 3, name: '动物园乐园', location: '承德', distance: 5.5, rating: 4.2, price: 40, types: ['动物园', '亲子'], is5A: false, free: false, todayAvailable: false },
  { id: 4, name: '城市展览馆', location: '承德', distance: 2.1, rating: 4.1, price: 0, types: ['展览'], is5A: false, free: true, todayAvailable: true },
  { id: 5, name: '主题乐园·奇幻岛', location: '唐山', distance: 120, rating: 4.5, price: 150, types: ['主题乐园', '夜游景点'], is5A: false, free: false, todayAvailable: true },
  { id: 6, name: '滑雪小镇', location: '承德', distance: 36, rating: 4.7, price: 180, types: ['冬季滑雪', '户外活动'], is5A: false, free: false, todayAvailable: false },
  // 新增上海数据以配合定位推荐
  { id: 7, name: '东方明珠', location: '上海', distance: 5.0, rating: 4.9, price: 180, types: ['观光游'], is5A: true, free: false, todayAvailable: true },
  { id: 8, name: '外滩', location: '上海', distance: 1.0, rating: 4.8, price: 0, types: ['观光游', '夜游景点'], is5A: true, free: true, todayAvailable: true },
  { id: 9, name: '上海迪士尼乐园', location: '上海', distance: 25.0, rating: 4.8, price: 399, types: ['主题乐园', '亲子'], is5A: false, free: false, todayAvailable: true }
])

const filtered = computed(() => {
  let list = data.value.slice()
  const q = query.value.trim().toLowerCase()
  if (q) list = list.filter(i => i.name.toLowerCase().includes(q))
  if (onlyChengde.value) list = list.filter(i => i.location === '承德')
  if (todayAvailable.value) list = list.filter(i => i.todayAvailable)
  if (is5A.value) list = list.filter(i => i.is5A)
  if (free.value) list = list.filter(i => i.free)
  if (selectedTypes.value.size > 0) {
    list = list.filter(i => [...selectedTypes.value].every(t => i.types.includes(t)))
  }
  const d = selectedDistance.value
  if (d !== '默认') {
    const n = parseInt(d.replace('km', ''))
    list = list.filter(i => i.distance <= n)
  }

  // 推荐附近热门景点逻辑：如果没有输入查询词且没有其他特定筛选，优先显示当前定位城市的景点
  const isDefaultFilter = !q && !onlyChengde.value && !todayAvailable.value && !is5A.value && !free.value && selectedTypes.value.size === 0 && d === '默认'
  
  if (isDefaultFilter) {
    list.sort((a, b) => {
      // 优先显示当前定位城市的景点
      const aIsLocal = a.location === currentLocation.value
      const bIsLocal = b.location === currentLocation.value
      if (aIsLocal && !bIsLocal) return -1
      if (!aIsLocal && bIsLocal) return 1
      return 0
    })
  }

  switch (selectedRanking.value) {
    case '好评优先':
      list.sort((a, b) => b.rating - a.rating)
      break
    case '热度高→低':
      list.sort((a, b) => b.price - a.price)
      break
    case '热度低→高':
      list.sort((a, b) => a.price - b.price)
      break
    case '距离近→远':
      list.sort((a, b) => a.distance - b.distance)
      break
    default:
      break
  }
  return list
})

const fetchCity = async () => {
  try {
    const city = await getUserCity()
    currentLocation.value = city || '上海'
  } catch {
    currentLocation.value = '上海'
  }
}

const detectLocation = async () => {
  ElMessage.info('正在获取您的位置...')
  await fetchCity()
  ElMessage.success(`定位成功：${currentLocation.value}`)
}

onMounted(() => {
  fetchCity()
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = computed(() => filtered.value.length)
const paged = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filtered.value.slice(start, start + pageSize.value)
})

const applyFilters = () => { currentPage.value = 1 }
const toggleType = (t: string) => {
  const set = selectedTypes.value
  if (set.has(t)) set.delete(t)
  else set.add(t)
  currentPage.value = 1
}
</script>

<style scoped>
.common-layout {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.page-container {
  display: flex;
  flex-direction: column;
}
.main-content {
  flex-grow: 1;
  padding: 2px 0 20px;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.scenic-container {
  width: 85%;
  max-width: 1400px; /* Slightly narrower for better focus */
  margin: 0 auto;
  padding: 2px 20px 20px;
}
.top-panel {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.04);
  padding: 0;
  overflow: hidden;
  margin-bottom: 24px;
}
.search-bar {
  display: flex;
  gap: 16px;
  background: #fff;
  padding: 20px 24px 10px;
  align-items: center;
}
.search-input-container {
  flex: 1;
  background: #f2f4f7;
  border-radius: 8px;
  display: flex;
  align-items: center;
  min-height: 48px;
  padding: 0 16px;
  transition: all 0.2s;
}
.search-input-container:hover,
.search-input-container:focus-within {
  background: #fff;
  box-shadow: 0 0 0 2px #409eff;
}
.location-selector {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
}
.location-icon {
  font-size: 18px;
  color: #606266;
}
.divider {
  width: 1px;
  height: 18px;
  background: #dcdfe6;
  margin: 0 16px;
}
.custom-input {
  flex: 1;
}
.custom-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  padding: 0;
  background: transparent;
}
.custom-input :deep(.el-input__inner) {
  height: 48px;
  line-height: 48px;
  font-size: 15px;
  color: #303133;
}
.search-btn {
  padding: 0 36px;
  font-size: 16px;
  height: 48px;
  border-radius: 8px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transition: transform 0.1s;
}
.search-btn:active {
  transform: scale(0.98);
}
.filters {
  padding: 0 24px 20px;
}
.filter-row {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px dashed #e4e7ed;
}
.filter-row:last-child {
  border-bottom: none;
}
.filter-label {
  width: 60px;
  color: #909399;
  font-size: 14px;
  line-height: 28px;
  font-weight: 500;
}
.filter-options {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}
.filter-chip {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;
  background: transparent;
}
.filter-chip:hover {
  color: #409eff;
  background: #ecf5ff;
}
.filter-chip.active {
  color: #fff;
  background: #409eff;
  font-weight: 500;
  box-shadow: 0 2px 6px rgba(64, 158, 255, 0.25);
}
.location-tip {
  margin-left: auto;
  color: #909399;
  font-size: 12px;
}
.filter-extra {
  display: flex;
  gap: 24px;
  padding-top: 16px;
  border-top: 1px solid #f0f2f5;
  margin-top: 8px;
}

/* Results */
.results {
  margin-top: 0;
}
.result-card {
  display: flex;
  gap: 24px;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid transparent;
}
.result-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
  border-color: #e4e7ed;
}
.card-img-wrapper {
  position: relative;
  width: 260px;
  height: 160px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}
.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}
.result-card:hover .cover {
  transform: scale(1.05);
}
.img-overlay {
  position: absolute;
  top: 10px;
  left: 10px;
}
.badge-5a {
  background: rgba(255, 87, 34, 0.9);
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
}
.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.info-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.title-row {
  display: flex;
  align-items: center;
}
.title {
  font-size: 20px;
  font-weight: 600;
  color: #1f2f3d;
  line-height: 1.4;
}
.price-box {
  text-align: right;
  line-height: 1;
}
.currency {
  font-size: 14px;
  color: #ff5722;
  font-weight: 600;
  margin-right: 2px;
}
.amount {
  color: #ff5722;
  font-weight: 700;
  font-size: 24px;
}
.amount.free {
  color: #67c23a;
}
.suffix {
  font-size: 12px;
  color: #909399;
  margin-left: 2px;
}
.meta-row {
  display: flex;
  align-items: center;
  color: #606266;
  font-size: 14px;
  margin-top: 8px;
}
.rating-box {
  display: flex;
  align-items: baseline;
  gap: 2px;
}
.score {
  color: #409eff;
  font-weight: 700;
  font-size: 16px;
}
.score-label {
  color: #409eff;
  font-size: 12px;
}
.comment-count {
  margin-left: 6px;
  color: #303133;
  font-weight: 500;
}
.divider-dot {
  margin: 0 10px;
  color: #dcdfe6;
  font-weight: bold;
}
.tags-row {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}
.custom-tag {
  background: #f0f9eb;
  color: #67c23a;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}
.custom-tag.green {
  background: #e1f3d8;
  color: #67c23a;
}
/* Just make first few tags different color for variety if needed, or stick to one style */
.custom-tag:nth-child(1) { background: #ecf5ff; color: #409eff; }
.custom-tag:nth-child(2) { background: #fdf6ec; color: #e6a23c; }

.action-row {
  display: flex;
  justify-content: flex-end;
  margin-top: auto;
}
.book-btn {
  padding: 8px 24px;
  border-radius: 6px;
  font-weight: 500;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

/* Animations */
.list-fade-enter-active,
.list-fade-leave-active {
  transition: all 0.5s ease;
}
.list-fade-enter-from,
.list-fade-leave-to {
  opacity: 0;
  transform: translateY(20px);
}
</style>
