<template>
  <div class="points-container" @click="goPoints">
    <div class="gift-box">
      <div class="lid"></div>
      <div class="box"></div>
      <div class="ribbon-vertical"></div>
      <div class="ribbon-horizontal"></div>
    </div>
    <span class="points-text">积分好礼</span>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goPoints = () => {
  router.push('/points')
}
</script>

<style scoped>
.points-container {
  position: fixed;
  bottom: 50%;
  left: 20px;
  transform: translateY(50%);
  z-index: 9998;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: transform 0.3s;
}

.points-container:hover {
  transform: translateY(calc(50% - 5px));
}

.gift-box {
  width: 50px;
  height: 50px;
  position: relative;
  background: #ff5e62;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(255, 94, 98, 0.4);
  animation: bounce-gift 2s infinite ease-in-out;
}

.lid {
  position: absolute;
  top: -8px;
  left: -2px;
  width: 54px;
  height: 12px;
  background: #ff9966;
  border-radius: 4px;
  z-index: 2;
}

.ribbon-vertical {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 8px;
  height: 100%;
  background: #ffd700;
  z-index: 1;
}

.ribbon-horizontal {
  position: absolute;
  top: 40%;
  left: 0;
  width: 100%;
  height: 8px;
  background: #ffd700;
  z-index: 1;
}

.points-text {
  margin-top: 8px;
  font-size: 12px;
  color: #fff;
  background: rgba(0, 0, 0, 0.6);
  padding: 2px 8px;
  border-radius: 10px;
  white-space: nowrap;
}

@keyframes bounce-gift {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}
</style>
