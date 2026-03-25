<template>
  <div class="dashboard-container space-y-6">
    <!-- Statistics Cards -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="bg-blue-50 border-blue-100 transition-all hover:-translate-y-1">
          <div class="flex items-center justify-between">
            <div>
              <div class="text-sm text-blue-500 font-medium mb-1">平台总用户量</div>
              <div class="text-3xl font-bold text-gray-800">{{ totalUsers.toLocaleString() }}</div>
              <div class="text-xs text-gray-500 mt-2 flex items-center">
                <el-icon class="text-blue-500 mr-1">
                  <User />
                </el-icon>
                <span class="text-blue-500 font-medium">
                  本周新增 {{ newUsersThisWeek }}
                </span>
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
              <div class="text-sm text-orange-500 font-medium mb-1">本周景点总访问量</div>
              <div class="text-3xl font-bold text-gray-800">{{ totalViews.toLocaleString() }}</div>
              <div class="text-xs text-gray-500 mt-2 flex items-center">
                <el-icon :class="viewDifference >= 0 ? 'text-green-500' : 'text-red-500'" class="mr-1">
                  <component :is="viewDifference >= 0 ? 'TopRight' : 'BottomRight'" />
                </el-icon>
                <span :class="viewDifference >= 0 ? 'text-green-500' : 'text-red-500'">
                  {{ viewDifference >= 0 ? '+' : '' }}{{ Number(viewDifference).toFixed(2) }}%
                </span> <span class="ml-1">较上周</span>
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
              <div class="text-sm text-green-500 font-medium mb-1">本周酒店总访问量</div>
              <div class="text-3xl font-bold text-gray-800">{{ totalHotels.toLocaleString() }}</div>
              <div class="text-xs text-gray-500 mt-2 flex items-center">
                <el-icon :class="hotelDifference >= 0 ? 'text-green-500' : 'text-red-500'" class="mr-1">
                  <component :is="hotelDifference >= 0 ? 'TopRight' : 'BottomRight'" />
                </el-icon>
                <span :class="hotelDifference >= 0 ? 'text-green-500' : 'text-red-500'">
                  {{ hotelDifference >= 0 ? '+' : '' }}{{ Number(hotelDifference).toFixed(2) }}%
                </span> <span class="ml-1">较上周</span>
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
              <div class="text-3xl font-bold text-gray-800">{{ totalReviews.toLocaleString() }}</div>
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
              <el-tag size="small" type="success">周统计</el-tag>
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
              <span class="font-bold text-gray-800">景点与酒店点赞量排行 TOP 10</span>
              <el-radio-group v-model="rankType" size="small">
                <el-radio-button label="view">景点</el-radio-button>
                <el-radio-button label="hotel">酒店</el-radio-button>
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
import { getTotalUser, getTotalViewCount, getTotalHotelCount, getTotalReviewRemark, getUserGrowthTrend, getHotViewProportion, getHotViewTop, getHotHotelTop } from '../api/admin'

const userChartRef = ref<HTMLElement>()
const attractionChartRef = ref<HTMLElement>()
const rankChartRef = ref<HTMLElement>()
const rankType = ref('view')

// 平台数据
const totalUsers = ref(0)
const newUsersThisWeek = ref(0)
const totalViews = ref(0)
const viewDifference = ref(0)
const totalHotels = ref(0)
const hotelDifference = ref(0)
const totalReviews = ref(0)

let userChart: echarts.ECharts | null = null
let attractionChart: echarts.ECharts | null = null
let rankChart: echarts.ECharts | null = null

let viewTopData: any[] = []
let hotelTopData: any[] = []

const fetchDashboardData = async () => {
  try {
    const [userRes, viewRes, hotelRes, reviewRes, trendRes, proportionRes, viewTopRes, hotelTopRes]: any = await Promise.all([
      getTotalUser(),
      getTotalViewCount(),
      getTotalHotelCount(),
      getTotalReviewRemark(),
      getUserGrowthTrend(),
      getHotViewProportion(),
      getHotViewTop(),
      getHotHotelTop()
    ])
    
    if (userRes.code === 200) {
      totalUsers.value = userRes.data.total || 0
      newUsersThisWeek.value = userRes.data.newTotal || 0
    }
    if (viewRes.code === 200) {
      totalViews.value = viewRes.data.total || 0
      viewDifference.value = viewRes.data.proportion || viewRes.data.Proportion || 0
    }
    if (hotelRes.code === 200) {
      totalHotels.value = hotelRes.data.total || 0
      hotelDifference.value = hotelRes.data.proportion || hotelRes.data.Proportion || 0
    }
    if (reviewRes.code === 200) {
      totalReviews.value = reviewRes.data
    }

    if (trendRes.code === 200 && trendRes.data) {
      const dates = Object.keys(trendRes.data)
      const values = Object.values(trendRes.data) as number[]
      userChart?.setOption({
        xAxis: { data: dates },
        series: [{ data: values }]
      })
    }

    if (proportionRes.code === 200 && proportionRes.data) {
      const chartData = proportionRes.data.map((item: any) => {
        if ('name' in item && 'value' in item) {
          return { name: item.name, value: item.value }
        }
        const key = Object.keys(item)[0]
        return { name: key, value: item[key] }
      })
      attractionChart?.setOption({
        series: [{ data: chartData }]
      })
    }

    if (viewTopRes.code === 200 && viewTopRes.data) {
      viewTopData = viewTopRes.data
    }
    
    if (hotelTopRes.code === 200 && hotelTopRes.data) {
      hotelTopData = hotelTopRes.data
    }

    updateRankChart()

  } catch (error) {
    console.error('获取仪表盘统计数据失败', error)
  }
}

const initUserChart = () => {
  if (!userChartRef.value) return
  userChart = echarts.init(userChartRef.value)
  userChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: []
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
        data: []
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
        data: []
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
  
  const currentDataList = rankType.value === 'view' ? viewTopData : hotelTopData
  
  const names = currentDataList.map((item: any) => item.name)
  const values = currentDataList.map((item: any) => item.value)
  
  const color = rankType.value === 'hotel' ? '#10b981' : '#f59e0b'

  rankChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: names, inverse: true },
    series: [
      {
        name: '点赞量',
        type: 'bar',
        itemStyle: { color, borderRadius: [0, 4, 4, 0] },
        data: values,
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

    fetchDashboardData()
  })
})
</script>

<style scoped>
.dashboard-container {
  min-height: calc(100vh - 120px);
}
</style>
