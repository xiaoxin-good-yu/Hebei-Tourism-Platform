<template>
  <div class="common-layout">
    <el-container class="page-container" direction="vertical">
      <HeaderBar />
      <el-main class="main-content">
        <div class="map-container">
           <div id="hotel-map-container" class="map-view"></div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import HeaderBar from '@/components/HeaderBar.vue'
import AMapLoader from '@amap/amap-jsapi-loader'

// 声明 window 上的 AMapSecurityConfig 属性
declare global {
  interface Window {
    _AMapSecurityConfig: { securityJsCode: string }
  }
}

window._AMapSecurityConfig = {
  securityJsCode: '1fbe261cba5f2b12ed91f037ec003898',
}

let map: any = null

onMounted(() => {
  AMapLoader.load({
    key: "93d4ac7c4786553142265cc79021f942", 
    version: "2.0", 
    plugins: ['AMap.ToolBar', 'AMap.Scale'],
  }).then((AMap) => {
    map = new AMap.Map("hotel-map-container", {
      viewMode: '2D',
      zoom: 11,
      center: [114.51486, 38.042307], // Default to Shijiazhuang
      mapStyle: "amap://styles/normal",
    })
    
    map.addControl(new AMap.ToolBar())
    map.addControl(new AMap.Scale())
  }).catch((e) => {
    console.error(e)
  })
})

onUnmounted(() => {
  if (map) {
    map.destroy()
  }
})
</script>

<style scoped>
.common-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.page-container {
  height: 100%;
}

.main-content {
  padding: 0;
  flex: 1;
  display: flex;
}

.map-container {
  width: 100%;
  height: 100%;
}

.map-view {
  width: 100%;
  height: 100%;
}
</style>
