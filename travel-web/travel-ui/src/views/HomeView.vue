<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import HeaderBar from '@/components/HeaderBar.vue';
import DestinationOverlay from '@/components/DestinationOverlay.vue';
import { ElMessage } from 'element-plus';
import { getUserCity } from '@/api/user';
import { getHotViewList, type ViewHotVO } from '@/api/view';
import { getHotHotelList, type HotelHotVO } from '@/api/hotel';
import { getRestaurantHotList, type RestaurantHotVO } from '@/api/food';
import { Search, Location, Picture, Food, OfficeBuilding, ArrowRight } from '@element-plus/icons-vue';
import imgZhengding from '@/assets/images/zhengding.jpg';
import imgDashuhua from '@/assets/images/打树花.jpg';

const router = useRouter();

const activeTab = ref('scenic');
const activeRecommendTab = ref('scenic'); // For recommend tabs
const searchKeyword = ref('');
const showDestinationOverlay = ref(false);
const currentDestination = ref('');
const currentFromCity = ref('定位中');

const tabs = [
  { label: '景点', value: 'scenic', icon: Picture },
  { label: '酒店', value: 'hotel', icon: OfficeBuilding },
  { label: '美食', value: 'food', icon: Food }
];

const handleTabClick = (value: string) => {
  activeTab.value = value;
};

const handleSearch = () => {
  const keyword = searchKeyword.value.trim();
  
  if (!keyword) {
     ElMessage.warning('请输入搜索关键词');
     return;
  }

  // 根据不同的 Tab 跳转到不同的页面
  switch (activeTab.value) {
    case 'scenic':
      router.push({ path: '/scenic', query: { keyword } });
      break;
    case 'hotel':
      router.push({ path: '/hotel', query: { keyword } });
      break;
    case 'food':
      router.push({ path: '/food', query: { keyword } });
      break;
    default:
      router.push({ path: '/scenic', query: { keyword } });
  }
};

