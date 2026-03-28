<template>
  <div class="guide-list-container">
    <div class="header-actions">
      <div class="search-bar">
        <el-input
          v-model="queryParams.title"
          placeholder="搜索攻略标题"
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="queryParams.category" placeholder="全部分类" clearable @change="handleSearch" class="search-select">
          <el-option label="皇家园林" value="皇家园林" />
          <el-option label="滨海度假" value="滨海度假" />
          <el-option label="自驾摄影" value="自驾摄影" />
          <el-option label="自然山水" value="自然山水" />
          <el-option label="历史人文" value="历史人文" />
          <el-option label="登山探险" value="登山探险" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      <el-button type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>发布新攻略
      </el-button>
    </div>

    <!-- 列表展示 -->
    <el-table
      v-loading="loading"
      :data="tableData"
      style="width: 100%"
      border
      stripe
    >
      <el-table-column prop="id" label="ID" width="80" align="center" />
      <el-table-column label="封面图" width="120" align="center">
        <template #default="{ row }">
          <el-image
            style="width: 80px; height: 60px; border-radius: 4px;"
            :src="row.coverImage"
            :preview-src-list="[row.coverImage]"
            preview-teleported
            fit="cover"
          >
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="120" align="center">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ row.category || '未分类' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="author" label="作者" width="120" align="center" />
      <el-table-column prop="viewCount" label="浏览量" width="100" align="center" sortable />
      <el-table-column prop="createTime" label="发布时间" width="180" align="center" />
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">
            编辑
          </el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="queryParams.pageNo"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      :title="dialogType === 'add' ? '发布新攻略' : '编辑攻略'"
      v-model="dialogVisible"
      width="800px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="攻略标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入攻略标题，建议控制在30字以内" maxlength="100" show-word-limit />
        </el-form-item>
        
        <el-form-item label="分类标签" prop="category">
          <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="皇家园林" value="皇家园林" />
            <el-option label="滨海度假" value="滨海度假" />
            <el-option label="自驾摄影" value="自驾摄影" />
            <el-option label="自然山水" value="自然山水" />
            <el-option label="历史人文" value="历史人文" />
            <el-option label="登山探险" value="登山探险" />
          </el-select>
        </el-form-item>

        <el-form-item label="作者" prop="author">
          <el-input v-model="formData.author" placeholder="请输入作者名称" />
        </el-form-item>

        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            action="/api/travel/admin/upload"
            :show-file-list="false"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/jpeg,image/png,image/webp"
          >
            <img v-if="formData.coverImage" :src="formData.coverImage" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">建议上传 800x600 比例的图片，支持 jpg、png 格式，大小不超过 5MB</div>
        </el-form-item>

        <el-form-item label="文章摘要" prop="summary">
          <el-input
            v-model="formData.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入攻略的简短摘要，将显示在列表卡片上（建议50-100字）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="文章正文" prop="content">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="15"
            placeholder="请输入文章正文内容，支持直接输入文本或Markdown格式内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Search, Plus, Picture } from '@element-plus/icons-vue'
import request from '../../utils/request'

// 接口定义
interface Guide {
  id?: number
  title: string
  coverImage: string
  summary: string
  content: string
  author: string
  category: string
  viewCount?: number
  createTime?: string
  updateTime?: string
}

// 列表数据
const loading = ref(false)
const tableData = ref<Guide[]>([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  title: '',
  category: ''
})

// 表单相关
const dialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const uploadHeaders = {
  Authorization: localStorage.getItem('token') || ''
}

// 表单数据初始状态
const initialFormData: Guide = {
  id: undefined,
  title: '',
  coverImage: '',
  summary: '',
  content: '',
  author: '',
  category: ''
}

const formData = reactive<Guide>({ ...initialFormData })

// 表单校验规则
const rules = reactive<FormRules>({
  title: [{ required: true, message: '请输入攻略标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类标签', trigger: 'change' }],
  coverImage: [{ required: true, message: '请上传封面图片', trigger: 'change' }],
  summary: [{ required: true, message: '请输入文章摘要', trigger: 'blur' }],
  content: [{ required: true, message: '请输入文章正文', trigger: 'blur' }]
})

// API 调用
const api = {
  getList: (data: any) => request.post('/travel/admin/guide/list', data) as Promise<any>,
  add: (data: Guide) => request.post('/travel/admin/guide/add', data) as Promise<any>,
  update: (data: Guide) => request.post('/travel/admin/guide/update', data) as Promise<any>,
  delete: (id: number) => request.post(`/travel/admin/guide/delete/${id}`) as Promise<any>
}

// 加载列表数据
const loadData = async () => {
  try {
    loading.value = true
    const res = await api.getList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取数据失败')
    }
  } catch (error) {
    console.error('Failed to load guides:', error)
  } finally {
    loading.value = false
  }
}

// 搜索和分页处理
const handleSearch = () => {
  queryParams.pageNo = 1
  loadData()
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNo = val
  loadData()
}

// 新增/编辑操作
const handleAdd = () => {
  dialogType.value = 'add'
  Object.assign(formData, initialFormData)
  // 清除时间字段
  delete formData.createTime
  delete formData.updateTime
  dialogVisible.value = true
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleEdit = (row: Guide) => {
  dialogType.value = 'edit'
  Object.assign(formData, { ...row })
  // 清除不需要传递的时间字段，由后端自动处理或仅传递需要的字段
  delete formData.createTime
  delete formData.updateTime
  dialogVisible.value = true
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 图片上传处理
const beforeUpload = (file: File) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/webp'
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('上传图片只能是 JPG/PNG/WEBP 格式!')
  }
  if (!isLt5M) {
    ElMessage.error('上传图片大小不能超过 5MB!')
  }
  return isImage && isLt5M
}

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    formData.coverImage = res.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(res.msg || '图片上传失败')
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid, fields) => {
    if (valid) {
      try {
        submitLoading.value = true
        const reqApi = dialogType.value === 'add' ? api.add : api.update
        const res = await reqApi(formData)
        
        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '发布成功' : '更新成功')
          dialogVisible.value = false
          loadData()
        } else {
          ElMessage.error(res.msg || '操作失败')
        }
      } catch (error) {
        console.error('Submit failed:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 删除操作
const handleDelete = (row: Guide) => {
  ElMessageBox.confirm(
    `确定要删除攻略 "${row.title}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const res = await api.delete(row.id!)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        // 如果当前页只有一条数据，删除后回到上一页
        if (tableData.value.length === 1 && queryParams.pageNo > 1) {
          queryParams.pageNo--
        }
        loadData()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      console.error('Delete failed:', error)
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 初始化加载
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.guide-list-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 120px);
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-bar {
  display: flex;
  gap: 15px;
}

.search-input {
  width: 300px;
}

.search-select {
  width: 150px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 20px;
}

/* 上传组件样式 */
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
  border-radius: 6px;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.4;
}
</style>
