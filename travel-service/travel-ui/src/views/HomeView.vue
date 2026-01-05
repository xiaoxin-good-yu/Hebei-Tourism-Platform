<script setup lang="ts">
import { onMounted, ref, onUnmounted } from 'vue';
import { Fold, User, Coin, SwitchButton } from '@element-plus/icons-vue';
import { getUserInfo } from '@/api/user';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRouter } from 'vue-router';

const router = useRouter();

const showMobileMenu = ref(false);

const toggleMobileMenu = () => {
  showMobileMenu.value = !showMobileMenu.value;
};

const goToLogin = () => {
  router.push('/login');
  showMobileMenu.value = false;
};

const goToRegister = () => {
  router.push('/register');
  showMobileMenu.value = false;
};

const goToMyOrders = () => {
  router.push('/myorders');
  showMobileMenu.value = false;
};

const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    localStorage.removeItem('token');
    isLoggedIn.value = false;
    userInfo.value.nickname = '游客';
    userInfo.value.avatar = '@/assets/images/login.jpg';
    ElMessage.success('退出成功');
    showMobileMenu.value = false;
  }).catch(() => {
    // 取消退出
  });
};

const isLoggedIn = ref(false);
const userInfo = ref({
  avatar: '@/assets/images/login.jpg', // 默认头像
  nickname: '游客',
});
const points = ref(0); // 积分状态管理

const checkLoginStatus = async () => {
  const token = localStorage.getItem('token');
  console.log('Token from localStorage:', token); // 确认token是否成功存储

  if (!token) {
    isLoggedIn.value = false;
    localStorage.removeItem('token'); // 确保在没有token时清除可能存在的无效token
    return;
  }

  isLoggedIn.value = true; // 假设token存在，先设置为已登录
  try {
    const res = await getUserInfo();
    console.log('getUserInfo response:', res); // 添加日志
    if (res.code === 200) {
      userInfo.value.nickname = res.data.nickName || '用户';
      userInfo.value.avatar = res.data.avatar || userInfo.value.avatar;
      points.value = res.data.points || 0; // 读取用户积分
    } else {
      ElMessage.error(res.msg || '获取用户信息失败');
      isLoggedIn.value = false;
      localStorage.removeItem('token');
    }
  } catch (error: any) {
    console.error('Error fetching user info:', error); // 添加日志
    ElMessage.error(error.message || '获取用户信息失败');
    isLoggedIn.value = false;
    localStorage.removeItem('token');
  }
};

onMounted(() => {
  checkLoginStatus();
  window.addEventListener('storage', checkLoginStatus);
});

onUnmounted(() => {
  window.removeEventListener('storage', checkLoginStatus);
});
</script>

