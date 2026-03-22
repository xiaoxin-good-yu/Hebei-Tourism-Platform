<template>
  <div class="bg-white p-6 rounded-lg shadow-sm">
    <!-- 搜索和操作区域 -->
    <div class="flex justify-between items-center mb-6">
      <div class="flex gap-4">
        <el-input
          v-model="searchQuery.name"
          placeholder="请输入酒店名称"
          class="w-64"
          clearable
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchQuery.star" placeholder="酒店星级" clearable class="w-32" @change="handleSearch">
          <el-option label="五星级" value="5" />
          <el-option label="四星级" value="4" />
          <el-option label="三星级" value="3" />
          <el-option label="经济型" value="2" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      <el-button type="primary" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>新增酒店
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe class="w-full">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="name" label="酒店名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="star" label="星级" width="120" align="center">
        <template #default="{ row }">
          <el-rate v-model="row.star" disabled text-color="#ff9900" />
        </template>
      </el-table-column>
      <el-table-column prop="city" label="所在城市" width="120" />
      <el-table-column prop="price" label="起步价格" width="120">
        <template #default="{ row }">
          <span class="text-orange-500 font-bold">¥ {{ row.price }}</span>起
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增酒店' : '编辑酒店'"
      width="600px"
      destroy-on-close
    >
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="酒店名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入酒店名称" />
        </el-form-item>
        <el-form-item label="酒店星级" prop="star">
          <el-rate v-model="formData.star" class="mt-2" />
        </el-form-item>
        <el-form-item label="所在城市" prop="city">
          <el-input v-model="formData.city" placeholder="请输入所在城市" />
        </el-form-item>
        <el-form-item label="起步价格" prop="price">
          <el-input-number v-model="formData.price" :min="0" :precision="2" :step="50" class="w-full" />
        </el-form-item>
        <el-form-item label="酒店简介" prop="description">
          <el-input type="textarea" v-model="formData.description" rows="4" placeholder="请输入简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

const searchQuery = reactive({
  name: '',
  star: ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loading = ref(false)
const tableData = ref<any[]>([])

const mockData = [
  { id: 1, name: '石家庄希尔顿酒店', star: 5, city: '石家庄市', price: 680, status: 1, description: '位于市中心，交通便利，设施豪华。' },
  { id: 2, name: '秦皇岛香格里拉大酒店', star: 5, city: '秦皇岛市', price: 880, status: 1, description: '海景房，私人沙滩，休闲度假首选。' },
  { id: 3, name: '承德如家快捷酒店', star: 2, city: '承德市', price: 150, status: 1, description: '经济实惠，干净整洁。' }
]

const fetchData = () => {
  loading.value = true
  setTimeout(() => {
    let filtered = mockData
    if (searchQuery.name) {
      filtered = filtered.filter(item => item.name.includes(searchQuery.name))
    }
    if (searchQuery.star) {
      filtered = filtered.filter(item => item.star.toString() === searchQuery.star)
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

const dialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const formData = reactive({
  id: undefined as number | undefined,
  name: '',
  star: 3,
  city: '',
  price: 0,
  description: ''
})

const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入酒店名称', trigger: 'blur' }],
  city: [{ required: true, message: '请输入所在城市', trigger: 'blur' }],
  price: [{ required: true, message: '请输入起步价格', trigger: 'blur' }]
})

const resetForm = () => {
  formData.id = undefined
  formData.name = ''
  formData.star = 3
  formData.city = ''
  formData.price = 0
  formData.description = ''
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleAdd = () => {
  dialogType.value = 'add'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate((valid) => {
    if (valid) {
      submitLoading.value = true
      setTimeout(() => {
        ElMessage.success(dialogType.value === 'add' ? '添加成功' : '修改成功')
        dialogVisible.value = false
        submitLoading.value = false
        fetchData()
      }, 500)
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除酒店 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    fetchData()
  }).catch(() => {})
}

const handleStatusChange = (row: any) => {
  ElMessage.success(`已${row.status === 1 ? '上架' : '下架'}酒店: ${row.name}`)
}

onMounted(() => {
  fetchData()
})
</script>
