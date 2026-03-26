<template>
  <div class="bg-white p-6 rounded-lg shadow-sm">
    <!-- 搜索和操作区域 -->
    <div class="flex justify-between items-center mb-6">
      <div class="flex gap-4">
        <el-input
          v-model="searchQuery.name"
          placeholder="请输入景点名称"
          class="w-64"
          clearable
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-cascader
          v-model="searchQuery.adCode"
          :options="cityOptions"
          :props="{ expandTrigger: 'hover', value: 'adcode', label: 'name', children: 'districts', emitPath: false, checkStrictly: true }"
          placeholder="请选择城市/区县"
          clearable
          class="w-48"
          @change="handleSearch"
        />
        <el-select v-model="searchQuery.category" placeholder="景点类别" clearable class="w-40" @change="handleSearch">
          <el-option label="公园乐园" :value="1" />
          <el-option label="动植物园" :value="2" />
          <el-option label="风景名胜" :value="3" />
          <el-option label="海滩" :value="4" />
          <el-option label="滑雪场" :value="5" />
          <el-option label="展览馆" :value="6" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      <el-button type="primary" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon>新增景点
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe class="w-full">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="name" label="景点名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="category" label="景点类别" width="120" align="center">
        <template #default="{ row }">
          <el-tag :type="getCategoryType(row.category)">
            {{ getCategoryName(row.category) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="cityName" label="所在城市" width="120" align="center" />
      <el-table-column prop="adName" label="所在区县" width="120" align="center" />
      <el-table-column prop="cost" label="人均消费" width="120" align="center">
        <template #default="{ row }">
          <span class="text-orange-500 font-bold">¥ {{ row.cost }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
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

    <!-- 新增/编辑/详情弹窗 -->
    <el-dialog
      :title="dialogType === 'add' ? '新增景点' : dialogType === 'edit' ? '编辑景点' : '景点详情'"
      v-model="dialogVisible"
      width="700px"
      top="5vh"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px" class="pr-6" :disabled="dialogType === 'detail'">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="景点名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入景点名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="景点类别" prop="category">
              <el-select v-model="formData.category" placeholder="请选择景点类别" class="w-full">
                <el-option label="公园乐园" :value="1" />
                <el-option label="动植物园" :value="2" />
                <el-option label="风景名胜" :value="3" />
                <el-option label="海滩" :value="4" />
                <el-option label="滑雪场" :value="5" />
                <el-option label="展览馆" :value="6" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在城市" prop="cityName">
              <el-input v-model="formData.cityName" placeholder="如：保定市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在区县" prop="adName">
              <el-input v-model="formData.adName" placeholder="如：涞水县" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经纬度" prop="location">
              <el-input v-model="formData.location" placeholder="如：116.404,39.915" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="tel">
              <el-input v-model="formData.tel" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入详细地址" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="人均消费" prop="cost">
              <el-input-number v-model="formData.cost" :min="0" :precision="2" :step="10" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开放时间" prop="openTimeWeek">
              <el-input v-model="formData.openTimeWeek" placeholder="如：周一至周日 08:00-18:00" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="景点主图" prop="imageUrl">
          <el-upload
            v-model:file-list="fileList"
            action="#"
            list-type="picture-card"
            :http-request="handleUpload"
            :on-preview="handlePictureCardPreview"
            :on-remove="handleRemove"
            :on-change="handleChange"
            accept="image/*"
            :limit="9"
            :disabled="dialogType === 'detail'"
            :class="{ 'hide-upload': dialogType === 'detail' }"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <el-dialog v-model="dialogImageVisible" append-to-body title="图片预览">
            <img :src="dialogImageUrl" alt="Preview Image" class="w-full" />
          </el-dialog>
        </el-form-item>

        <el-form-item label="景点介绍" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="4" placeholder="请输入景点详细介绍" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">{{ dialogType === 'detail' ? '关闭' : '取消' }}</el-button>
          <el-button v-if="dialogType !== 'detail'" type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadUserFile, UploadRequestOptions, UploadFile } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { queryViewList, getViewDetail, uploadFile, updateView, addView, deleteView } from '../../api/admin'
import { HEBEI_CITIES } from '../../../../travel-ui/src/constants/cities'

// 将用户端定义的 HEBEI_CITIES 转换为 Cascader 需要的格式
const cityOptions = HEBEI_CITIES

// 搜索参数
const searchQuery = reactive({
  name: '',
  adCode: '',
  category: '' as number | ''
})

// 分页参数
const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表格数据
const loading = ref(false)
const tableData = ref<any[]>([])

const getCategoryName = (category: number) => {
  const map: Record<number, string> = {
    1: '公园乐园',
    2: '动植物园',
    3: '风景名胜',
    4: '海滩',
    5: '滑雪场',
    6: '展览馆'
  }
  return map[category] || '未知'
}

const getCategoryType = (category: number) => {
  const map: Record<number, string> = {
    1: 'success',
    2: 'warning',
    3: 'primary',
    4: 'info',
    5: 'default',
    6: 'danger'
  }
  return map[category] || 'default'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res: any = await queryViewList({
      pageNo: page.current,
      pageSize: page.size,
      name: searchQuery.name || undefined,
      adCode: searchQuery.adCode || undefined,
      category: searchQuery.category === '' ? undefined : searchQuery.category
    })
    if (res.code === 200) {
      tableData.value = res.data.viewVOList || res.data.records || res.data.list || []
      page.total = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取景点列表失败')
    }
  } catch (error) {
    console.error('获取景点列表失败', error)
    ElMessage.error('获取景点列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.current = 1
  fetchData()
}

// 弹窗表单
const dialogVisible = ref(false)
const dialogType = ref<'add' | 'edit' | 'detail'>('add')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const fileList = ref<UploadUserFile[]>([])
const dialogImageUrl = ref('')
const dialogImageVisible = ref(false)

const formData = reactive({
  id: undefined as number | undefined,
  name: '',
  location: '',
  cityName: '',
  adName: '',
  address: '',
  openTimeWeek: '',
  tel: '',
  cost: 0,
  imageUrl: '',
  category: 1,
  description: ''
})

const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入景点名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择景点类别', trigger: 'change' }],
  cityName: [{ required: true, message: '请输入所在城市', trigger: 'blur' }],
  cost: [{ required: true, message: '请输入人均消费', trigger: 'blur' }]
})

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  Object.assign(formData, {
    id: undefined,
    name: '',
    location: '',
    cityName: '',
    adName: '',
    address: '',
    openTimeWeek: '',
    tel: '',
    cost: 0,
    imageUrl: '',
    category: 1,
    description: ''
  })
  fileList.value = []
}