<template>
  <div class="common-layout">
    <el-container>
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
              <!-- <img src="@/assets/images/1.jpg" alt="travel.com Logo" style="height: 40px;" /> -->
              <span style="font-size: 1.0em; color:rgb(207, 239, 139); text-shadow: 2px 2px 4px rgba(62, 234, 114, 0.51);">河北旅游</span>
            </div>
            <div class="nav">
              <a href="#">首页</a>
              <a href="#">景点</a>
              <a href="#">酒店</a>
              <a href="#">美食</a>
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
      <el-main class="main-content">
        <div class="search-section">
          <div class="search-box">
            <div class="search-tabs">
              <span class="active">门票</span>
              <span>酒店</span>
              <span>景点</span>
              <span>机票</span>
              <span>火车票</span>
              <span>汽车票</span>
            </div>
            <div class="search-input">
              <input type="text" placeholder="请输入目的地、景点、酒店等" />
              <button>搜索</button>
            </div>
            <div class="hot-search">
              热门搜索：
              <a href="#">上海</a>
              <a href="#">北京</a>
              <a href="#">广州</a>
              <a href="#">深圳</a>
            </div>
          </div>
          <div class="banner">
            <img src="@/assets/images/login.jpg" alt="10元度周末" style="object-fit: cover;" />
          </div>
        </div>

        <div class="section hot-destinations">
          <h2>一元景点限时抢购</h2>
          <div class="destination-list">
            <div class="destination-item">
              <img src="@/assets/images/login.jpg" alt="景点1" style="object-fit: cover;" />
              <p>景点名称</p>
              <span>¥1</span>
            </div>
            <div class="destination-item">
              <img src="@/assets/images/login.jpg" alt="景点2" style="object-fit: cover;" />
              <p>景点名称</p>
              <span>¥1</span>
            </div>
            <div class="destination-item">
              <img src="@/assets/images/login.jpg" alt="景点3" style="object-fit: cover;" />
              <p>景点名称</p>
              <span>¥1</span>
            </div>
            <div class="destination-item">
              <img src="@/assets/images/login.jpg" alt="景点4" style="object-fit: cover;" />
              <p>景点名称</p>
              <span>¥1</span>
            </div>
          </div>
        </div>

        <div class="section popular-travel">
          <h2>热门旅游</h2>
          <div class="travel-list">
            <div class="travel-item">
              <img src="@/assets/images/login.jpg" alt="旅游1" style="object-fit: cover;" />
              <p>旅游名称</p>
              <span>¥80</span>
            </div>
            <div class="travel-item">
              <img src="@/assets/images/login.jpg" alt="旅游2" style="object-fit: cover;" />
              <p>旅游名称</p>
              <span>¥120</span>
            </div>
            <div class="travel-item">
              <img src="@/assets/images/login.jpg" alt="旅游3" style="object-fit: cover;" />
              <p>旅游名称</p>
              <span>¥140</span>
            </div>
            <div class="travel-item">
              <img src="@/assets/images/login.jpg" alt="旅游4" style="object-fit: cover;" />
              <p>旅游名称</p>
              <span>¥160</span>
            </div>
          </div>
        </div>

        <div class="section theme-travel">
          <h2>主题旅游</h2>
          <div class="theme-list">
            <div class="theme-item">
              <img src="@/assets/images/login.jpg" alt="主题1" style="object-fit: cover;" />
              <p>主题名称</p>
              <span>¥324</span>
            </div>
            <div class="theme-item">
              <img src="@/assets/images/login.jpg" alt="主题2" style="object-fit: cover;" />
              <p>主题名称</p>
              <span>¥288</span>
            </div>
            <div class="theme-item">
              <img src="@/assets/images/login.jpg" alt="主题3" style="object-fit: cover;" />
              <p>主题名称</p>
              <span>¥315</span>
            </div>
            <div class="theme-item">
              <img src="@/assets/images/login.jpg" alt="主题4" style="object-fit: cover;" />
              <p>主题名称</p>
              <span>¥299</span>
            </div>
          </div>
        </div>

        <div class="section cruise-travel">
          <h2>邮轮旅游</h2>
          <div class="cruise-list">
            <div class="cruise-item">
              <img src="@/assets/images/login.jpg" alt="邮轮1" style="object-fit: cover;" />
              <p>邮轮名称</p>
              <span>¥265</span>
            </div>
            <div class="cruise-item">
              <img src="@/assets/images/login.jpg" alt="邮轮2" style="object-fit: cover;" />
              <p>邮轮名称</p>
              <span>¥365</span>
            </div>
          </div>
        </div>

        <div class="section partners">
          <h2>旅游局合作</h2>
          <div class="partner-list">
            <img src="@/assets/images/login.jpg" alt="Partner1" style="object-fit: cover;" />
            <img src="@/assets/images/login.jpg" alt="Partner2" style="object-fit: cover;" />
            <img src="@/assets/images/login.jpg" alt="Partner3" style="object-fit: cover;" />
            <img src="@/assets/images/login.jpg" alt="Partner4" style="object-fit: cover;" />
            <img src="@/assets/images/login.jpg" alt="Partner5" style="object-fit: cover;" />
          </div>
        </div>
      </el-main>
      <el-footer class="footer">
        <div class="footer-content">
          <div class="footer-links">
            <a href="#">关于我们</a>
            <a href="#">联系我们</a>
            <a href="#">加入我们</a>
            <a href="#">友情链接</a>
          </div>
          <div class="copyright">
            © 2023 LY.com All Rights Reserved.
          </div>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<style scoped>
.common-layout {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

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
  flex-wrap: wrap; /* 允许内容换行 */
  padding: 0 20px; /* 添加内边距 */
  box-sizing: border-box; /* 包含padding在内的宽度 */
}

