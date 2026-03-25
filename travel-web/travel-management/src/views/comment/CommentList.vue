<template>
  <div class="bg-white p-6 rounded-lg shadow-sm">
    <!-- 搜索和操作区域 -->
    <div class="flex justify-between items-center mb-6">
      <div class="flex gap-4">
        <el-input
          v-model="searchQuery.mobile"
          placeholder="请输入用户手机号"
          class="w-64"
          clearable
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-date-picker
          v-model="searchQuery.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          class="w-80"
          clearable
          @change="handleSearch"
        />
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
      <el-table-column prop="nickName" label="用户昵称" width="120" />
      <el-table-column prop="mobile" label="用户手机号" width="130" />
      <el-table-column prop="targetName" label="评价对象" width="150" show-overflow-tooltip />
      <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip />
      <el-table-column prop="rating" label="评分" width="120" align="center">
        <template #default="{ row }">
          <el-rate v-model="row.rating" disabled text-color="#ff9900" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="评论时间" width="180" align="center">
        <template #default="{ row }">
          {{ row.createTime ? row.createTime.replace('T', ' ') : '' }}
        </template>
      </el-table-column>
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
import { queryUserRemark, approveUserRemark, refuseUserRemark } from '../../api/admin'

const searchQuery = reactive({
  mobile: '',
  dateRange: [] as string[],
  status: '' as number | ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loading = ref(false)
const tableData = ref<any[]>([])

const fetchData = async () => {
  loading.value = true
  try {
    const res: any = await queryUserRemark({
      pageNo: page.current,
      pageSize: page.size,
      mobile: searchQuery.mobile || undefined,
      startTime: searchQuery.dateRange && searchQuery.dateRange.length === 2 ? `${searchQuery.dateRange[0]}T00:00:00` : undefined,
      endTime: searchQuery.dateRange && searchQuery.dateRange.length === 2 ? `${searchQuery.dateRange[1]}T23:59:59` : undefined,
      status: searchQuery.status === '' ? undefined : searchQuery.status
    })
    
    if (res.code === 200) {
      tableData.value = res.data.remarkVOList || res.data.records || res.data.list || []
      page.total = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取评论列表失败')
    }
  } catch (error) {
    console.error('获取评论列表失败', error)
    ElMessage.error('获取评论列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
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
  }).then(async () => {
    try {
      const res: any = status === 1 
        ? await approveUserRemark(row.id) 
        : await refuseUserRemark(row.id)
        
      if (res.code === 200) {
        ElMessage.success(`已${actionText}`)
        fetchData() // 刷新列表
      } else {
        ElMessage.error(res.msg || `${actionText}失败`)
      }
    } catch (error) {
      console.error(`${actionText}评论失败`, error)
      ElMessage.error(`${actionText}失败，请稍后重试`)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>
