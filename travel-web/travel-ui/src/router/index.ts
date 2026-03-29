import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
    component: () => import('../views/HomeView.vue')
  },
  {
      path: '/scenic',
      name: 'scenic',
      component: () => import('../views/ScenicView.vue')
    },
    {
      path: '/scenic/:id',
      name: 'scenic-detail',
      component: () => import('../views/ScenicDetailView.vue')
    },
    {
      path: '/hotel',
      name: 'hotel',
      component: () => import('../views/HotelView.vue')
    },
    {
      path: '/hotel/map',
      name: 'hotel-map',
      component: () => import('../views/HotelMapView.vue')
    },
    {
      path: '/hotel/:id',
      name: 'hotel-detail',
      component: () => import('../views/HotelDetailView.vue')
    },
    {
      path: '/food',
      name: 'food',
      component: () => import('../views/FoodView.vue')
    },
    {
      path: '/food/:id',
      name: 'food-detail',
      component: () => import('../views/RestaurantDetailView.vue')
    },
    {
      path: '/points',
      name: 'points',
      component: () => import('../views/PointsView.vue')
    },
    {
      path: '/points/goods/:id',
      name: 'PointsGoodsDetail',
      component: () => import('../views/PointsGoodsDetail.vue')
    },
    {
      path: '/myorders',
      name: 'my-orders',
      component: () => import('../views/MyOrdersView.vue')
    },
    {
      path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue')
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/RegisterView.vue')
  },
  {
    path: '/personal-info',
    name: 'personal-info',
    component: () => import('../views/PersonalInfoView.vue')
  },
    {
      path: '/reset-password',
      name: 'reset-password',
      component: () => import('../views/ResetPasswordView.vue')
    },
    {
      path: '/guide',
      name: 'guide',
      component: () => import('../views/GuideView.vue')
    },
    {
      path: '/guide/:id',
      name: 'guide-detail',
      component: () => import('../views/GuideDetail.vue')
    },
    {
      path: '/attraction-map',
      name: 'attraction-map',
      component: () => import('../views/AttractionMapView.vue')
    },
    {
      path: '/about-us',
      name: 'about-us',
      component: () => import('../views/AboutUsView.vue')
    },
    {
      path: '/theme/:id',
      name: 'theme-detail',
      component: () => import('../views/ThemeDetailView.vue'),
      // 取消之前的 standalone，恢复正常的页面挂载结构
    }
  ]
})

import { useUserStore } from '@/stores/user';

// 路由白名单（无需登录即可访问的页面）
const whiteList = ['home', 'login', 'register', 'scenic', 'scenic-detail', 'hotel', 'hotel-detail', 'hotel-map', 'food', 'food-detail', 'points', 'reset-password', 'guide', 'guide-detail', 'attraction-map', 'about-us', 'theme-detail']

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore();
  const token = userStore.token;
  
  // 如果已登录
  if (token) {
    if (to.name === 'login' || to.name === 'register') {
      // 已登录状态下访问登录/注册页，重定向到首页
      next('/')
    } else {
        // Ensure user info is loaded
        if (!userStore.userInfo) {
            await userStore.fetchUserInfo();
        }
        next()
    }
  } else {
    // 未登录
    if (to.name && whiteList.includes(to.name as string)) {
      // 在白名单内，直接放行
      next()
    } else {
      // 不在白名单内，重定向到登录页
      next({ path: '/login', query: { redirect: to.fullPath } })
    }
  }
})

export default router
