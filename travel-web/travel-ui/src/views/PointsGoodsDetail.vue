<template>
  <div class="goods-detail-page">
    <HeaderBar />
    
    <div class="detail-container">
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/points' }">积分商城</el-breadcrumb-item>
        <el-breadcrumb-item>商品详情</el-breadcrumb-item>
      </el-breadcrumb>

      <el-card class="detail-card" v-if="goods" v-loading="loading">
        <div class="product-content">
          <!-- Left: Image -->
          <div class="product-image-wrapper">
            <el-image 
              :src="goods.image" 
              class="product-image" 
              fit="cover"
              :preview-src-list="[goods.image]"
            >
              <template #error>
                <div class="image-slot">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="tag" v-if="goods.tag">{{ goods.tag }}</div>
          </div>

          <!-- Right: Info -->
          <div class="product-info">
            <h1 class="product-name">{{ goods.name }}</h1>
            
            <div class="price-box">
              <div class="points-price">
                <span class="num">{{ goods.points }}</span>
                <span class="unit">积分</span>
                <span v-if="goods.price > 0" class="cash">+ ¥{{ goods.price }}</span>
              </div>
            </div>

            <div class="stats-box">
              <div class="stat-item">
                <span class="label">库存数量：</span>
                <span class="value" :class="{ 'low-stock': goods.stock < 100 }">{{ goods.stock }}件</span>
              </div>
              <div class="stat-item">
                <span class="label">已兑换：</span>
                <span class="value hot-exchange">{{ goods.exchangeCount }}件</span>
              </div>
              <div class="stat-item">
                <span class="label">商品类型：</span>
                <el-tag size="small" :type="getTypeTag(goods.type)">{{ getTypeName(goods.type) }}</el-tag>
              </div>
            </div>

            <div class="divider"></div>

            <div class="description-box">
              <h3>商品介绍</h3>
              <p class="desc-text">{{ goods.description || '暂无详细介绍' }}</p>
            </div>

            <div class="action-box">
              <div class="my-points">
                当前拥有: <span class="highlight">{{ userPoints }}</span> 积分
              </div>
              <el-button 
                type="primary" 
                class="exchange-btn" 
                size="large"
                :disabled="goods.stock <= 0"
                @click="handleRealExchange"
              >
                {{ goods.stock > 0 ? '立即兑换' : '已售罄' }}
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
      
      <el-empty v-else-if="!loading" description="商品不存在或已下架" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import HeaderBar from '@/components/HeaderBar.vue'
import { getGoodsDetail, exchangeGoods, type GoodsVO } from '@/api/point'
import { getUserInfo } from '@/api/user'

const route = useRoute()
const router = useRouter()
const goodsId = Number(route.params.id)

const goods = ref<GoodsVO | null>(null)
const loading = ref(true)
const userPoints = ref(0)

const fetchDetail = async () => {
  if (!goodsId) return
  try {
    loading.value = true
    const res = await getGoodsDetail(goodsId)
    if (res.code === 200 && res.data) {
      goods.value = res.data
    } else {
      ElMessage.error(res.msg || '获取商品详情失败')
    }
  } catch (error) {
    console.error('Failed to fetch goods detail', error)
  } finally {
    loading.value = false
  }
}

const fetchUserPoints = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      userPoints.value = res.data.points || 0
    }
  } catch (error) {
    console.error('Failed to fetch user points', error)
  }
}

onMounted(() => {
  fetchDetail()
  fetchUserPoints()
})

const getTypeName = (type: number) => {
  const map: Record<number, string> = {
    1: '优惠券',
    2: '实物好礼',
    3: '虚拟权益'
  }
  return map[type] || '其他'
}

const getTypeTag = (type: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'info'
  }
  return map[type] || ''
}

const handleRealExchange = () => {
  if (!goods.value) return
  
  if (userPoints.value < goods.value.points) {
    ElMessage.error('积分不足，无法兑换')
    return
  }
  
  ElMessageBox.confirm(`确定消耗 ${goods.value.points} 积分兑换 "${goods.value.name}" 吗？`, '兑换确认', {
    confirmButtonText: '确认兑换',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await exchangeGoods(goods.value!.id, goods.value!.points)
      if (res.code === 200) {
        // 更新本地数据展示
        userPoints.value -= goods.value!.points
        goods.value!.stock--
        goods.value!.exchangeCount++
        
        ElMessageBox.alert('兑换成功！', '成功', {
          confirmButtonText: '继续逛逛',
          type: 'success',
          callback: () => {
            router.push('/points')
          }
        })
      } else {
        ElMessage.error(res.msg || '兑换失败')
      }
    } catch (error: any) {
      console.error('Exchange failed', error)
      ElMessage.error(error.response?.data?.msg || error.msg || '兑换失败，请稍后重试')
    }
  }).catch(() => {})
}
</script>

<style scoped>
.goods-detail-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 60px;
}

.detail-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.breadcrumb {
  margin-bottom: 20px;
  font-size: 14px;
}

.detail-card {
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.04);
  border: none;
}

.product-content {
  display: flex;
  gap: 40px;
  padding: 20px;
}

.product-image-wrapper {
  flex: 0 0 450px;
  height: 450px;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.product-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.product-image:hover {
  transform: scale(1.02);
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 30px;
}

.tag {
  position: absolute;
  top: 16px;
  left: 16px;
  background: linear-gradient(135deg, #ff5e62 0%, #ff9966 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(255, 94, 98, 0.4);
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 28px;
  color: #303133;
  margin: 0 0 20px 0;
  line-height: 1.4;
  font-weight: 600;
}

.price-box {
  background: #fff8f8;
  padding: 20px 24px;
  border-radius: 8px;
  margin-bottom: 24px;
}

.points-price {
  color: #ff5e62;
  display: flex;
  align-items: baseline;
}

.points-price .num {
  font-size: 36px;
  font-weight: bold;
  line-height: 1;
}

.points-price .unit {
  font-size: 16px;
  margin-left: 4px;
}

.points-price .cash {
  font-size: 16px;
  color: #606266;
  margin-left: 10px;
}

.stats-box {
  display: flex;
  gap: 30px;
  margin-bottom: 24px;
  padding: 0 10px;
}

.stat-item {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.stat-item .label {
  color: #909399;
}

.stat-item .value {
  color: #303133;
  font-weight: 500;
}

.low-stock {
  color: #f56c6c !important;
}

.hot-exchange {
  color: #ff9966 !important;
}

.divider {
  height: 1px;
  background: #ebeef5;
  margin: 20px 0;
}

.description-box {
  flex: 1;
}

.description-box h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 12px;
}

.desc-text {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
}

.action-box {
  margin-top: 30px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.my-points {
  font-size: 14px;
  color: #606266;
}

.my-points .highlight {
  color: #ff5e62;
  font-weight: bold;
  font-size: 18px;
  margin: 0 4px;
}

.exchange-btn {
  width: 200px;
  background: linear-gradient(90deg, #ff9966, #ff5e62);
  border: none;
  font-size: 16px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(255, 94, 98, 0.3);
}

.exchange-btn:hover {
  background: linear-gradient(90deg, #ff8c5a, #ff4c51);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(255, 94, 98, 0.4);
}

.exchange-btn.is-disabled {
  background: #c0c4cc;
  box-shadow: none;
  transform: none;
}

@media (max-width: 768px) {
  .product-content {
    flex-direction: column;
  }
  .product-image-wrapper {
    flex: none;
    width: 100%;
    height: 300px;
  }
  .action-box {
    flex-direction: column;
    align-items: stretch;
  }
  .exchange-btn {
    width: 100%;
  }
}
</style>