<template>
  <div class="bg-white p-6 rounded-lg shadow-sm">
    <!-- 搜索和操作区域 -->
    <div class="flex justify-between items-center mb-6">
      <div class="flex gap-4">
        <el-input
          v-model="searchQuery.name"
          placeholder="请输入商品名称"
          class="w-64"
          clearable
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchQuery.type" placeholder="商品类型" clearable class="w-32" @change="handleSearch">
          <el-option label="优惠券" :value="1" />
          <el-option label="实物商品" :value="2" />
          <el-option label="虚拟商品" :value="3" />
        </el-select>
        <el-select v-model="searchQuery.status" placeholder="状态" clearable class="w-32" @change="handleSearch">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      <el-button type="primary" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>新增商品
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe class="w-full">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="name" label="商品名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="type" label="商品类型" width="120" align="center">
        <template #default="{ row }">
          <el-tag :type="row.type === 1 ? 'success' : row.type === 2 ? 'warning' : 'info'">
            {{ row.type === 1 ? '优惠券' : row.type === 2 ? '实物商品' : '虚拟商品' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="所需积分" width="120" align="center">
        <template #default="{ row }">
          <span class="text-blue-500 font-bold">{{ row.points }} 积分</span>
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存数量" width="100" align="center" />
      <el-table-column prop="exchangeCount" label="兑换数量" width="100" align="center" />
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
      :title="dialogType === 'add' ? '新增商品' : '编辑商品'"
      width="500px"
      destroy-on-close
    >
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品图片" prop="image">
          <el-input v-model="formData.image" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="商品标签" prop="tag">
          <el-input v-model="formData.tag" placeholder="请输入商品标签" />
        </el-form-item>
        <el-form-item label="所需积分" prop="points">
          <el-input-number v-model="formData.points" :min="1" :step="100" class="w-full" />
        </el-form-item>
        <el-form-item label="商品类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择商品类型">
            <el-option label="优惠券" :value="1" />
            <el-option label="实物商品" :value="2" />
            <el-option label="虚拟商品" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="formData.stock" :min="0" :step="10" class="w-full" />
        </el-form-item>
        <el-form-item label="商品简介" prop="description">
          <el-input type="textarea" v-model="formData.description" rows="3" placeholder="请输入简介" />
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
import { queryGoodsList, updateGoodsStatus, updateGoods, getGoodsDetail, addGoods, deleteGoods } from '../../api/admin'

const searchQuery = reactive({
  name: '',
  type: '' as number | '',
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
    const res: any = await queryGoodsList({
      pageNo: page.current,
      pageSize: page.size,
      name: searchQuery.name || undefined,
      type: searchQuery.type === '' ? undefined : searchQuery.type,
      status: searchQuery.status === '' ? undefined : searchQuery.status
    })
    if (res.code === 200) {
      tableData.value = res.data.goodsVOList || res.data.records || res.data.list || []
      page.total = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取商品列表失败')
    }
  } catch (error) {
    console.error('获取商品列表失败', error)
    ElMessage.error('获取商品列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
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
  image: '',
  points: 100,
  type: 1,
  tag: '',
  stock: 100,
  description: ''
})

const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择商品类型', trigger: 'change' }],
  points: [{ required: true, message: '请输入所需积分', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }]
})

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  Object.assign(formData, {
    id: undefined,
    name: '',
    image: '',
    points: 100,
    type: 1,
    tag: '',
    stock: 100,
    description: ''
  })
}

const handleAdd = () => {
  dialogType.value = 'add'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row: any) => {
  try {
    const res: any = await getGoodsDetail(row.id)
    if (res.code === 200 && res.data) {
      dialogType.value = 'edit'
      Object.assign(formData, {
        id: res.data.id,
        name: res.data.name,
        image: res.data.image || '',
        points: res.data.points,
        type: res.data.type || 1,
        tag: res.data.tag || '',
        stock: res.data.stock,
        description: res.data.description || ''
      })
      dialogVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取商品详情失败')
    }
  } catch (error) {
    console.error('获取商品详情异常', error)
    ElMessage.error('获取商品详情异常，请稍后重试')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      if (dialogType.value === 'edit') {
        try {
          const res: any = await updateGoods(formData)
          if (res.code === 200) {
            ElMessage.success('商品信息更新成功')
            dialogVisible.value = false
            fetchData() // 刷新列表
          } else {
            ElMessage.error(res.msg || '商品信息更新失败')
          }
        } catch (error) {
          console.error('商品信息更新失败', error)
          ElMessage.error('商品信息更新失败，请稍后重试')
        } finally {
          submitLoading.value = false
        }
      } else {
        try {
          const res: any = await addGoods(formData)
          if (res.code === 200) {
            ElMessage.success('新增商品成功')
            dialogVisible.value = false
            fetchData() // 刷新列表
          } else {
            ElMessage.error(res.msg || '新增商品失败')
          }
        } catch (error) {
          console.error('新增商品失败', error)
          ElMessage.error('新增商品失败，请稍后重试')
        } finally {
          submitLoading.value = false
        }
      }
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除商品 "${row.name}" 吗？此操作不可恢复！`, '删除警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res: any = await deleteGoods(row.id)
      if (res.code === 200) {
        ElMessage.success('商品删除成功')
        // 如果当前页只有一条数据且不是第一页，则删除后跳到前一页
        if (tableData.value.length === 1 && page.current > 1) {
          page.current -= 1
        }
        fetchData() // 刷新列表
      } else {
        ElMessage.error(res.msg || '商品删除失败')
      }
    } catch (error) {
      console.error('删除商品失败', error)
      ElMessage.error('删除商品失败，请稍后重试')
    }
  }).catch(() => {})
}

const handleStatusChange = async (row: any) => {
  try {
    const res: any = await updateGoodsStatus(row.id, row.status)
    if (res.code === 200) {
      ElMessage.success(`已${row.status === 1 ? '上架' : '下架'}商品: ${row.name}`)
    } else {
      // 恢复开关状态
      row.status = row.status === 1 ? 0 : 1
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    // 恢复开关状态
    row.status = row.status === 1 ? 0 : 1
    console.error('更新商品状态失败', error)
    ElMessage.error('更新商品状态失败，请稍后重试')
  }
}

onMounted(() => {
  fetchData()
})
</script>
