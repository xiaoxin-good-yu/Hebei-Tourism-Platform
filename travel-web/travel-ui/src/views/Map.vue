<template>
  <div class="map-wrapper" :class="{ expanded: isMapExpanded }">
    <div id="container"></div>
    <button @click="zoomInMap" class="zoom-in-button" aria-label="放大地图">
      <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M4 10V4h6"/>
        <path d="M4 4l7 7"/>
        <path d="M20 14v6h-6"/>
        <path d="M20 20l-7-7"/>
      </svg>
    </button>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref, nextTick } from 'vue';

declare global {
  interface Window {
    _AMapSecurityConfig: { securityJsCode: string };
    AMapLoader: any;
  }
}

window._AMapSecurityConfig = {
  securityJsCode: "1fbe261cba5f2b12ed91f037ec003898",
};

const mapInstance = ref<any>(null);
const isMapExpanded = ref<boolean>(false); // 标记地图容器是否放大
const savedMapCenter = ref<any>(null);
const savedMapZoom = ref<number>(11);

// 切换地图容器放大状态
const zoomInMap = () => {
  if (mapInstance.value) {
    if (!isMapExpanded.value) {
      // 放大前保存当前地图状态
      savedMapCenter.value = mapInstance.value.getCenter();
      savedMapZoom.value = mapInstance.value.getZoom();
    }
    isMapExpanded.value = !isMapExpanded.value;
    nextTick(() => {
      // 立即触发一次resize
      mapInstance.value.resize();
      // 增加一个小的延迟，确保浏览器完成布局计算
      setTimeout(() => {
        mapInstance.value.resize();
        if (isMapExpanded.value) {
          // 放大后，重新设置中心点以确保居中
          mapInstance.value.setCenter(mapInstance.value.getCenter());
        } else {
          // 缩小后恢复之前保存的地图状态
          if (savedMapCenter.value) {
            mapInstance.value.setCenter(savedMapCenter.value);
            mapInstance.value.setZoom(savedMapZoom.value);
          }
          // 再次调用 resize 和 setCenter/setZoom 确保恢复
          mapInstance.value.resize();
        }
      }, 300); // 调整延迟
    });
  }
};

// 已移除自定义定位按钮，保留初始自动定位逻辑

//地图定位
onMounted(() => {
  if (window.AMapLoader) {
    window.AMapLoader.load({
      key: "93d4ac7c4786553142265cc79021f942", //申请好的Web端开发者key，调用 load 时必填
      version: "2.0", //指定要加载的 JS API 的版本，缺省时默认为 1.4.15
      plugins: ['AMap.ToolBar', 'AMap.Scale', 'AMap.HawkEye', 'AMap.MapType', 'AMap.Geolocation'],
    })
      .then((AMap: any) => {
        //JS API 加载完成后获取AMap对象
        const map = new AMap.Map("container", {
          viewMode: '2D', //默认使用 2D 模式
          zoom: 11, //地图级别
          //center: [116.397428, 39.90923], //地图中心点，初始值，会被定位覆盖
          mapStyle: "amap://styles/normal",
        });
        mapInstance.value = map;

        // 添加定位插件
        const geolocation = new AMap.Geolocation({
          enableHighAccuracy: true, //是否使用高精度定位，默认:true
          timeout: 10000, //超过10秒后停止定位，默认：无穷大
          offset: [10, 20], //定位按钮的停靠位置
          zoomToAccuracy: true, //定位成功后是否自动调整地图视野到定位点
          panToLocation: true, //定位成功后是否自动平移到定位点
          buttonPosition: 'RB', //定位按钮停靠位置，默认'LB'，左下角
        });
        map.addControl(geolocation);

        //初始加载时自动定位，用户也可以点击按钮定位
        geolocation.getCurrentPosition(function (status: string, result: any) {
          if (status === 'complete') {
            const position = result.position;
            map.setCenter([position.lng, position.lat]);
            map.setZoom(17); // 定位成功后放大地图
          } else {
            console.error('定位失败:', status, result.message); // 增加详细错误信息
          }
        });
      })
      .catch((e: any) => {
        console.error(e); //加载错误提示
      });
  } else {
    console.error("AMapLoader is not defined. Make sure the script is loaded.");
  }
});

onUnmounted(() => {
  // 可以在这里添加地图实例销毁逻辑，如果 AMap 提供了相应的方法
  if (mapInstance.value) {
    mapInstance.value.destroy();
  }
});
</script>

<style scoped>
.map-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-wrapper.expanded {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  z-index: 9999;
}

#container {
  width: 100%;
  height: 100%;
}


.zoom-in-button {
  position: absolute;
  top: 0px;
  right: 0px;
  z-index: 1000;
  width: 32px;
  height: 32px;
  padding: 0;
  background: transparent;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #7b7b81ff;
  background-color: rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.zoom-in-button:hover {
  background: rgba(255, 255, 255, 0.6);
}

.map-wrapper.expanded .zoom-in-button {
  top: 20px;
  right: 20px;
  background-color: rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}
</style>
