<template>
  <transition name="fade">
    <div v-show="isVisible" class="floating-points-container" @click="handleClick">
      <div class="gift-wrapper">
        <div class="lid"></div>
        <div class="coins">
          <div class="coin c1">¥</div>
          <div class="coin c2">¥</div>
          <div class="coin c3">¥</div>
        </div>
        <div class="box">
          <div class="ribbon-vertical"></div>
          <div class="ribbon-horizontal"></div>
        </div>
      </div>
      <div class="label-tag">积分好礼</div>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

// 允许显示的路由路径
const allowedPaths = ['/', '/scenic', '/hotel', '/food']

const isVisible = computed(() => {
  return allowedPaths.includes(route.path)
})

const handleClick = () => {
  router.push('/points')
}
</script>

<style scoped>
.floating-points-container {
  position: fixed;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 9999;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: float 3s ease-in-out infinite;
}

.floating-points-container:hover {
  animation-play-state: paused;
  transform: translateY(-50%) scale(1.05);
}

.gift-wrapper {
  position: relative;
  width: 60px;
  height: 60px;
}

/* 纯CSS绘制简易礼物盒与金币 */
.box {
  position: absolute;
  bottom: 0;
  width: 100%;
  height: 45px;
  background: #f56c6c;
  border-radius: 4px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.2);
  overflow: hidden;
}

.lid {
  position: absolute;
  top: 5px;
  left: -5%;
  width: 110%;
  height: 15px;
  background: #f56c6c;
  border-radius: 4px;
  z-index: 2;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

.ribbon-vertical {
  position: absolute;
  left: 50%;
  top: 0;
  bottom: 0;
  width: 10px;
  background: #ffd700;
  transform: translateX(-50%);
}

.ribbon-horizontal {
  position: absolute;
  top: 40%;
  left: 0;
  right: 0;
  height: 10px;
  background: #ffd700;
}

/* 金币装饰 */
.coins {
  position: absolute;
  top: -10px;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
}

.coin {
  position: absolute;
  width: 16px;
  height: 16px;
  background: #ffd700;
  border-radius: 50%;
  color: #e6a23c;
  font-size: 10px;
  font-weight: bold;
  display: flex;
  justify-content: center;
  align-items: center;
  border: 1px solid #e6a23c;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  animation: pop 2s infinite;
}

.c1 { left: 10px; top: 0; animation-delay: 0s; }
.c2 { left: 35px; top: 5px; animation-delay: 0.5s; }
.c3 { left: 22px; top: -10px; animation-delay: 1s; }

.label-tag {
  margin-top: 5px;
  background: #ff4400;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: bold;
  box-shadow: 0 2px 5px rgba(0,0,0,0.2);
}

@keyframes float {
  0%, 100% { transform: translateY(-50%); }
  50% { transform: translateY(-55%); }
}

@keyframes pop {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