.mobile-menu-left {
  display: none; /* 默认隐藏 */
}

.logo img {
  height: 40px;
}

.nav {
  display: flex;
  gap: 40px; /* 增加导航项之间的间距 */
}

.nav a {
  color: white;
  text-decoration: none;
  font-size: 16px;
  white-space: nowrap; /* 防止导航项文字换行 */
}

.user-info {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
}

.user-info .el-dropdown {
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}
.user-info .el-dropdown:focus-visible {
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}
.user-info .el-dropdown .el-tooltip__trigger {
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}
.user-info .el-dropdown span {
  color: white !important;
}
.el-dropdown-menu .el-dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-info a {
  color: white;
  text-decoration: none;
  margin-left: 15px;
  font-size: 14px;
  white-space: nowrap;
}

.mobile-menu-dropdown {
  display: none; /* 默认隐藏 */
}

.main-content {
  flex-grow: 1;
  padding: 20px 0;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.search-section {
  width: 100%;
  max-width: 1200px;
  display: flex;
  justify-content: space-between;
  margin-bottom: 30px;
  flex-wrap: wrap; /* 允许内容换行 */
  padding: 0 20px; /* 添加内边距 */
  box-sizing: border-box; /* 包含padding在内的宽度 */
}

.search-box {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  width: 100%; /* 默认占满宽度 */
  flex: 1; /* 允许伸缩 */
  min-width: 300px; /* 最小宽度 */
  box-sizing: border-box;
}

.search-tabs {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.search-tabs span {
  display: inline-block;
  padding: 8px 15px;
  margin-right: 10px;
  margin-bottom: 10px; /* 避免换行时粘连 */
  cursor: pointer;
  border-bottom: 2px solid transparent;
  font-size: 16px;
}

.search-tabs span.active {
  color: #409eff;
  border-color: #409eff;
}

.search-input {
  display: flex;
  margin-top: 20px;
  flex-wrap: wrap; /* 允许搜索框和按钮换行 */
}

.search-input input {
  flex-grow: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px 0 0 4px;
  outline: none;
  font-size: 16px;
  min-width: 150px; /* 确保输入框在小屏幕下不会过小 */
}

.search-input button {
  background-color: #409eff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
  font-size: 16px;
}

.hot-search {
  margin-top: 15px;
  font-size: 14px;
  color: #666;
  display: flex;
  flex-wrap: wrap;
}

.hot-search a {
  color: #666;
  text-decoration: none;
  margin-left: 10px;
  white-space: nowrap;
}

.banner {
  width: 100%; /* 默认占满宽度 */
  max-width: 28%; /* 限制最大宽度 */
  min-width: 250px; /* 最小宽度 */
  border-radius: 8px;
  overflow: hidden;
  margin-left: 20px; /* 与搜索框的间距 */
  box-sizing: border-box;
}

.banner img {
  width: 100%;
  height: auto;
  display: block;
}

.section {
  width: 100%;
  max-width: 1200px;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  box-sizing: border-box; /* 包含padding在内的宽度 */
}

.section h2 {
  font-size: 22px;
  color: #333;
  margin-bottom: 15px;
  border-bottom: 2px solid #eee;
  padding-bottom: 10px;
  text-align: center;
}

.destination-list,
.travel-list,
.theme-list,
.cruise-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  justify-content: center;
}

.destination-item,
.travel-item,
.theme-item,
.cruise-item {
  width: 100%; /* 默认单列 */
  max-width: 220px; /* 限制最大宽度 */
  text-align: center;
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  padding-bottom: 10px;
  box-sizing: border-box;
}

.destination-item img,
.travel-item img,
.theme-item img,
.cruise-item img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  margin-bottom: 10px;
}

.destination-item p,
.travel-item p,
.theme-item p,
.cruise-item p {
  font-size: 16px;
  color: #333;
  margin-bottom: 5px;
}

.destination-item span,
.travel-item span,
.theme-item span,
.cruise-item span {
  font-size: 18px;
  color: #ff5722;
  font-weight: bold;
}

.partner-list {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  gap: 20px;
}

