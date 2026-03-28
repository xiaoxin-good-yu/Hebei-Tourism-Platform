<template>
  <div class="knowledge-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="title"><el-icon><Reading /></el-icon> AI 知识库管理 (RAG)</span>
          <div class="header-actions">
            <el-tooltip content="将数据库中最新的景点、酒店、餐厅数据同步到 AI 向量库中" placement="top">
              <el-button type="primary" :icon="Refresh" @click="handleRefreshKnowledge" :loading="refreshing">
                同步本地数据到知识库
              </el-button>
            </el-tooltip>
          </div>
        </div>
      </template>

      <div class="content-body">
        <div class="info-section">
          <h3><el-icon><InfoFilled /></el-icon> 知识库说明</h3>
          <p>
            AI 智能助手的回答质量依赖于向量知识库中的数据。当您在后台修改了景点、酒店或餐厅信息后，
            请点击右上角的<strong>"同步本地数据到知识库"</strong>按钮，以确保 AI 能获取到最新数据。
          </p>
          <p>
            您也可以通过下方上传功能，导入外部的旅游攻略、政策文档等（支持 TXT、Markdown 和 PDF 格式），
            扩充 AI 的知识面。
          </p>
        </div>

        <el-divider />

        <div class="upload-section">
          <h3><el-icon><Upload /></el-icon> 导入外部资料</h3>
          <el-upload
            class="upload-demo"
            drag
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :show-file-list="false"
            accept=".txt,.md,.pdf"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              拖拽文件到此处，或 <em>点击选择文件</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 TXT, Markdown, PDF 文件，单个文件不超过 5MB
              </div>
            </template>
          </el-upload>

          <!-- 待上传文件列表 -->
          <div v-if="selectedFile" class="file-preview">
            <div class="file-info">
              <el-icon class="file-icon"><Document /></el-icon>
              <span class="file-name">{{ selectedFile.name }}</span>
              <span class="file-size">({{ (selectedFile.size / 1024 / 1024).toFixed(2) }} MB)</span>
            </div>
            <div class="file-actions">
              <el-button type="danger" link @click="removeFile">移除</el-button>
              <el-button type="success" :loading="uploading" @click="submitUpload">
                开始导入到知识库
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { 
  Reading, Refresh, InfoFilled, Upload, UploadFilled, Document 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { refreshKnowledgeBase, uploadKnowledgeFile } from '../../api/admin'
import type { UploadFile } from 'element-plus'

const refreshing = ref(false)
const uploading = ref(false)
const selectedFile = ref<File | null>(null)

const handleRefreshKnowledge = async () => {
  ElMessageBox.confirm(
    '此操作将读取数据库中所有景点、酒店和餐厅数据，并生成向量存入知识库，这可能需要一些时间，是否继续？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      refreshing.value = true
      await refreshKnowledgeBase()
      ElMessage.success('知识库数据同步成功！')
    } catch (error: any) {
      ElMessage.error(error.message || '同步失败，请重试')
    } finally {
      refreshing.value = false
    }
  }).catch(() => {})
}

const handleFileChange = (uploadFile: UploadFile) => {
  if (!uploadFile.raw) return
  
  const file = uploadFile.raw
  const isValidType = file.name.endsWith('.txt') || file.name.endsWith('.md') || file.name.endsWith('.pdf')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isValidType) {
    ElMessage.error('只支持上传 TXT, Markdown, PDF 格式的文件!')
    return
  }
  if (!isLt5M) {
    ElMessage.error('文件大小不能超过 5MB!')
    return
  }

  selectedFile.value = file
}

const removeFile = () => {
  selectedFile.value = null
}

const submitUpload = async () => {
  if (!selectedFile.value) return

  try {
    uploading.value = true
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    
    await uploadKnowledgeFile(formData)
    ElMessage.success('外部资料导入知识库成功！')
    selectedFile.value = null
  } catch (error: any) {
    ElMessage.error(error.message || '文件导入失败')
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.knowledge-container {
  padding: 0;
}

.box-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.content-body {
  padding: 10px;
}

.info-section {
  background-color: #f0f9eb;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  color: #606266;
  line-height: 1.6;
}

.info-section h3 {
  color: #67c23a;
  margin-top: 0;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.upload-section {
  margin-top: 30px;
}

.upload-section h3 {
  margin-bottom: 20px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-preview {
  margin-top: 20px;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid #ebeef5;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.file-icon {
  font-size: 24px;
  color: #909399;
}

.file-name {
  font-weight: 500;
  color: #303133;
}

.file-size {
  color: #909399;
  font-size: 14px;
}

.file-actions {
  display: flex;
  gap: 12px;
}
</style>