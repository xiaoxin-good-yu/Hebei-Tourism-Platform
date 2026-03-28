<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { Fold, User, Coin, SwitchButton, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const showMobileMenu = ref(false)
const toggleMobileMenu = () => {
  showMobileMenu.value = !showMobileMenu.value
}

const handleCommand = (command: string) => {
  switch (command) {
    case 'login':
      goToLogin()
      break
    case 'register':
      goToRegister()
      break
    case 'myOrders':
      goToMyOrders()
      break
    case 'logout':
      logout()
      break
    default:
      break
  }
}

const goToLogin = () => {
  router.push('/login')
  showMobileMenu.value = false
}

const goToRegister = () => {
  router.push('/register')
  showMobileMenu.value = false
}

const goToMyOrders = () => {
  router.push('/myorders')
  showMobileMenu.value = false
}

const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    userStore.logout()
    ElMessage.success('退出成功')
    showMobileMenu.value = false
    router.push('/') // Redirect to home or login page after logout
  }).catch(() => {})
}

const isLoggedIn = computed(() => !!userStore.token)
const userInfo = computed(() => userStore.userInfo || {})
const points = computed(() => userInfo.value.points || 0)
const nickname = computed(() => userInfo.value.nickName || '用户')
const avatar = computed(() => userInfo.value.avatar || '') // Avatar might need handling if empty

onMounted(() => {
  // Check/fetch user info if token exists but no user info
  if (userStore.token && !userStore.userInfo) {
    userStore.fetchUserInfo()
  }
})
</script>

