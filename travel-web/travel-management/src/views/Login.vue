<template>
  <div class="login-container relative flex items-center justify-center min-h-screen overflow-hidden">
    <!-- 动态背景装饰 -->
    <div class="absolute top-0 left-0 w-full h-full overflow-hidden z-0">
      <div class="absolute -top-40 -right-40 w-96 h-96 bg-blue-400 rounded-full mix-blend-multiply filter blur-3xl opacity-30 animate-blob"></div>
      <div class="absolute top-40 -left-40 w-96 h-96 bg-purple-400 rounded-full mix-blend-multiply filter blur-3xl opacity-30 animate-blob animation-delay-2000"></div>
      <div class="absolute -bottom-40 left-1/2 w-96 h-96 bg-indigo-400 rounded-full mix-blend-multiply filter blur-3xl opacity-30 animate-blob animation-delay-4000"></div>
    </div>

    <!-- 登录框主体 -->
    <div class="login-box relative z-10 bg-white/80 backdrop-blur-xl p-10 rounded-2xl shadow-[0_8px_30px_rgb(0,0,0,0.12)] border border-white/20 w-[420px] transition-all hover:shadow-[0_8px_30px_rgb(0,0,0,0.16)]">
      
      <!-- Logo和标题区域 -->
      <div class="text-center mb-10">
        <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-to-tr from-blue-600 to-indigo-500 mb-4 shadow-lg shadow-blue-500/30">
          <el-icon class="text-3xl text-white"><Monitor /></el-icon>
        </div>
        <h2 class="text-2xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-gray-800 to-gray-600 tracking-tight">河北旅游平台管理端</h2>
        <p class="text-gray-500 text-sm mt-3 font-medium">欢迎回来，请登录您的账号</p>
      </div>

      <!-- 登录表单 -->
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" size="large" class="space-y-6">
        <el-form-item prop="username" class="mb-6">
          <el-input 
            v-model="loginForm.username" 
            placeholder="管理员账号 / 手机号" 
            clearable
            class="custom-input"
          >
            <template #prefix>
              <el-icon class="text-gray-400"><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item prop="password" class="mb-8">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="登录密码" 
            show-password
            @keyup.enter="handleLogin"
            class="custom-input"
          >
            <template #prefix>
              <el-icon class="text-gray-400"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            class="w-full h-12 text-base font-medium rounded-xl shadow-lg shadow-blue-500/30 hover:shadow-blue-500/50 hover:-translate-y-0.5 transition-all duration-300" 
            :loading="loading" 
            @click="handleLogin"
          >
            立即登录
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 底部版权或提示 -->
      <div class="mt-8 text-center text-xs text-gray-400">
        <p>Hebei Tourism Management System © {{ new Date().getFullYear() }}</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { login, getUserInfo } from '../api/admin'

const router = useRouter()
const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入管理员账号(手机号)', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ]
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res: any = await login({
          userMobile: loginForm.username,
          password: loginForm.password
        })
        localStorage.setItem('token', res.data)
        
        // 获取用户信息
        const infoRes: any = await getUserInfo()
        
        ElMessage.success('登录成功')
        localStorage.setItem('userInfo', JSON.stringify({ 
          username: infoRes.data.username || loginForm.username, 
          avatar: infoRes.data.avatar 
        }))
        router.push('/')
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  background-color: #f8fafc;
  background-image: 
    radial-gradient(at 0% 0%, hsla(253,16%,7%,1) 0, transparent 50%), 
    radial-gradient(at 50% 0%, hsla(225,39%,30%,1) 0, transparent 50%), 
    radial-gradient(at 100% 0%, hsla(339,49%,30%,1) 0, transparent 50%);
  background-attachment: fixed;
  background-size: cover;
}

/* 如果不想用太深的背景，可以使用下面的浅色渐变方案替换上面的 .login-container */
.login-container {
  background: linear-gradient(135deg, #e0eafc 0%, #cfdef3 100%);
}

.animate-blob {
  animation: blob 7s infinite;
}

.animation-delay-2000 {
  animation-delay: 2s;
}

.animation-delay-4000 {
  animation-delay: 4s;
}

@keyframes blob {
  0% { transform: translate(0px, 0px) scale(1); }
  33% { transform: translate(30px, -50px) scale(1.1); }
  66% { transform: translate(-20px, 20px) scale(0.9); }
  100% { transform: translate(0px, 0px) scale(1); }
}

/* 深度定制 Element Plus 输入框样式 */
:deep(.custom-input .el-input__wrapper) {
  border-radius: 12px;
  padding: 8px 16px;
  background-color: #f9fafb;
  box-shadow: none !important;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
}

:deep(.custom-input .el-input__wrapper:hover) {
  background-color: #ffffff;
  border-color: #cdd5e0;
}

:deep(.custom-input .el-input__wrapper.is-focus) {
  background-color: #ffffff;
  border-color: #3b82f6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1) !important;
}

:deep(.custom-input .el-input__inner) {
  height: 28px;
}
</style>
