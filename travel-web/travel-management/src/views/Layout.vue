<template>
  <el-container class="h-screen w-full flex">
    <!-- Sidebar -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="transition-all duration-300 bg-gray-900 overflow-hidden">
      <div class="h-16 flex items-center justify-center text-white font-bold text-xl tracking-wider truncate px-4 bg-gray-900 border-b border-gray-800">
        <span v-if="!isCollapse">河北旅游管理平台</span>
        <span v-else>HB</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="border-none !bg-gray-900"
        background-color="#111827"
        text-color="#9ca3af"
        active-text-color="#ffffff"
        :collapse="isCollapse"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon>
          <template #title>数据监控</template>
        </el-menu-item>
        
        <el-sub-menu index="data">
          <template #title>
            <el-icon><Menu /></el-icon>
            <span>数据管理</span>
          </template>
          <el-menu-item index="/attractions">
            <el-icon><Location /></el-icon>
            <template #title>景点管理</template>
          </el-menu-item>
          <el-menu-item index="/hotels">
            <el-icon><House /></el-icon>
            <template #title>酒店管理</template>
          </el-menu-item>
          <el-menu-item index="/restaurants">
            <el-icon><Food /></el-icon>
            <template #title>餐厅管理</template>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/comments">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>评论审核</template>
        </el-menu-item>
        
        <el-menu-item index="/guide">
          <el-icon><Notebook /></el-icon>
          <template #title>攻略管理</template>
        </el-menu-item>

        <el-menu-item index="/mall">
          <el-icon><Goods /></el-icon>
          <template #title>积分商城管理</template>
        </el-menu-item>

        <el-menu-item index="/knowledge">
          <el-icon><Reading /></el-icon>
          <template #title>AI知识库管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- Main Content -->
    <el-container class="flex flex-col flex-1 min-w-0 bg-gray-50">
      <!-- Header -->
      <el-header class="h-16 bg-white border-b flex items-center justify-between px-6 shrink-0 shadow-sm z-10">
        <div class="flex items-center">
          <el-icon 
            class="text-xl cursor-pointer hover:text-blue-500 transition-colors"
            @click="toggleCollapse"
          >
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          
          <el-breadcrumb class="ml-6" separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRouteName !== '首页数据监控'">{{ currentRouteName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="flex items-center gap-4">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="flex items-center cursor-pointer hover:text-blue-500 transition-colors">
              <el-avatar :size="32" class="mr-2 bg-blue-500" :src="userInfo.avatar">
                <el-icon v-if="!userInfo.avatar"><UserFilled /></el-icon>
              </el-avatar>
              <span class="text-sm font-medium">{{ userInfo.username || '管理员' }}</span>
              <el-icon class="ml-1"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout" class="text-red-500">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- Main Router View -->
      <el-main class="flex-1 overflow-x-hidden overflow-y-auto bg-gray-50 p-6">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  DataLine,
  Menu,
  Location,
  House,
  Food,
  ChatDotRound,
  Notebook,
  Goods,
  Reading,
  Fold,
  Expand,
  UserFilled,
  ArrowDown
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)

const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

const activeMenu = computed(() => route.path)
const currentRouteName = computed(() => route.meta.title as string)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}
</script>

<style>
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s ease;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

.el-menu-item.is-active {
  background-color: #1f2937 !important;
  position: relative;
}

.el-menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background-color: #3b82f6;
}
</style>
