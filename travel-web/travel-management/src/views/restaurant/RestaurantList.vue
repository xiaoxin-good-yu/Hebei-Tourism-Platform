<template>
  <div class="bg-white p-6 rounded-lg shadow-sm">
    <!-- 搜索和操作区域 -->
    <div class="flex justify-between items-center mb-6">
      <div class="flex gap-4">
        <el-input
          v-model="searchQuery.name"
          placeholder="请输入餐厅名称"
          class="w-64"
          clearable
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchQuery.type" placeholder="餐厅类型" clearable class="w-32" @change="handleSearch">
          <el-option label="中餐" value="中餐" />
          <el-option label="西餐" value="西餐" />
          <el-option label="快餐" value="快餐" />
          <el-option label="特色小吃" value="特色小吃" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      <el-button type="primary" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>新增餐厅
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe class="w-full">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="name" label="餐厅名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="type" label="类型" width="120" align="center">
        <template #default="{ row }">
          <el-tag>{{ row.type }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="city" label="所在城市" width="120" />
      <el-table-column prop="avgPrice" label="人均消费" width="120">
        <template #default="{ row }">
          <span class="text-orange-500 font-bold">¥ {{ row.avgPrice }}</span>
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
      :title="dialogType === 'add' ? '新增餐厅' : '编辑餐厅'"
      width="600px"
      destroy-on-close
    >
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="餐厅名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入餐厅名称" />
        </el-form-item>
        <el-form-item label="餐厅类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择类型" class="w-full">
            <el-option label="中餐" value="中餐" />
            <el-option label="西餐" value="西餐" />
            <el-option label="快餐" value="快餐" />
            <el-option label="特色小吃" value="特色小吃" />
          </el-select>
        </el-form-item>
        <el-form-item label="所在城市" prop="city">
          <el-input v-model="formData.city" placeholder="请输入所在城市" />
        </el-form-item>
        <el-form-item label="人均消费" prop="avgPrice">
          <el-input-number v-model="formData.avgPrice" :min="0" :precision="2" :step="10" class="w-full" />
        </el-form-item>
        <el-form-item label="餐厅简介" prop="description">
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
  type: ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loading = ref(false)
const tableData = ref<any[]>([])

const mockData = [
  { id: 1, name: '全聚德烤鸭店', type: '中餐', city: '石家庄市', avgPrice: 150, status: 1, description: '百年老字号，正宗北京烤鸭。' },
  { id: 2, name: '王老吉肉饼', type: '特色小吃', city: '保定市', avgPrice: 30, status: 1, description: '地方特色，外酥里嫩。' },
  { id: 3, name: '米其林西餐厅', type: '西餐', city: '秦皇岛市', avgPrice: 380, status: 1, description: '高端西餐，环境优雅。' }
]

const fetchData = () => {
  loading.value = true
  setTimeout(() => {
    let filtered = mockData
    if (searchQuery.name) {
      filtered = filtered.filter(item => item.name.includes(searchQuery.name))
    }
    if (searchQuery.type) {
      filtered = filtered.filter(item => item.type === searchQuery.type)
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
  type: '',
  city: '',
  avgPrice: 0,
  description: ''
})

const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入餐厅名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择餐厅类型', trigger: 'change' }],
  city: [{ required: true, message: '请输入所在城市', trigger: 'blur' }]
})

const resetForm = () => {
  formData.id = undefined
  formData.name = ''
  formData.type = ''
  formData.city = ''
  formData.avgPrice = 0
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
  ElMessageBox.confirm(`确定要删除餐厅 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    fetchData()
  }).catch(() => {})
}

const handleStatusChange = (row: any) => {
  ElMessage.success(`已${row.status === 1 ? '上架' : '下架'}餐厅: ${row.name}`)
}

onMounted(() => {
  fetchData()
})
</script>
