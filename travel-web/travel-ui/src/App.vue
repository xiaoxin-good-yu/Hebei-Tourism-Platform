<script setup lang="ts">
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import FloatingPointsBtn from '@/components/FloatingPointsBtn.vue'
import AiAssistant from '@/components/AiAssistant.vue'

const route = useRoute()

const showFloatingComponents = computed(() => {
  return !['login', 'register', 'reset-password'].includes(route.name as string)
})
</script>

<template>
  <RouterView />
  <FloatingPointsBtn v-if="showFloatingComponents" />
  <AiAssistant v-if="showFloatingComponents" />
</template>

<style scoped>
</style>