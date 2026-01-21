<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import Map from './Map.vue';
import HeaderBar from '@/components/HeaderBar.vue';
import DestinationOverlay from '@/components/DestinationOverlay.vue';
import { ElMessage } from 'element-plus';
import { getUserCity } from '@/api/user';

const router = useRouter();

const activeTab = ref('destination');
const searchKeyword = ref('');
const showDestinationOverlay = ref(false);
const currentDestination = ref('');
const currentFromCity = ref('定位中');

const tabs = [
  { label: '目的地', value: 'destination' },
  { label: '酒店', value: 'hotel' },
  { label: '景点', value: 'scenic' },
  { label: '美食', value: 'food' },
  { label: '机票', value: 'flight' },
  { label: '火车票', value: 'train' },
  { label: '汽车票', value: 'bus' }
];

const handleTabClick = (value: string) => {
  activeTab.value = value;
};

const handleSearch = () => {
  const keyword = searchKeyword.value.trim();
  
  if (!keyword && activeTab.value !== 'destination') {
     ElMessage.warning('请输入搜索关键词');
     return;
  }

  // 根据不同的 Tab 跳转到不同的页面
  switch (activeTab.value) {
    case 'destination':
      if (!keyword) {
        ElMessage.warning('请输入目的地');
        return;
      }
      currentDestination.value = keyword;
      showDestinationOverlay.value = true;
      break;
    case 'scenic':
      router.push({ path: '/scenic', query: { keyword } });
      break;
    case 'hotel':
      router.push({ path: '/hotel', query: { keyword } });
      break;
    case 'food':
      router.push({ path: '/food', query: { keyword } });
      break;
    case 'flight':
    case 'train':
    case 'bus':
      ElMessage.info('票务预订功能正在开发中，敬请期待！');
      break;
    default:
      router.push({ path: '/scenic', query: { keyword } });
  }
};

const fetchCity = async () => {
  try {
    const { city } = await getUserCity()
    currentFromCity.value = city || '上海'
  } catch {
    currentFromCity.value = '上海'
  }
}

// 监听弹窗显示，获取当前位置
import { watch } from 'vue';
watch(showDestinationOverlay, (newVal) => {
  if (newVal) {
    fetchCity();
  }
});
</script>

<template>
  <div class="common-layout">
    <el-container>
      <HeaderBar />
      <el-main class="main-content">
        <div class="search-section">
          <div class="search-box">
            <div class="search-tabs">
              <span 
                v-for="tab in tabs" 
                :key="tab.value"
                :class="{ active: activeTab === tab.value }"
                @click="handleTabClick(tab.value)"
              >
                {{ tab.label }}
              </span>
            </div>
            <div class="search-input">
              <input 
                v-model="searchKeyword"
                type="text" 
                :placeholder="`请输入${tabs.find(t => t.value === activeTab)?.label || ''}名称`" 
                @keyup.enter="handleSearch"
              />
              <button @click="handleSearch">搜索</button>
            </div>
            <div class="hot-search">
              热门搜索：
              <a href="javascript:void(0)" @click="searchKeyword = '承德避暑山庄'; activeTab = 'scenic'; handleSearch()">承德避暑山庄</a>
              <a href="javascript:void(0)" @click="searchKeyword = '野三坡'; activeTab = 'scenic'; handleSearch()">野三坡</a>
              <a href="javascript:void(0)" @click="searchKeyword = '山海关'; activeTab = 'scenic'; handleSearch()">山海关</a>
            </div>
          </div>
          <div class="banner">
            <Map />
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
    
    <DestinationOverlay 
      v-model:visible="showDestinationOverlay"
      :destination="currentDestination"
      :from-city="currentFromCity"
    />
  </div>
</template>

<style scoped>
.common-layout {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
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