const handleThemeClick = (id: number) => {
  // 由于使用了 window.open，某些浏览器可能会拦截，我们改为先 router.resolve，再强制在新标签页打开
  const routeUrl = router.resolve({
    path: `/theme/${id}`
  })
  window.open(routeUrl.href, '_blank')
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

// 热门景点数据
const hotScenics = ref<ViewHotVO[]>([]);

const hotScenicGroups = computed(() => {
  const groups = [];
  const groupSize = 4;
  for (let i = 0; i < hotScenics.value.length; i += groupSize) {
    groups.push(hotScenics.value.slice(i, i + groupSize));
  }
  return groups;
});

const fetchHotScenics = async () => {
  try {
    const res = await getHotViewList();
    if (res.code === 200 && res.data) {
      hotScenics.value = res.data;
    }
  } catch (error) {
    console.error('Failed to fetch hot scenics', error);
  }
};

// 热门酒店数据
const hotHotels = ref<HotelHotVO[]>([]);

const hotHotelGroups = computed(() => {
  const groups = [];
  const groupSize = 4;
  for (let i = 0; i < hotHotels.value.length; i += groupSize) {
    groups.push(hotHotels.value.slice(i, i + groupSize));
  }
  return groups;
});

const fetchHotHotels = async () => {
  try {
    const res = await getHotHotelList();
    if (res.code === 200 && res.data) {
      hotHotels.value = res.data;
    }
  } catch (error) {
    console.error('Failed to fetch hot hotels', error);
  }
};

const hotFoods = ref<RestaurantHotVO[]>([]);

const hotFoodGroups = computed(() => {
  const groups = [];
  const groupSize = 4;
  for (let i = 0; i < hotFoods.value.length; i += groupSize) {
    groups.push(hotFoods.value.slice(i, i + groupSize));
  }
  return groups;
});

const fetchHotFoods = async () => {
  try {
    const res = await getRestaurantHotList();
    if (res.code === 200 && res.data) {
      hotFoods.value = res.data;
    }
  } catch (error) {
    console.error('Failed to fetch hot foods', error);
  }
};

onMounted(() => {
  fetchHotScenics();
  fetchHotHotels();
  fetchHotFoods();
});

const themeTravels = [
  { id: 1, name: '文化古迹', image: imgZhengding, desc: '探寻历史的足迹，感受千年的沧桑' },
  { id: 2, name: '自然生态', image: 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?q=80&w=600&auto=format&fit=crop', desc: '回归大自然，呼吸纯净空气' },
  { id: 3, name: '红色旅游', image: 'https://images.unsplash.com/photo-1555992336-fb0d29498b13?q=80&w=600&auto=format&fit=crop', desc: '追忆峥嵘岁月，传承红色基因' },
  { id: 4, name: '民俗风情', image: imgDashuhua, desc: '体验地道民俗，感受独特魅力' }
];
</script>

<template>
  <div class="common-layout">
    <el-container>
      <HeaderBar />
      
      <!-- Hero Section -->
      <div class="hero-section">
        <div class="hero-overlay"></div>
        <div class="hero-content">
          <h1 class="hero-title">遇见河北，发现不一样的美</h1>
          <p class="hero-subtitle">探索绝美景点、舒适酒店与地道美食</p>
          
          <div class="search-container">
            <div class="search-tabs">
              <div 
                v-for="tab in tabs" 
                :key="tab.value"
                :class="['tab-item', { active: activeTab === tab.value }]"
                @click="handleTabClick(tab.value)"
              >
                <el-icon v-if="tab.icon" class="tab-icon"><component :is="tab.icon" /></el-icon>
                {{ tab.label }}
              </div>
            </div>
            
            <div class="search-box-wrapper">
              <input 
                v-model="searchKeyword"
                type="text" 
                :placeholder="`搜索${tabs.find(t => t.value === activeTab)?.label || ''}名称...`" 
                @keyup.enter="handleSearch"
                class="main-search-input"
              />
              <button @click="handleSearch" class="search-btn">
                <el-icon><Search /></el-icon> 搜索
              </button>
            </div>
            
            <div class="hot-search-links">
              <span>热门搜索：</span>
              <a @click="searchKeyword = '承德避暑山庄'; activeTab = 'scenic'; handleSearch()">承德避暑山庄</a>
              <a @click="searchKeyword = '野三坡'; activeTab = 'scenic'; handleSearch()">野三坡</a>
              <a @click="searchKeyword = '北戴河'; activeTab = 'scenic'; handleSearch()">北戴河</a>
            </div>
          </div>
        </div>
      </div>

      <el-main class="main-content">
        <!-- 推荐板块 -->
        <div class="section-container">
          <div class="section-header">
            <h2>精选推荐</h2>
            <p>为您精心挑选的热门去处</p>
          </div>
          
          <el-tabs v-model="activeRecommendTab" class="recommend-tabs">
            <el-tab-pane label="热门景点" name="scenic">
              <div v-if="activeRecommendTab === 'scenic'">
                <el-carousel trigger="click" height="360px" :interval="3000" indicator-position="outside" arrow="always" :pause-on-hover="false">
                  <el-carousel-item v-for="(group, index) in hotScenicGroups" :key="index">
                    <div class="card-grid">
                      <div v-for="item in group" :key="item.viewId" class="travel-card">
                        <div class="card-image">
                          <img :src="item.imageUrl" :alt="item.viewName" />
                          <div class="card-tag">热门</div>
                        </div>
                        <div class="card-info">
                          <h3>{{ item.viewName }}</h3>
                          <div class="card-bottom">
                            <span class="price">¥{{ item.cost }}<span class="unit">起</span></span>
                            <el-button type="primary" size="small" plain @click="router.push(`/scenic/${item.viewId}`)">查看详情</el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </el-carousel-item>
                </el-carousel>
              </div>
            </el-tab-pane>
            <el-tab-pane label="优选酒店" name="hotel">
              <div v-if="activeRecommendTab === 'hotel'">
                <el-carousel trigger="click" height="360px" :interval="3000" indicator-position="outside" arrow="always" :pause-on-hover="false">
                  <el-carousel-item v-for="(group, index) in hotHotelGroups" :key="index">
                    <div class="card-grid">
                      <div v-for="item in group" :key="item.hotelId" class="travel-card">
                        <div class="card-image">
                          <img :src="item.imageUrl" :alt="item.hotelName" />
                        </div>
                        <div class="card-info">
                          <h3>{{ item.hotelName }}</h3>
                          <div class="card-bottom">
                            <span class="price">¥{{ item.cost }}<span class="unit">/晚</span></span>
                            <el-button type="primary" size="small" plain @click="router.push(`/hotel/${item.hotelId}`)">立即预订</el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </el-carousel-item>
                </el-carousel>
              </div>
            </el-tab-pane>
            <el-tab-pane label="地道美食" name="food">
              <div v-if="activeRecommendTab === 'food'">
                <el-carousel trigger="click" height="360px" :interval="3000" indicator-position="outside" arrow="always" :pause-on-hover="false">
                  <el-carousel-item v-for="(group, index) in hotFoodGroups" :key="index">
                    <div class="card-grid">
                      <div v-for="item in group" :key="item.restaurantId" class="travel-card">
                        <div class="card-image">
                          <img :src="item.imageUrl" :alt="item.restaurantName" />
                        </div>
                        <div class="card-info">
                          <h3>{{ item.restaurantName }}</h3>
                          <div class="card-bottom">
                            <span class="price">¥{{ item.cost }}<span class="unit">/人</span></span>
                            <el-button type="primary" size="small" plain @click="router.push(`/food/${item.restaurantId}`)">探索美味</el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </el-carousel-item>
                </el-carousel>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>

        <!-- 主体化旅游板块 -->
        <div class="section-container bg-light">
          <div class="section-header">
            <h2>多彩河北</h2>
            <p>探索不同主题的旅行体验</p>
          </div>
          
          <div class="theme-grid">
            <div 
              v-for="theme in themeTravels" 
              :key="theme.id" 
              class="theme-card" 
              @click="router.push(`/theme/${theme.id}`)"
            >
              <img :src="theme.image" :alt="theme.name" class="theme-bg" />
              <div class="theme-overlay">
                <h3>{{ theme.name }}</h3>
                <p>{{ theme.desc }}</p>
                <span class="explore-btn">探索主题 <el-icon><ArrowRight /></el-icon></span>
              </div>
            </div>
          </div>
        </div>

        <!-- 合作展示 -->
        <div class="section-container">
          <div class="section-header">
             <h2>合作伙伴</h2>
          </div>
          <div class="partner-logos">
             <!-- 使用 SVG 或文字代替缺失的图片 -->
             <div class="partner-box">河北旅游局</div>
             <div class="partner-box">携程旅行</div>
             <div class="partner-box">去哪儿网</div>
             <div class="partner-box">飞猪旅行</div>
             <div class="partner-box">同程艺龙</div>
          </div>
        </div>

      </el-main>
      
      <el-footer class="footer">
        <div class="footer-content">
          <div class="footer-links">
            <a href="#">关于我们</a>
            <a href="#">联系我们</a>
            <a href="#">加入我们</a>
            <a href="#">服务条款</a>
            <a href="#">隐私政策</a>
          </div>
          <div class="copyright">
            © 2024 河北旅游服务平台 All Rights Reserved.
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
/* 字体导入 - 这里假设使用系统字体，实际项目中可以引入 webfont */
.common-layout {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

/* Hero Section */
.hero-section {
  position: relative;
  height: 500px;
  background-image: url('https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?q=80&w=1200&auto=format&fit=crop'); /* 临时使用外部图片，如果不行则会显示背景色 */
  background-size: cover;
  background-position: center;
  background-color: #409eff; /* 备用色 */
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: white;
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
}

.hero-content {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 900px;
  padding: 0 20px;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.hero-subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
}

/* Search Container */
.search-container {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
}

.search-tabs {
  display: flex;
  justify-content: center;
  gap: 80px;
  margin-bottom: 25px;
  border-bottom: 1px solid rgba(0,0,0,0.05);
  padding-bottom: 15px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #555;
  font-size: 18px;
  font-weight: 500;
  padding-bottom: 8px;
  border-bottom: 3px solid transparent;
  transition: all 0.3s;
}

.tab-icon {
  font-size: 20px;
}

.tab-item:hover, .tab-item.active {
  color: #409eff;
}

.tab-item.active {
  border-bottom-color: #409eff;
}

.search-box-wrapper {
  display: flex;
  height: 50px;
  border: 2px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  transition: border-color 0.3s;
}

.search-box-wrapper:focus-within {
  border-color: #409eff;
}

.main-search-input {
  flex: 1;
  border: none;
  padding: 0 20px;
  font-size: 16px;
  outline: none;
}

.search-btn {
  background: #409eff;
  color: white;
  border: none;
  padding: 0 30px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: background 0.3s;
}

.search-btn:hover {
  background: #66b1ff;
}

.hot-search-links {
  margin-top: 15px;
  font-size: 14px;
  color: #666;
  text-align: left;
}

.hot-search-links a {
  margin-left: 10px;
  cursor: pointer;
  color: #888;
  transition: color 0.2s;
}

.hot-search-links a:hover {
  color: #409eff;
  text-decoration: underline;
}

/* Main Content */
.main-content {
  padding: 0;
  background-color: #f8f9fa;
}

.section-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 20px;
}

.bg-light {
  background-color: white;
  width: 100%;
  max-width: none; /* 让背景色铺满 */
}

.bg-light .theme-grid, .bg-light .section-header {
  max-width: 1200px;
  margin: 0 auto;
}

.section-header {
  text-align: center;
  margin-bottom: 40px;
}

.section-header h2 {
  font-size: 32px;
  color: #333;
  margin-bottom: 10px;
  font-weight: 700;
}

.section-header p {
  color: #888;
  font-size: 16px;
}

/* Cards */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 25px;
  /* Add padding to avoid shadow clipping */
  padding: 15px; 
}

/* Fix for Carousel Ghosting/Stuttering in Tabs */
.el-carousel {
  overflow: hidden;
}

.el-carousel__item {
  will-change: transform;
  backface-visibility: hidden;
  transform: translate3d(0, 0, 0);
  perspective: 1000px;
  -webkit-backface-visibility: hidden;
  -webkit-transform: translate3d(0, 0, 0);
  -webkit-perspective: 1000px;
}

.recommend-tabs .el-tabs__content {
  overflow: hidden; /* Prevent overflow content from bleeding */
}

.travel-card {
  /* ... existing styles ... */
  transform: translateZ(0); /* Force GPU layer */
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.travel-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
}

.card-image {
  height: 180px;
  position: relative;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.travel-card:hover .card-image img {
  transform: scale(1.05);
}

.card-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: #ff5722;
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.card-info {
  padding: 20px;
}

.card-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333;
}

.desc {
  color: #888;
  font-size: 14px;
  margin-bottom: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
}

.price {
  color: #ff5722;
  font-size: 20px;
  font-weight: 700;
}

.unit {
  font-size: 12px;
  color: #999;
  font-weight: normal;
  margin-left: 2px;
}

/* Theme Grid */
.theme-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
  padding: 10px;
}

