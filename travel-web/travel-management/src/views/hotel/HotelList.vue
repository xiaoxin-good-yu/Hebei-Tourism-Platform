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
        <el-cascader
          v-model="searchQuery.adCode"
          :options="cityOptions"
          :props="{ value: 'adcode', label: 'name', children: 'districts', checkStrictly: true, emitPath: false }"
          placeholder="请选择城市/区县"
          clearable
          class="w-48"
          @change="handleSearch"
        />
        <el-select v-model="searchQuery.brand" placeholder="酒店品牌" clearable class="w-32" @change="handleSearch">
          <el-option label="汉庭酒店" :value="1" />
          <el-option label="如家酒店" :value="2" />
          <el-option label="维也纳酒店" :value="3" />
          <el-option label="全季酒店" :value="4" />
          <el-option label="格林豪泰酒店" :value="5" />
          <el-option label="七天连锁酒店" :value="6" />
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
      <el-table-column prop="brand" label="所属品牌" width="120" align="center">
        <template #default="{ row }">
          <el-tag :type="getBrandTagType(row.brand)">{{ getBrandName(row.brand) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="cityName" label="所在城市" width="120" />
      <el-table-column prop="adName" label="所在区县" width="120" />
      <el-table-column prop="minPrice" label="起步价格" width="120">
        <template #default="{ row }">
          <span class="text-orange-500 font-bold">¥ {{ row.minPrice || 0 }}</span>起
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
      :title="dialogType === 'add' ? '新增酒店' : dialogType === 'edit' ? '编辑酒店' : '酒店详情'"
      width="700px"
      top="5vh"
      destroy-on-close
    >
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px" :disabled="dialogType === 'detail'">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="酒店名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入酒店名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属品牌" prop="brand">
              <el-select v-model="formData.brand" placeholder="请选择酒店品牌" class="w-full">
                <el-option label="汉庭酒店" :value="1" />
                <el-option label="如家酒店" :value="2" />
                <el-option label="维也纳酒店" :value="3" />
                <el-option label="全季酒店" :value="4" />
                <el-option label="格林豪泰酒店" :value="5" />
                <el-option label="七天连锁酒店" :value="6" />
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
            <el-form-item label="起步价格" prop="minPrice">
              <el-input-number v-model="formData.minPrice" :min="0" :precision="2" :step="50" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="formData.address" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="酒店坐标" prop="location">
              <el-input v-model="formData.location" placeholder="请输入酒店坐标(如:116.40,39.90)" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="营业时间" prop="opentimeWeek">
              <el-input v-model="formData.opentimeWeek" placeholder="请输入营业时间(如:全天)" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="酒店特色" prop="characteristic">
          <el-input v-model="formData.characteristic" placeholder="请输入酒店特色，多个以逗号分隔" />
        </el-form-item>

        <el-form-item label="酒店主图" prop="imageUrl">
          <el-upload
            v-model:file-list="fileList"
            action="#"
            list-type="picture-card"
            :http-request="handleUpload"
            :on-preview="handlePictureCardPreview"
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

        <el-form-item label="酒店简介" prop="description">
          <el-input type="textarea" v-model="formData.description" :rows="4" placeholder="请输入酒店详细介绍" />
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
import { queryHotelList, getHotelDetail, addHotel, updateHotel, deleteHotel, uploadFile } from '../../api/admin'
import { HEBEI_CITIES } from '../../../../travel-ui/src/constants/cities'

// 将用户端定义的 HEBEI_CITIES 转换为 Cascader 需要的格式
const cityOptions = HEBEI_CITIES

// 搜索参数
const searchQuery = reactive({
  name: '',
  brand: undefined as number | undefined,
  adCode: ''
})

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loading = ref(false)
const tableData = ref<any[]>([])

const getBrandName = (brand: number) => {
  const brandMap: Record<number, string> = {
    1: '汉庭酒店',
    2: '如家酒店',
    3: '维也纳酒店',
    4: '全季酒店',
    5: '格林豪泰酒店',
    6: '七天连锁酒店'
  }
  return brandMap[brand] || '其他品牌'
}

const getBrandTagType = (brand: number) => {
  const typeMap: Record<number, string> = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'danger',
    5: 'info',
    6: ''
  }
  return typeMap[brand] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res: any = await queryHotelList({
      pageNo: page.current,
      pageSize: page.size,
      name: searchQuery.name,
      brand: searchQuery.brand,
      adCode: searchQuery.adCode
    })
    if (res.code === 200 && res.data) {
      tableData.value = res.data.list || []
      page.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取酒店列表异常', error)
    ElMessage.error('获取酒店列表异常')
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
  brand: 1,
  characteristic: '',
  opentimeWeek: '',
  rating: '3.0',
  cost: 0,
  imageUrl: '',
  description: '',
  minPrice: 0,
  star: 3
})

const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入酒店名称', trigger: 'blur' }],
  cityName: [{ required: true, message: '请输入所在城市', trigger: 'blur' }],
  minPrice: [{ required: true, message: '请输入起步价格', trigger: 'blur' }]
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
    brand: 1,
    characteristic: '',
    opentimeWeek: '',
    rating: '3.0',
    cost: 0,
    imageUrl: '',
    description: '',
    minPrice: 0,
    star: 3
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

const handleAdd = () => {
  dialogType.value = 'add'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row: any) => {
  try {
    const res: any = await getHotelDetail(row.id)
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
      // 确保 id 存在（如果详情没返回，用 row 的）
      if (!formData.id) formData.id = row.id
      
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取酒店详情异常', error)
    ElMessage.error('获取酒店详情异常')
  }
}

const handleDetail = async (row: any) => {
  try {
    const res: any = await getHotelDetail(row.id)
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
      // 确保 id 存在（如果详情没返回，用 row 的）
      if (!formData.id) formData.id = row.id
      
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取酒店详情异常', error)
    ElMessage.error('获取酒店详情异常')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  formData.imageUrl = fileList.value
    .filter(file => file.status === 'success' && file.url)
    .map(file => file.url)
    .join(',')

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const res: any = dialogType.value === 'edit' 
          ? await updateHotel(formData)
          : await addHotel(formData)
          
        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '修改成功')
          dialogVisible.value = false
          fetchData()
        } else {
          ElMessage.error(res.msg || '操作失败')
        }
      } catch (error) {
        console.error('提交酒店异常', error)
        ElMessage.error('提交异常')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除酒店 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res: any = await deleteHotel(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchData()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除酒店异常', error)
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
