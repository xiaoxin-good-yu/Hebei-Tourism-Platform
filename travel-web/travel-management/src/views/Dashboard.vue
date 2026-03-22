<template>
  <div class="dashboard-container space-y-6">
    <!-- Statistics Cards -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="bg-blue-50 border-blue-100 transition-all hover:-translate-y-1">
          <div class="flex items-center justify-between">
            <div>
              <div class="text-sm text-blue-500 font-medium mb-1">平台总用户量</div>
              <div class="text-3xl font-bold text-gray-800">12,543</div>
              <div class="text-xs text-gray-500 mt-2 flex items-center">
                <el-icon class="text-green-500 mr-1"><TopRight /></el-icon>
                <span class="text-green-500">+12.5%</span> 较上周
              </div>
            </div>
            <div class="p-3 bg-blue-100 rounded-lg text-blue-500">
              <el-icon class="text-3xl"><User /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="bg-orange-50 border-orange-100 transition-all hover:-translate-y-1">
          <div class="flex items-center justify-between">
            <div>
              <div class="text-sm text-orange-500 font-medium mb-1">热门景点总访问量</div>
              <div class="text-3xl font-bold text-gray-800">89,214</div>
              <div class="text-xs text-gray-500 mt-2 flex items-center">
                <el-icon class="text-green-500 mr-1"><TopRight /></el-icon>
                <span class="text-green-500">+5.2%</span> 较上周
              </div>
            </div>
            <div class="p-3 bg-orange-100 rounded-lg text-orange-500">
              <el-icon class="text-3xl"><Location /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="bg-green-50 border-green-100 transition-all hover:-translate-y-1">
          <div class="flex items-center justify-between">
            <div>
              <div class="text-sm text-green-500 font-medium mb-1">酒店总点赞量</div>
              <div class="text-3xl font-bold text-gray-800">45,820</div>
              <div class="text-xs text-gray-500 mt-2 flex items-center">
                <el-icon class="text-red-500 mr-1"><BottomRight /></el-icon>
                <span class="text-red-500">-2.1%</span> 较上周
              </div>
            </div>
            <div class="p-3 bg-green-100 rounded-lg text-green-500">
              <el-icon class="text-3xl"><Star /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="bg-purple-50 border-purple-100 transition-all hover:-translate-y-1">
          <div class="flex items-center justify-between">
            <div>
              <div class="text-sm text-purple-500 font-medium mb-1">待审核评论数</div>
              <div class="text-3xl font-bold text-gray-800">128</div>
              <div class="text-xs text-gray-500 mt-2 flex items-center">
                <el-icon class="text-orange-500 mr-1"><Warning /></el-icon>
                <span class="text-orange-500">需及时处理</span>
              </div>
            </div>
            <div class="p-3 bg-purple-100 rounded-lg text-purple-500">
              <el-icon class="text-3xl"><ChatDotSquare /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Charts Section -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover" class="h-[400px]">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="font-bold text-gray-800">近七日用户增长趋势</span>
              <el-tag size="small" type="info">日统计</el-tag>
            </div>
          </template>
          <div ref="userChartRef" class="w-full h-[300px]"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="h-[400px]">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="font-bold text-gray-800">热门景点访问量占比</span>
              <el-tag size="small" type="success">月统计</el-tag>
            </div>
          </template>
          <div ref="attractionChartRef" class="w-full h-[300px]"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover" class="h-[450px]">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="font-bold text-gray-800">酒店与餐厅点赞量排行 TOP 10</span>
              <el-radio-group v-model="rankType" size="small">
                <el-radio-button label="hotel">酒店</el-radio-button>
                <el-radio-button label="restaurant">餐厅</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="rankChartRef" class="w-full h-[350px]"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const userChartRef = ref<HTMLElement>()
const attractionChartRef = ref<HTMLElement>()
const rankChartRef = ref<HTMLElement>()
const rankType = ref('hotel')

let userChart: echarts.ECharts | null = null
let attractionChart: echarts.ECharts | null = null
let rankChart: echarts.ECharts | null = null

const initUserChart = () => {
  if (!userChartRef.value) return
  userChart = echarts.init(userChartRef.value)
  userChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '新增用户',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(58,119,255,0.5)' },
            { offset: 1, color: 'rgba(58,119,255,0.1)' }
          ])
        },
        itemStyle: { color: '#3a77ff' },
        data: [120, 132, 101, 134, 90, 230, 210]
      }
    ]
  })
}

const initAttractionChart = () => {
  if (!attractionChartRef.value) return
  attractionChart = echarts.init(attractionChartRef.value)
  attractionChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'bottom' },
    series: [
      {
        name: '访问量占比',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: 20, fontWeight: 'bold' }
        },
        labelLine: { show: false },
        data: [
          { value: 1048, name: '避暑山庄' },
          { value: 735, name: '山海关' },
          { value: 580, name: '白洋淀' },
          { value: 484, name: '野三坡' },
          { value: 300, name: '西柏坡' }
        ]
      }
    ]
  })
}

const initRankChart = () => {
  if (!rankChartRef.value) return
  rankChart = echarts.init(rankChartRef.value)
  updateRankChart()
}

const updateRankChart = () => {
  if (!rankChart) return
  
  const hotelData = {
    names: ['国际酒店', '假日酒店', '快捷酒店', '海景房', '温泉度假', '民宿', '青年旅社', '商务宾馆', '星级酒店', '总统套房'],
    values: [820, 932, 901, 934, 1290, 1330, 1320, 1100, 1400, 1500].sort((a,b)=>a-b)
  }
  
  const restaurantData = {
    names: ['全聚德', '海底捞', '外婆家', '西贝', '老乡鸡', '肯德基', '麦当劳', '必胜客', '星巴克', '瑞幸'],
    values: [1200, 1132, 1001, 934, 890, 830, 720, 600, 500, 400].reverse()
  }

  const data = rankType.value === 'hotel' ? hotelData : restaurantData
  const color = rankType.value === 'hotel' ? '#10b981' : '#f59e0b'

  rankChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: data.names },
    series: [
      {
        name: '点赞量',
        type: 'bar',
        itemStyle: { color, borderRadius: [0, 4, 4, 0] },
        data: data.values,
        label: { show: true, position: 'right' }
      }
    ]
  })
}

watch(rankType, () => {
  updateRankChart()
})

onMounted(() => {
  nextTick(() => {
    initUserChart()
    initAttractionChart()
    initRankChart()

    window.addEventListener('resize', () => {
      userChart?.resize()
      attractionChart?.resize()
      rankChart?.resize()
    })
  })
})
</script>

<style scoped>
.dashboard-container {
  min-height: calc(100vh - 120px);
}
</style>