const handleUpload = async (options: UploadRequestOptions) => {
  try {
    const res: any = await uploadFile(options.file)
    if (res.code === 200 && res.data) {
      const file = fileList.value.find(f => f.uid === options.file.uid)
      if (file) {
        file.url = res.data
        file.status = 'success'
      }
      options.onSuccess(res.data)
    } else {
      ElMessage.error(res.msg || '上传图片失败')
      options.onError(new Error(res.msg) as any)
    }
  } catch (error) {
    console.error('上传图片异常', error)
    ElMessage.error('上传图片异常')
    options.onError(error as any)
  }
}

const handlePictureCardPreview = (uploadFile: UploadFile) => {
  dialogImageUrl.value = uploadFile.url!
  dialogImageVisible.value = true
}

const handleRemove = (uploadFile: UploadFile) => {
  fileList.value = fileList.value.filter(file => file.uid !== uploadFile.uid)
}

const handleChange = (_uploadFile: UploadFile, uploadFiles: UploadUserFile[]) => {
  fileList.value = uploadFiles
}

const handleAdd = () => {
  dialogType.value = 'add'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row: any) => {
  try {
    const res: any = await getViewDetail(row.id)
    if (res.code === 200 && res.data) {
      dialogType.value = 'edit'
      
      if (res.data.imageUrl) {
        fileList.value = res.data.imageUrl.split(',').map((url: string, index: number) => ({
          name: `image-${index}`,
          url: url,
          status: 'success',
          uid: Date.now() + index
        }))
      } else {
        fileList.value = []
      }

      Object.assign(formData, {
        id: row.id,
        name: res.data.name,
        location: res.data.location || '',
        cityName: res.data.cityName || '',
        adName: res.data.adName || '',
        address: res.data.address || '',
        openTimeWeek: res.data.openTimeWeek || '',
        tel: res.data.tel || '',
        cost: res.data.cost || 0,
        imageUrl: res.data.imageUrl || '',
        category: res.data.category || 1,
        description: res.data.description || ''
      })
      dialogVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取景点详情失败')
    }
  } catch (error) {
    console.error('获取景点详情异常', error)
    ElMessage.error('获取景点详情异常，请稍后重试')
  }
}

const handleDetail = async (row: any) => {
  try {
    const res: any = await getViewDetail(row.id)
    if (res.code === 200 && res.data) {
      dialogType.value = 'detail'
      
      if (res.data.imageUrl) {
        fileList.value = res.data.imageUrl.split(',').map((url: string, index: number) => ({
          name: `image-${index}`,
          url: url,
          status: 'success',
          uid: Date.now() + index
        }))
      } else {
        fileList.value = []
      }

      Object.assign(formData, {
        id: row.id,
        name: res.data.name,
        location: res.data.location || '',
        cityName: res.data.cityName || '',
        adName: res.data.adName || '',
        address: res.data.address || '',
        openTimeWeek: res.data.openTimeWeek || '',
        tel: res.data.tel || '',
        cost: res.data.cost || 0,
        imageUrl: res.data.imageUrl || '',
        category: res.data.category || 1,
        description: res.data.description || ''
      })
      dialogVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取景点详情失败')
    }
  } catch (error) {
    console.error('获取景点详情异常', error)
    ElMessage.error('获取景点详情异常，请稍后重试')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  // 更新 imageUrl
  formData.imageUrl = fileList.value
    .filter(file => file.status === 'success' && file.url)
    .map(file => file.url)
    .join(',')

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (dialogType.value === 'edit') {
          const res: any = await updateView(formData)
          if (res.code === 200) {
            ElMessage.success('修改成功')
            dialogVisible.value = false
            fetchData()
          } else {
            ElMessage.error(res.msg || '修改失败')
          }
        } else {
          const res: any = await addView(formData)
          if (res.code === 200) {
            ElMessage.success('添加成功')
            dialogVisible.value = false
            fetchData()
          } else {
            ElMessage.error(res.msg || '添加失败')
          }
        }
      } catch (error) {
        console.error('保存景点异常', error)
        ElMessage.error('保存景点异常，请稍后重试')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除景点 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res: any = await deleteView(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchData()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除景点异常', error)
      ElMessage.error('删除景点异常')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
:deep(.hide-upload .el-upload--picture-card) {
  display: none;
}
</style>
