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
        <el-cascader
          v-model="searchQuery.adCode"
          :options="cityOptions"
          :props="{ expandTrigger: 'hover', value: 'adcode', label: 'name', children: 'districts', emitPath: false, checkStrictly: true }"
          placeholder="请选择城市/区县"
          clearable
          class="w-48"
          @change="handleSearch"
        />
        <el-select v-model="searchQuery.category" placeholder="餐厅类型" clearable class="w-32" @change="handleSearch">
          <el-option label="地方菜" :value="1" />
          <el-option label="烧烤" :value="2" />
          <el-option label="火锅" :value="3" />
          <el-option label="西餐" :value="4" />
          <el-option label="快餐" :value="5" />
          <el-option label="自助" :value="6" />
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
      <el-table-column prop="category" label="类型" width="120" align="center">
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
          <span class="text-orange-500 font-bold">¥ {{ row.cost || 0 }}</span>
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
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增餐厅' : dialogType === 'edit' ? '编辑餐厅' : '餐厅详情'"
      width="700px"
      top="5vh"
      destroy-on-close
    >
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px" :disabled="dialogType === 'detail'">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="餐厅名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入餐厅名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="餐厅类型" prop="category">
              <el-select v-model="formData.category" placeholder="请选择类型" class="w-full">
                <el-option label="地方菜" :value="1" />
                <el-option label="烧烤" :value="2" />
                <el-option label="火锅" :value="3" />
                <el-option label="西餐" :value="4" />
                <el-option label="快餐" :value="5" />
                <el-option label="自助" :value="6" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在城市" prop="cityName">
              <el-input v-model="formData.cityName" placeholder="请输入所在城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在区县" prop="adName">
              <el-input v-model="formData.adName" placeholder="请输入所在区县" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="餐厅坐标" prop="location">
              <el-input v-model="formData.location" placeholder="如：116.40,39.90" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="tel">
              <el-input v-model="formData.tel" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="人均消费" prop="cost">
              <el-input-number v-model="formData.cost" :min="0" :precision="2" :step="10" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="营业时间" prop="openTimeWeek">
              <el-input v-model="formData.openTimeWeek" placeholder="如：周一至周日" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="特色标签" prop="tag">
          <el-input v-model="formData.tag" placeholder="请输入特色标签，多个逗号分隔" />
        </el-form-item>
        <el-form-item label="主图照片" prop="imageUrl">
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
import { queryRestaurantList, getRestaurantDetail, updateRestaurant, addRestaurant, deleteRestaurant, uploadFile } from '../../api/admin'
import { HEBEI_CITIES } from '../../../../travel-ui/src/constants/cities'

const cityOptions = HEBEI_CITIES

const searchQuery = reactive({
  name: '',
  adCode: '',
  category: '' as number | ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loading = ref(false)
const tableData = ref<any[]>([])

const getCategoryName = (category: number) => {
  const map: Record<number, string> = {
    1: '地方菜',
    2: '烧烤',
    3: '火锅',
    4: '西餐',
    5: '快餐',
    6: '自助'
  }
  return map[category] || '未知'
}

const getCategoryType = (category: number) => {
  const map: Record<number, string> = {
    1: 'success',
    2: 'warning',
    3: 'danger',
    4: 'primary',
    5: 'info',
    6: 'default'
  }
  return map[category] || 'default'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res: any = await queryRestaurantList({
      pageNo: page.current,
      pageSize: page.size,
      name: searchQuery.name || undefined,
      adCode: searchQuery.adCode || undefined,
      category: searchQuery.category === '' ? undefined : searchQuery.category
    })
    if (res.code === 200 && res.data) {
      tableData.value = res.data.list || []
      page.total = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取餐厅列表失败')
    }
  } catch (error) {
    console.error('获取餐厅列表异常', error)
    ElMessage.error('获取餐厅列表异常，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.current = 1
  fetchData()
}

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
  category: undefined as number | undefined,
  cityName: '',
  adName: '',
  location: '',
  tel: '',
  cost: 0,
  openTimeWeek: '',
  address: '',
  tag: '',
  imageUrl: ''
})

const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入餐厅名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择餐厅类型', trigger: 'change' }],
  cityName: [{ required: true, message: '请输入所在城市', trigger: 'blur' }]
})

const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    name: '',
    category: undefined,
    cityName: '',
    adName: '',
    location: '',
    tel: '',
    cost: 0,
    openTimeWeek: '',
    address: '',
    tag: '',
    imageUrl: ''
  })
  fileList.value = []
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleUpload = async (options: UploadRequestOptions) => {
  try {
    const res: any = await uploadFile(options.file)
    if (res.code === 200 && res.data) {
      // 替换刚才在 handleChange 中被组件自动推入的那个本地对象的 url
      const fileIndex = fileList.value.findIndex(f => f.uid === options.file.uid)
      if (fileIndex !== -1) {
        fileList.value[fileIndex].url = res.data
        fileList.value[fileIndex].status = 'success'
      } else {
        fileList.value.push({
          name: options.file.name,
          url: res.data,
          status: 'success',
          uid: options.file.uid
        })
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
    const res: any = await getRestaurantDetail(row.id)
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

      Object.assign(formData, res.data)
      formData.id = row.id
      dialogVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取餐厅详情失败')
    }
  } catch (error) {
    console.error('获取餐厅详情异常', error)
    ElMessage.error('获取餐厅详情异常，请稍后重试')
  }
}

const handleDetail = async (row: any) => {
  try {
    const res: any = await getRestaurantDetail(row.id)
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

      Object.assign(formData, res.data)
      formData.id = row.id
      dialogVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取餐厅详情失败')
    }
  } catch (error) {
    console.error('获取餐厅详情异常', error)
    ElMessage.error('获取餐厅详情异常，请稍后重试')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  formData.imageUrl = fileList.value
    .filter(file => file.url) // 只保留有 url 的
    .map(file => file.url)
    .join(',')

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (dialogType.value === 'edit') {
          const res: any = await updateRestaurant(formData)
          if (res.code === 200) {
            ElMessage.success('修改成功')
            dialogVisible.value = false
            fetchData()
          } else {
            ElMessage.error(res.msg || '修改失败')
          }
        } else {
          const res: any = await addRestaurant(formData)
          if (res.code === 200) {
            ElMessage.success('添加成功')
            dialogVisible.value = false
            fetchData()
          } else {
            ElMessage.error(res.msg || '添加失败')
          }
        }
      } catch (error) {
        console.error('保存餐厅异常', error)
        ElMessage.error('保存餐厅异常，请稍后重试')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除餐厅 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res: any = await deleteRestaurant(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchData()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除餐厅异常', error)
      ElMessage.error('删除异常')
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
