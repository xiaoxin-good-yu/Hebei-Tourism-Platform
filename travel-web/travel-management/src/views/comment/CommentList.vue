<template>
  <div class="bg-white p-6 rounded-lg shadow-sm">
    <!-- 搜索和操作区域 -->
    <div class="flex justify-between items-center mb-6">
      <div class="flex gap-4">
        <el-input
          v-model="searchQuery.keyword"
          placeholder="请输入评论内容或用户名"
          class="w-64"
          clearable
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchQuery.status" placeholder="审核状态" clearable class="w-32" @change="handleSearch">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe class="w-full">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="targetName" label="评价对象" width="150" show-overflow-tooltip />
      <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip />
      <el-table-column prop="score" label="评分" width="120" align="center">
        <template #default="{ row }">
          <el-rate v-model="row.score" disabled text-color="#ff9900" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="评论时间" width="180" align="center" />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'warning' : row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 0 ? '待审核' : row.status === 1 ? '已通过' : '已驳回' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button type="success" link size="small" @click="handleReview(row, 1)">通过</el-button>
            <el-button type="danger" link size="small" @click="handleReview(row, 2)">驳回</el-button>
          </template>
          <template v-else>
            <span class="text-gray-400 text-sm">已处理</span>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="flex justify-end mt-6">
      <el-pagination
        v-model:current-page="page.current"
        v-model:page-size="page.size"
        :total="page.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchQuery = reactive({
  keyword: '',
  status: '' as number | ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loading = ref(false)
const tableData = ref<any[]>([])

const mockData = [
  { id: 1, username: '张三', targetName: '避暑山庄', content: '风景很美，值得一去！', score: 5, createTime: '2023-10-01 10:00:00', status: 0 },
  { id: 2, username: '李四', targetName: '山海关', content: '人太多了，体验一般。', score: 3, createTime: '2023-10-02 14:30:00', status: 0 },
  { id: 3, username: '王五', targetName: '希尔顿酒店', content: '服务态度极差！', score: 1, createTime: '2023-10-03 09:15:00', status: 1 },
  { id: 4, username: '赵六', targetName: '全聚德', content: '味道不错，推荐。', score: 4, createTime: '2023-10-04 18:20:00', status: 2 }
]

const fetchData = () => {
  loading.value = true
  setTimeout(() => {
    let filtered = mockData
    if (searchQuery.keyword) {
      filtered = filtered.filter(item => 
        item.content.includes(searchQuery.keyword) || 
        item.username.includes(searchQuery.keyword)
      )
    }
    if (searchQuery.status !== '') {
      filtered = filtered.filter(item => item.status === searchQuery.status)
    }
    tableData.value = filtered
    page.total = filtered.length
    loading.value = false
  }, 500)
}

const handleSearch = () => {
  page.current = 1
  fetchData()
}

const handleReview = (row: any, status: number) => {
  const actionText = status === 1 ? '通过' : '驳回'
  ElMessageBox.confirm(`确定要${actionText}该评论吗？`, '审核提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: status === 1 ? 'success' : 'warning'
  }).then(() => {
    row.status = status
    ElMessage.success(`已${actionText}`)
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>
