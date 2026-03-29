<script setup lang="ts">
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import FloatingPointsBtn from '@/components/FloatingPointsBtn.vue'
import AiAssistant from '@/components/AiAssistant.vue'

const route = useRoute()

// 判断是否是需要隐藏悬浮组件的独立页面
const isStandalone = computed(() => {
  return route.meta?.standalone === true
})

// 仅在明确不需要显示的页面隐藏（如登录注册），以及独立页面隐藏
const showFloatingComponents = computed(() => {
  return !['login', 'register', 'reset-password'].includes(route.name as string) && !isStandalone.value
})
</script>

<template>
  <!-- 直接将 RouterView 作为根节点，不包裹任何可能带有相对定位的 div -->
  <RouterView :key="route.fullPath" />
  
  <!-- 全局悬浮组件独立放置 -->
  <FloatingPointsBtn v-if="showFloatingComponents" />
  <AiAssistant v-if="showFloatingComponents" />
</template>

<style>
/* 移除所有可能限制子元素全屏的包装器样式 */
body, html {
  margin: 0;
  padding: 0;
  width: 100%;
  min-height: 100vh;
}
</style>