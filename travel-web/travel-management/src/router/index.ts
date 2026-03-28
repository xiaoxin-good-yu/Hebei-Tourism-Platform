import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue')
    },
    {
      path: '/',
      component: Layout,
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('../views/Dashboard.vue'),
          meta: { title: '首页数据监控' }
        },
        {
          path: 'attractions',
          name: 'Attractions',
          component: () => import('../views/attraction/AttractionList.vue'),
          meta: { title: '景点管理' }
        },
        {
          path: 'hotels',
          name: 'Hotels',
          component: () => import('../views/hotel/HotelList.vue'),
          meta: { title: '酒店管理' }
        },
        {
          path: 'restaurants',
          name: 'Restaurants',
          component: () => import('../views/restaurant/RestaurantList.vue'),
          meta: { title: '餐厅管理' }
        },
        {
          path: 'comments',
          name: 'Comments',
          component: () => import('../views/comment/CommentList.vue'),
          meta: { title: '评论审核' }
        },
        {
          path: 'guide',
          name: 'GuideList',
          component: () => import('../views/guide/GuideList.vue'),
          meta: { title: '攻略管理' }
        },
        {
          path: 'mall',
          name: 'Mall',
          component: () => import('../views/mall/MallList.vue'),
          meta: { title: '积分商城管理' }
        },
        {
          path: 'knowledge',
          name: 'Knowledge',
          component: () => import('../views/knowledge/KnowledgeBase.vue'),
          meta: { title: 'AI知识库管理' }
        }
      ]
    }
  ]
})

// 简单的路由守卫
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