<template>
  <el-header class="header">
    <div class="header-content">
      <div class="mobile-menu-left">
        <el-dropdown trigger="click" @command="handleCommand">
          <el-button :icon="Fold" text class="mobile-menu-btn" />
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="home" @click="router.push('/')">首页</el-dropdown-item>
              <el-dropdown-item command="scenic" @click="router.push('/scenic')">景点</el-dropdown-item>
              <el-dropdown-item command="hotel" @click="router.push('/hotel')">酒店</el-dropdown-item>
              <el-dropdown-item command="food" @click="router.push('/food')">美食</el-dropdown-item>
              <el-dropdown-item divided />
              <template v-if="isLoggedIn">
                <el-dropdown-item command="myOrders">我的订单</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </template>
              <template v-else>
                <el-dropdown-item command="login">登录</el-dropdown-item>
                <el-dropdown-item command="register">注册</el-dropdown-item>
              </template>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
      
      <div class="logo-wrapper" @click="router.push('/')">
        <span class="logo-text">河北旅游</span>
      </div>

      <div class="nav-wrapper">
        <div class="nav-items">
          <a href="javascript:void(0)" @click="router.push('/')" :class="{ active: router.currentRoute.value.path === '/' }">首页</a>
          <a href="javascript:void(0)" @click="router.push('/scenic')" :class="{ active: router.currentRoute.value.path.includes('/scenic') }">景点</a>
          <a href="javascript:void(0)" @click="router.push('/hotel')" :class="{ active: router.currentRoute.value.path.includes('/hotel') }">酒店</a>
          <a href="javascript:void(0)" @click="router.push('/food')" :class="{ active: router.currentRoute.value.path.includes('/food') }">美食</a>
          <el-dropdown trigger="hover" popper-class="more-dropdown">
            <a href="javascript:void(0)" class="more-link" :class="{ active: ['/guide', '/about-us'].includes(router.currentRoute.value.path) }">更多 <el-icon class="el-icon--right"><ArrowDown /></el-icon></a>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/guide')">旅游攻略</el-dropdown-item>
                <el-dropdown-item @click="router.push('/about-us')">关于我们</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <div class="user-info">
        <div class="user-actions">

          <template v-if="isLoggedIn">
            <a href="javascript:void(0)" @click="goToMyOrders" class="action-link">我的订单</a>
            <div class="vertical-divider"></div>
            <el-dropdown trigger="hover" popper-class="user-dropdown">
              <div class="user-profile">
                <el-avatar :src="avatar" :size="32" class="user-avatar"></el-avatar>
                <span class="username">{{ nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/personal-info')">
                    <el-icon><User /></el-icon>个人信息
                  </el-dropdown-item>
                  <el-dropdown-item disabled>
                    <el-icon><Coin /></el-icon>积分: {{ points }}
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <a href="javascript:void(0)" class="action-link">我的订单</a>
            <div class="vertical-divider"></div>
            <a href="javascript:void(0)" @click="goToLogin" class="auth-link login-link">登录</a>
            <a href="javascript:void(0)" @click="goToRegister" class="auth-btn register-btn">注册</a>
          </template>
        </div>
      </div>
    </div>
  </el-header>
</template>

<style scoped>
.header {
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  color: #333;
  height: 64px;
  padding: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  width: 100%;
  max-width: 1200px;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 24px;
  box-sizing: border-box;
}

/* Mobile Menu */
.mobile-menu-left { display: none; }
.mobile-menu-btn { font-size: 20px; color: #333; }

/* Logo */
.logo-wrapper {
  cursor: pointer;
  display: flex;
  align-items: center;
  margin-right: 48px;
  flex-shrink: 0;
}

.logo-text {
  font-family: "STXingkai", "Huawen Xingkai", "Xingkai SC", "KaiTi", "Ma Shan Zheng", cursive, serif;
  font-size: 32px;
  background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: bold;
  letter-spacing: 2px;
  transition: all 0.3s ease;
  text-shadow: 0 2px 4px rgba(24, 144, 255, 0.1);
}

.logo-wrapper:hover .logo-text {
  transform: scale(1.02);
  filter: brightness(1.1);
}

/* Navigation */
.nav-wrapper {
  flex: 1;
  display: flex;
  justify-content: center; /* Center navigation */
  margin: 0 20px;
}

.nav-items {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(243, 244, 246, 0.6);
  padding: 4px;
  border-radius: 24px;
}

.nav-items a:not(.more-link) {
  color: #606266;
  text-decoration: none;
  font-size: 15px;
  padding: 6px 20px;
  border-radius: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 500;
  white-space: nowrap;
}

.nav-items a:not(.more-link):hover {
  color: #1890ff;
  background: rgba(255, 255, 255, 0.8);
}

.nav-items a.active {
  color: #fff;
  background: #1890ff;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(24, 144, 255, 0.25);
}

.more-link {
  color: #606266;
  text-decoration: none;
  font-size: 14px;
  padding: 6px 12px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 2px;
  transition: all 0.3s;
}

.more-link:hover, .more-link.active {
  color: #1890ff;
  background: rgba(255, 255, 255, 0.8);
  font-weight: 600;
}

/* User Info */
.user-info {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.action-link {
  color: #606266;
  text-decoration: none;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: all 0.3s;
  padding: 6px 12px;
  border-radius: 18px;
}

.action-link:hover {
  color: #1890ff;
  background-color: rgba(24, 144, 255, 0.08);
}

.vertical-divider {
  width: 1px;
  height: 16px;
  background: #dcdfe6;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 24px;
  transition: all 0.3s;
  background: rgba(243, 244, 246, 0.5);
  border: 1px solid transparent;
}

.user-profile:hover {
  background: #fff;
  border-color: #dcdfe6;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.user-avatar {
  border: 2px solid #fff;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.user-profile:hover .user-avatar {
  transform: scale(1.1);
}

.username {
  color: #333;
  font-size: 14px;
  font-weight: 600;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* Auth Buttons */
.auth-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.auth-link {
  color: #606266;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
  padding: 8px 16px;
  border-radius: 20px;
}

.auth-link:hover {
  color: #1890ff;
  background-color: rgba(24, 144, 255, 0.08);
}

.register-btn {
  text-decoration: none;
  font-size: 14px;
  padding: 8px 24px;
  border-radius: 20px;
  transition: all 0.3s;
  font-weight: 600;
  background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%);
  color: white;
  box-shadow: 0 4px 10px rgba(24, 144, 255, 0.3);
  border: none;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(24, 144, 255, 0.4);
  filter: brightness(1.1);
}

/* Responsive */
@media (max-width: 768px) {
  .header-content { padding: 0 16px; justify-content: space-between; }
  .mobile-menu-left { display: block; }
  .nav-wrapper { display: none; }
  .logo-wrapper { margin-right: 0; }
  .logo-text { font-size: 24px; }
  .pc-only { display: none; }
  .user-info { gap: 8px; }
  .username { display: none; }
}
</style>