.theme-card {
  position: relative;
  height: 300px;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
}

.theme-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.theme-card:hover .theme-bg {
  transform: scale(1.05);
}

.theme-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to top, rgba(0,0,0,0.7), transparent);
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 30px;
  color: white;
}

.theme-overlay h3 {
  font-size: 24px;
  margin: 0 0 5px 0;
}

.theme-overlay p {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 15px;
}

.explore-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  font-weight: 600;
  opacity: 0;
  transform: translateY(10px);
  transition: all 0.3s;
}

.theme-card:hover .explore-btn {
  opacity: 1;
  transform: translateY(0);
}

/* Partners */
.partner-logos {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 30px;
  opacity: 0.6;
}

.partner-box {
  padding: 15px 30px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 16px;
  color: #666;
  font-weight: 600;
  user-select: none;
}

/* Footer */
.footer {
  background-color: #2c3e50;
  color: white;
  padding: 40px 0;
}

.footer-content {
  text-align: center;
}

.footer-links {
  margin-bottom: 20px;
}

.footer-links a {
  color: rgba(255,255,255,0.7);
  margin: 0 15px;
  text-decoration: none;
  transition: color 0.2s;
}

.footer-links a:hover {
  color: white;
}

.copyright {
  color: rgba(255,255,255,0.4);
  font-size: 14px;
}

/* Responsive */
@media (max-width: 768px) {
  .hero-title {
    font-size: 32px;
  }
  
  .search-tabs {
    gap: 15px;
    font-size: 14px;
  }
  
  .search-btn {
    padding: 0 15px;
  }
  
  .theme-grid {
    grid-template-columns: 1fr;
  }
  
  .card-grid {
    grid-template-columns: repeat(auto-fill, minmax(100%, 1fr));
  }
}
</style>
