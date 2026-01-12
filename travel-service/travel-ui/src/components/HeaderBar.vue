<script setup lang="ts">
import { onMounted, ref, onUnmounted } from 'vue'
import { Fold, User, Coin, SwitchButton } from '@element-plus/icons-vue'
import { getUserInfo } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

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
    localStorage.removeItem('token')
    isLoggedIn.value = false
    userInfo.value.nickname = '游客'
    userInfo.value.avatar = '@/assets/images/login.jpg'
    ElMessage.success('退出成功')
    showMobileMenu.value = false
  }).catch(() => {})
}

const isLoggedIn = ref(false)
const userInfo = ref({
  avatar: '@/assets/images/login.jpg',
  nickname: '游客',
})
const points = ref(0)

const checkLoginStatus = async () => {
  const token = localStorage.getItem('token')

  if (!token) {
    isLoggedIn.value = false
    localStorage.removeItem('token')
    return
  }

  isLoggedIn.value = true
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      userInfo.value.nickname = res.data.nickName || '用户'
      userInfo.value.avatar = res.data.avatar || userInfo.value.avatar
      points.value = res.data.points || 0
    } else {
      ElMessage.error(res.msg || '获取用户信息失败')
      isLoggedIn.value = false
      localStorage.removeItem('token')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取用户信息失败')
    isLoggedIn.value = false
    localStorage.removeItem('token')
  }
}

onMounted(() => {
  checkLoginStatus()
  window.addEventListener('storage', checkLoginStatus)
})

onUnmounted(() => {
  window.removeEventListener('storage', checkLoginStatus)
})
</script>

<template>
  <el-header class="header">
    <div class="header-content">
      <div class="mobile-menu-left">
        <el-dropdown trigger="click" @command="handleCommand">
          <el-button :icon="Fold" @click="toggleMobileMenu" />
          <template #dropdown>
            <el-dropdown-menu>
              <template v-if="isLoggedIn">
                <el-dropdown-item command="myOrders">我的订单</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </template>
              <template v-else>
                <el-dropdown-item command="login">登录</el-dropdown-item>
                <el-dropdown-item command="register">注册</el-dropdown-item>
                <el-dropdown-item command="myOrders">我的订单</el-dropdown-item>
              </template>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
      <div class="logo">
        <span style="font-size: 1.0em; color:rgb(207, 239, 139); text-shadow: 2px 2px 4px rgba(62, 234, 114, 0.51);">河北旅游</span>
      </div>
      <div class="nav">
        <a href="#" @click="router.push('/')">首页</a>
        <a href="#" @click="router.push('/scenic')">景点</a>
        <a href="#" @click="router.push('/hotel')">酒店</a>
        <a href="#" @click="router.push('/food')">美食</a>
        <a href="#">更多</a>
      </div>
      <div class="user-info">
        <template v-if="isLoggedIn">
          <el-dropdown trigger="hover">
            <div style="display: flex; align-items: center; gap: 8px; cursor: pointer;">
              <el-avatar :src="userInfo.avatar" size="small"></el-avatar>
              <span>{{ userInfo.nickname }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/personal-info')">
                  <User size="14" />个人信息
                </el-dropdown-item>
                <el-dropdown-item disabled>
                  <Coin size="14" />积分: {{ points }}
                </el-dropdown-item>
                <el-dropdown-item @click="logout">
                  <SwitchButton size="14" />退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <a href="#" @click="goToMyOrders" class="pc-only">我的订单</a>
          <a href="#" class="pc-only">手机版</a>
        </template>
        <template v-else>
          <a href="#" @click="goToLogin" class="pc-only">登录</a>
          <a href="#" @click="goToRegister" class="pc-only">注册</a>
          <a href="#" @click="goToMyOrders" class="pc-only">我的订单</a>
          <a href="#" class="pc-only">手机版</a>
        </template>
      </div>
    </div>
  </el-header>
</template>

<style scoped>
.header {
  background-color: #333;
  color: white;
  padding: 10px 20px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.header-content {
  width: 100%;
  max-width: 1200px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  padding: 0 20px;
  box-sizing: border-box;
}
.mobile-menu-left { display: none; }
.logo img { height: 40px; }
.nav { display: flex; gap: 40px; }
.nav a {
  color: white;
  text-decoration: none;
  font-size: 16px;
  white-space: nowrap;
}
.user-info {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
}
.user-info .el-dropdown,
.user-info .el-dropdown:focus-visible,
.user-info .el-dropdown .el-tooltip__trigger {
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}
.user-info .el-dropdown span { color: white !important; }
.el-dropdown-menu .el-dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
}
.user-info a,
.user-info a:link,
.user-info a:visited,
.user-info a:hover,
.user-info a:active {
  color: white;
  text-decoration: none;
  margin-left: 15px;
  font-size: 14px;
  white-space: nowrap;
}
.nav a:link,
.nav a:visited,
.nav a:hover,
.nav a:active {
  color: white;
  text-decoration: none;
}
@media (min-width: 769px) {
  .mobile-menu-left { display: none; }
}
</style>