.partner-list img {
  max-height: 50px;
  object-fit: contain;
  border: 1px solid #eee;
  border-radius: 4px;
  padding: 5px;
}

.footer {
  background-color: #333;
  color: white;
  padding: 20px;
  text-align: center;
  display: flex;
  justify-content: center;
  align-items: center;
}

.footer-content {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  box-sizing: border-box;
}

.footer-links {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  margin-bottom: 10px;
}

.footer-links a {
  color: white;
  text-decoration: none;
  margin: 0 10px;
  font-size: 14px;
  white-space: nowrap;
}

.copyright {
  margin-top: 10px;
  font-size: 14px;
  color: #aaa;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-content,
  .search-section,
  .section,
  .footer-content {
    width: 95%;
  }

  .search-section {
    flex-direction: column;
    align-items: center;
  }

  .search-box {
    width: 100%;
    margin-bottom: 20px;
    border-right: none;
    padding-right: 0;
  }

  .banner {
    width: 100%;
    max-width: 600px; /* 调整最大宽度 */
    margin-left: 0;
    margin-top: 20px; /* 调整间距 */
  }
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: row; /* 调整为行布局 */
    justify-content: space-between; /* 两端对齐 */
    flex-wrap: nowrap; /* 不换行 */
    align-items: center; /* 垂直居中 */
  }

  .user-info .pc-only {
    display: none; /* 隐藏PC端导航和特定元素 */
  }

  .nav {
    display: flex; /* 在移动端显示导航 */
    order: 2; /* 导航放到下方 */
    width: 100%;
    margin-top: 10px;
    flex-wrap: nowrap; /* 防止导航项换行 */
    overflow-x: auto; /* 允许水平滚动 */
    justify-content: flex-start; /* 左对齐 */
  }

  .nav a {
    flex-shrink: 0; /* 防止导航项缩小 */
    padding: 5px 10px; /* 调整内边距 */
  }

  .user-info {
    margin-top: 0; /* 移除顶部边距 */
    flex-wrap: nowrap; /* 不换行 */
  }

  .mobile-menu-left {
    display: flex; /* 显示移动端菜单按钮容器 */
    align-items: center;
    order: 3; /* 移动端菜单按钮在右侧 */
  }

  .mobile-menu-dropdown {
    display: block; /* 显示移动端菜单按钮 */
  }

  .mobile-menu-left .el-button {
    background-color: transparent;
    border: none;
    color: white !important;

  }

  .logo {
    order: 1; /* logo 在左侧 */
  }

  .nav {
    order: 2; /* 导航标题在中间 */
    flex-grow: 1; /* 允许导航占据剩余空间 */
    justify-content: center; /* 导航内容居中 */
  }

  .search-input {
    flex-direction: column;
  }

  .search-input input {
    border-radius: 4px;
    margin-bottom: 10px;
  }

  .search-input button {
    border-radius: 4px;
    width: 100%;
  }

  .destination-item,
  .travel-item,
  .theme-item,
  .cruise-item {
    width: calc(50% - 10px); /* 两列布局 */
    max-width: none;
  }

  .partners img {
    width: calc(50% - 10px); /* 两列布局 */
  }

  .section h2 {
    font-size: 18px;
  }

  .destination-item p,
  .travel-item p,
  .theme-item p,
  .cruise-item p {
    font-size: 14px;
  }

  .destination-item span,
  .travel-item span,
  .theme-item span,
  .cruise-item span {
    font-size: 16px;
  }
}

@media (min-width: 769px) {
  .mobile-menu-left,
  .mobile-menu-dropdown {
    display: none; /* PC端隐藏移动端菜单按钮 */
  }
}

@media (max-width: 480px) {
  .login-box,
  .register-box,
  .reset-password-box {
    width: 95%;
    padding: 20px;
  }

  .destination-item,
  .travel-item,
  .theme-item,
  .cruise-item {
    width: 100%; /* 单列布局 */
  }

  .partners img {
    width: 100%; /* 单列布局 */
  }

  .search-tabs span {
    padding: 6px 10px;
    font-size: 14px;
  }

  .hot-search a {
    margin-left: 5px;
  }

  .footer-links a {
    margin: 5px 8px;
  }
}
</style>