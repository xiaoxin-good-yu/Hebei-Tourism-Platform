<template>
  <div class="common-layout">
    <el-container class="page-container">
      <HeaderBar />
      <el-main class="main-content">
        <div class="guide-banner">
          <div class="banner-text">
            <h1>发现河北之美</h1>
            <p>精心为您准备的河北深度游玩攻略</p>
          </div>
        </div>

        <div class="content-wrapper">
          <div class="filter-section">
            <el-input
              v-model="queryParams.title"
              placeholder="搜索攻略标题..."
              class="search-input"
              clearable
              @keyup.enter="handleSearch"
              @clear="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>

            <div class="category-tabs">
              <span 
                class="tab-item" 
                :class="{ active: queryParams.category === '' }"
                @click="handleCategoryChange('')"
              >全部</span>
              <span 
                v-for="cat in categories" 
                :key="cat"
                class="tab-item"
                :class="{ active: queryParams.category === cat }"
                @click="handleCategoryChange(cat)"
              >{{ cat }}</span>
            </div>
          </div>

          <div class="section-title">
            <h2>热门攻略</h2>
            <div class="title-line"></div>
          </div>

          <!-- 骨架屏加载 -->
          <el-row :gutter="24" class="guide-grid" v-if="loading">
            <el-col :xs="24" :sm="12" :md="8" :lg="8" v-for="i in 6" :key="i">
              <el-skeleton style="width: 100%" animated>
                <template #template>
                  <el-skeleton-item variant="image" style="width: 100%; height: 220px; border-radius: 12px 12px 0 0;" />
                  <div style="padding: 24px;">
                    <el-skeleton-item variant="h3" style="width: 80%;" />
                    <div style="margin-top: 16px;">
                      <el-skeleton-item variant="text" style="width: 100%;" />
                      <el-skeleton-item variant="text" style="width: 90%;" />
                      <el-skeleton-item variant="text" style="width: 60%;" />
                    </div>
                  </div>
                </template>
              </el-skeleton>
            </el-col>
          </el-row>

          <el-row :gutter="24" class="guide-grid" v-else-if="guides.length > 0">
            <el-col :xs="24" :sm="12" :md="8" :lg="8" v-for="(guide, index) in guides" :key="index">
              <el-card class="guide-card" shadow="hover" :body-style="{ padding: '0px' }" @click="goToDetail(guide.id)">
                <div class="card-image-wrapper">
                  <el-image :src="guide.coverImage" class="card-image" fit="cover">
                    <template #error>
                      <div class="image-slot">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  <div class="card-tag">{{ guide.category || '游记' }}</div>
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ guide.title }}</h3>
                  <p class="card-desc">{{ guide.summary }}</p>
                  <div class="card-meta">
                    <div class="meta-item">
                      <el-icon><User /></el-icon> {{ guide.author || '匿名' }}
                    </div>
                    <div class="meta-item">
                      <el-icon><View /></el-icon> {{ formatViews(guide.viewCount) }} 浏览
                    </div>
                  </div>
                  <el-button type="primary" class="read-btn" round plain>阅读全文</el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-empty v-else description="暂无攻略内容" />

          <!-- 分页 -->
          <div class="pagination-wrapper" v-if="total > 0">
            <el-pagination
              v-model:current-page="queryParams.pageNo"
              v-model:page-size="queryParams.pageSize"
              :page-sizes="[12, 24, 36]"
              layout="total, prev, pager, next, jumper"
              :total="total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              background
            />
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, View, Search, Picture, User } from '@element-plus/icons-vue'
import HeaderBar from '@/components/HeaderBar.vue'
import { getGuideList } from '@/api/guide'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(true)
const guides = ref<any[]>([])
const total = ref(0)

const categories = ['皇家园林', '滨海度假', '自驾摄影', '自然山水', '历史人文', '登山探险']

const queryParams = reactive({
  pageNo: 1,
  pageSize: 12,
  title: '',
  category: ''
})

const loadGuides = async () => {
  try {
    loading.value = true
    const res = await getGuideList(queryParams)
    if (res.code === 200) {
      guides.value = res.data.records || []
      total.value = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取攻略列表失败')
    }
  } catch (error) {
    console.error('Failed to load guides:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNo = 1
  loadGuides()
}

const handleCategoryChange = (category: string) => {
  queryParams.category = category
  handleSearch()
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  loadGuides()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNo = val
  loadGuides()
}

const goToDetail = (id: number) => {
  router.push(`/guide/${id}`)
}

const formatViews = (views: number | undefined) => {
  if (!views) return '0'
  return views >= 10000 ? (views / 10000).toFixed(1) + 'w' : views.toString()
}

onMounted(() => {
  loadGuides()
})
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.page-container {
  display: flex;
  flex-direction: column;
}

.main-content {
  padding: 0;
  display: flex;
  flex-direction: column;
}

.guide-banner {
  height: 400px;
  background-image: linear-gradient(rgba(0, 0, 0, 0.4), rgba(0, 0, 0, 0.4)), url('https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&q=80&w=1920');
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}

.banner-text h1 {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 20px;
  letter-spacing: 4px;
  text-shadow: 0 4px 8px rgba(0,0,0,0.3);
}

.banner-text p {
  font-size: 20px;
  opacity: 0.9;
  letter-spacing: 2px;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 20px;
  width: 100%;
  box-sizing: border-box;
}

.filter-section {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 40px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.search-input {
  width: 100%;
  max-width: 400px;
}

.category-tabs {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.tab-item {
  padding: 8px 20px;
  border-radius: 20px;
  background-color: #f0f2f5;
  color: #606266;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.tab-item:hover {
  color: var(--el-color-primary);
  background-color: var(--el-color-primary-light-9);
}

.tab-item.active {
  background-color: var(--el-color-primary);
  color: white;
}

.section-title {
  text-align: center;
  margin-bottom: 40px;
}

.section-title h2 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 15px;
  font-weight: 600;
}

.title-line {
  width: 60px;
  height: 4px;
  background: #1890ff;
  margin: 0 auto;
  border-radius: 2px;
}

.guide-grid {
  row-gap: 30px;
}

.guide-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
  cursor: pointer;
}

.guide-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1) !important;
}

.card-image-wrapper {
  position: relative;
  height: 220px;
  overflow: hidden;
}

.card-image {
  width: 100%;
  height: 100%;
  transition: transform 0.5s ease;
}

.guide-card:hover .card-image {
  transform: scale(1.05);
}

.card-tag {
  position: absolute;
  top: 16px;
  left: 16px;
  background: rgba(24, 144, 255, 0.9);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  backdrop-filter: blur(4px);
}

.card-content {
  padding: 24px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 12px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 20px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #909399;
  font-size: 13px;
  margin-bottom: 20px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.read-btn {
  width: 100%;
}

.pagination-wrapper {
  margin-top: 50px;
  display: flex;
  justify-content: center;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 30px;
}

@media (max-width: 768px) {
  .guide-banner {
    height: 300px;
  }
  .banner-text h1 {
    font-size: 32px;
  }
  .banner-text p {
    font-size: 16px;
  }
  .content-wrapper {
    padding: 40px 15px;
  }
}
</style>
