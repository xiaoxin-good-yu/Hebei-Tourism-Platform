<template>
  <div class="common-layout">
    <el-container class="page-container">
      <HeaderBar />
      <el-main class="main-content" v-loading="loading">
        <div class="content-wrapper" v-if="guide">
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item :to="{ path: '/guide' }">旅游攻略</el-breadcrumb-item>
            <el-breadcrumb-item>{{ guide.title }}</el-breadcrumb-item>
          </el-breadcrumb>

          <div class="article-container">
            <!-- 头部信息 -->
            <div class="article-header">
              <h1 class="article-title">{{ guide.title }}</h1>
              <div class="article-meta">
                <div class="meta-left">
                  <el-tag size="small" effect="dark" type="primary" class="category-tag">
                    {{ guide.category || '游记' }}
                  </el-tag>
                  <span class="meta-item">
                    <el-icon><User /></el-icon> {{ guide.author || '匿名' }}
                  </span>
                  <span class="meta-item">
                    <el-icon><Calendar /></el-icon> {{ formatDate(guide.createTime) }}
                  </span>
                </div>
                <div class="meta-right">
                  <span class="meta-item">
                    <el-icon><View /></el-icon> {{ guide.viewCount || 0 }} 浏览
                  </span>
                </div>
              </div>
            </div>

            <!-- 摘要 -->
            <div class="article-summary" v-if="guide.summary">
              <div class="summary-content">{{ guide.summary }}</div>
            </div>

            <!-- 封面图 -->
            <div class="article-cover" v-if="guide.coverImage">
              <el-image :src="guide.coverImage" fit="cover" class="cover-image">
                <template #error>
                  <div class="image-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>

            <!-- 正文内容 -->
            <div class="article-body">
              <div class="content-text">{{ guide.content }}</div>
            </div>
          </div>
        </div>
        <el-empty v-else-if="!loading" description="未找到该攻略内容" />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Calendar, View, Picture, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import HeaderBar from '@/components/HeaderBar.vue'
import { getGuideDetail } from '@/api/guide'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const guide = ref<any>(null)

const loadDetail = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('参数错误')
    router.push('/guide')
    return
  }
  
  try {
    loading.value = true
    const res = await getGuideDetail(id as string)
    if (res.code === 200 && res.data) {
      guide.value = res.data
    } else {
      ElMessage.error(res.msg || '获取详情失败')
    }
  } catch (error) {
    console.error('Failed to load guide detail:', error)
    ElMessage.error('加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadDetail()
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

.content-wrapper {
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px 60px;
  width: 100%;
  box-sizing: border-box;
}

.breadcrumb {
  margin-bottom: 24px;
  font-size: 14px;
}

.article-container {
  background: white;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.article-header {
  margin-bottom: 30px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 24px;
}

.article-title {
  font-size: 32px;
  color: #303133;
  font-weight: 700;
  line-height: 1.4;
  margin-bottom: 20px;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #909399;
  font-size: 14px;
  flex-wrap: wrap;
  gap: 15px;
}

.meta-left {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.category-tag {
  border-radius: 4px;
}

.article-summary {
  background: #f8f9fa;
  border-left: 4px solid var(--el-color-primary);
  padding: 16px 20px;
  border-radius: 0 8px 8px 0;
  margin-bottom: 30px;
}

.summary-content {
  font-size: 15px;
  color: #606266;
  line-height: 1.6;
}

.article-cover {
  margin-bottom: 40px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.cover-image {
  width: 100%;
  max-height: 450px;
  display: block;
}

.article-body {
  font-size: 16px;
  color: #303133;
  line-height: 1.8;
}

.content-text {
  white-space: pre-wrap;
  word-wrap: break-word;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 300px;
  background: #f5f7fa;
  color: #909399;
  font-size: 40px;
}

@media (max-width: 768px) {
  .article-container {
    padding: 20px;
  }
  
  .article-title {
    font-size: 24px;
  }
  
  .article-meta {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
