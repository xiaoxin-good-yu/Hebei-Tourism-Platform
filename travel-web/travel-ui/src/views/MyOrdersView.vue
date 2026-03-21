<template>
  <div class="my-orders-page">
    <HeaderBar />
    
    <div class="main-container">
      <div class="page-header">
        <h1 class="page-title">我的订单</h1>
        <div class="order-stats">
          <!-- Can add stats here later -->
        </div>
      </div>

      <div class="content-wrapper">
        <el-tabs v-model="activeTab" class="order-tabs" @tab-click="handleTabClick">
          <el-tab-pane label="全部订单" name="0"></el-tab-pane>
          <el-tab-pane label="待支付" name="1"></el-tab-pane>
          <el-tab-pane label="待使用" name="2"></el-tab-pane>
          <el-tab-pane label="已完成" name="3"></el-tab-pane>
          <el-tab-pane label="已取消" name="4"></el-tab-pane>
        </el-tabs>

        <div class="order-list" 
             v-infinite-scroll="loadMore" 
             :infinite-scroll-disabled="disabled" 
             :infinite-scroll-distance="10"
             v-loading="loading && orders.length === 0">
          <template v-if="orders.length > 0">
            <div v-for="order in orders" :key="order.orderId" class="order-card">
              <div class="card-header">
                <div class="header-left">
                  <span class="order-type-tag" :class="order.type === 1 ? 'scenic' : order.type === 2 ? 'hotel' : 'restaurant'">
                    {{ order.type === 1 ? '景点门票' : order.type === 2 ? '酒店住宿' : '餐厅预订' }}
                  </span>
                  <span class="order-no">订单号：{{ order.orderId }}</span>
                  <span class="create-time">{{ formatTime(order.createTime) }}</span>
                </div>
                <div class="header-right">
                  <el-tag :type="getStatusType(order.status)" effect="light" round>
                    {{ getStatusText(order.status) }}
                  </el-tag>
                </div>
              </div>

              <div class="card-body" @click="goToDetail(order)">
                <div class="product-image">
                  <img 
                    :src="order.imageUrl || order.targetImage || getDefaultImage(order.type)" 
                    @error="handleImageError($event, order.type)"
                    alt="Product Image" 
                  />
                </div>
                <div class="product-info">
                  <h3 class="product-title">{{ order.targetName }}</h3>
                  <div class="product-meta">
                    <div class="meta-item">
                      <el-icon><Calendar /></el-icon>
                      <span>使用日期：{{ formatDate(order.useStartTime, order.useEndTime) }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon v-if="order.type === 1"><Ticket /></el-icon>
                      <el-icon v-else-if="order.type === 2"><House /></el-icon>
                      <el-icon v-else><ForkSpoon /></el-icon>
                      <span>{{ order.totalNum }} {{ order.type === 1 ? '张' : order.type === 2 ? '间' : '人' }}</span>
                    </div>
                  </div>
                  <div class="visitor-names" v-if="order.items && order.items.length">
                    出行人：{{ order.items.map(i => i.visitorName).join(', ') }}
                  </div>
                </div>
                <div class="product-price">
                  <span class="currency">¥</span>
                  <span class="amount">{{ order.totalFee }}</span>
                </div>
              </div>

              <div class="card-footer">
                <div class="footer-left">
                  <!-- Optional: Countdown for pending orders -->
                </div>
                <div class="footer-right">
                  <el-button 
                    v-if="order.status === 1" 
                    type="primary" 
                    size="small" 
                    @click="handlePay(order)"
                  >
                    立即支付
                  </el-button>
                  <el-button 
                    v-if="order.status === 1 || order.status === 2" 
                    type="danger" 
                    plain 
                    size="small" 
                    @click="handleCancel(order)"
                  >
                    {{ order.status === 2 ? '申请退款' : '取消订单' }}
                  </el-button>
                  <el-button 
                    v-if="[3, 5, 6].includes(order.status)" 
                    type="info" 
                    link 
                    size="small" 
                    @click="handleDelete(order)"
                  >
                    删除订单
                  </el-button>
                  <el-button 
                    v-if="order.status === 6" 
                    type="primary" 
                    plain 
                    size="small" 
                    @click="handleComment(order)"
                  >
                    评价
                  </el-button>
                  <el-button 
                    v-if="order.status === 2" 
                    type="success" 
                    size="small" 
                    @click.stop="showQRCode(order)"
                  >
                    查看核销码
                  </el-button>
                  <el-button 
                    v-if="order.status === 2" 
                    type="primary" 
                    plain 
                    size="small" 
                    @click="goToDetail(order)"
                  >
                    查看详情
                  </el-button>
                  <el-button 
                    type="primary" 
                    text 
                    bg
                    size="small" 
                    @click="openDetailDialog(order)"
                  >
                    订单详情
                  </el-button>
                </div>
              </div>
            </div>
            
            <div class="loading-more" v-if="loading">
               <el-icon class="is-loading"><Loading /></el-icon> 加载中...
            </div>
            <div class="no-more" v-if="noMore">
               <span>没有更多了</span>
            </div>
          </template>
          
          <el-empty v-else-if="!loading" description="暂无相关订单" :image-size="200"></el-empty>
        </div>
      </div>
    </div>

    <!-- Order Detail Dialog -->
    <el-dialog
      v-model="showDetailDialog"
      title="订单详情"
      width="600px"
      align-center
      destroy-on-close
      class="order-detail-dialog"
    >
      <div class="dialog-content" v-loading="detailLoading">
        <div v-if="currentOrder">
          <!-- Status Banner -->
          <div class="detail-status-banner" :class="'status-' + currentOrder.status">
            <div class="status-icon">
              <el-icon v-if="currentOrder.status === 2 || currentOrder.status === 6"><CircleCheckFilled /></el-icon>
              <el-icon v-else-if="currentOrder.status === 1"><WarningFilled /></el-icon>
              <el-icon v-else><InfoFilled /></el-icon>
            </div>
            <div class="status-text">{{ getStatusText(currentOrder.status) }}</div>
            <div class="status-desc" v-if="currentOrder.status === 1">请在 15 分钟内完成支付</div>
          </div>

          <!-- Product Info -->
          <div class="detail-section">
            <div class="section-title">商品信息</div>
            <div class="product-row">
              <el-image :src="currentOrder.imageUrl || currentOrder.targetImage || getDefaultImage(currentOrder.type)" class="detail-thumb" fit="cover" />
              <div class="product-detail-info">
                <div class="pd-name">{{ currentOrder.targetName }}</div>
                <div class="pd-meta">
                  <span>{{ currentOrder.type === 1 ? '景点门票' : currentOrder.type === 2 ? '酒店住宿' : '餐厅预订' }}</span>
                  <span class="divider">|</span>
                  <span>{{ formatDate(currentOrder.useStartTime, currentOrder.useEndTime) }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Order Info -->
          <div class="detail-section">
            <div class="section-title">订单信息</div>
            <div class="info-grid">
              <div class="info-item">
                <span class="label">订单编号</span>
                <span class="value">{{ currentOrder.orderId }}</span>
              </div>
              <div class="info-item">
                <span class="label">下单时间</span>
                <span class="value">{{ formatTime(currentOrder.createTime) }}</span>
              </div>
              <div class="info-item">
                <span class="label">联系人</span>
                <span class="value">{{ currentOrder.contactName }} ({{ currentOrder.contactPhone }})</span>
              </div>
              <div class="info-item" v-if="currentOrder.payType">
                <span class="label">支付方式</span>
                <span class="value">{{ getPayTypeText(currentOrder.payType) }}</span>
              </div>
              <div class="info-item" v-if="currentOrder.payTime">
                <span class="label">支付时间</span>
                <span class="value">{{ formatTime(currentOrder.payTime) }}</span>
              </div>
              <div class="info-item" v-if="currentOrder.tradeNo">
                <span class="label">交易流水</span>
                <span class="value">{{ currentOrder.tradeNo }}</span>
              </div>
            </div>
          </div>

          <!-- Visitor Info -->
          <div class="detail-section" v-if="currentOrder.orderItemVOList && currentOrder.orderItemVOList.length">
            <div class="section-title">出行人信息</div>
            <div class="visitor-list">
              <div class="visitor-header">
                <span class="vh-name">姓名</span>
                <span class="vh-id">身份证号</span>
                <span class="vh-sku">票种/房型</span>
              </div>
              <div v-for="(item, idx) in currentOrder.orderItemVOList" :key="idx" class="visitor-row">
                <div class="visitor-name">{{ item.visitorName }}</div>
                <div class="visitor-id">{{ item.visitorIdCard }}</div>
                <div class="visitor-sku">{{ item.skuName }}</div>
              </div>
            </div>
          </div>

          <!-- Price Info -->
          <div class="detail-section price-section">
            <div class="price-row-final">
              <span class="label">订单总额</span>
              <span class="amount">¥ {{ currentOrder.totalFee }}</span>
            </div>
          </div>
        </div>
        <el-empty v-else-if="!detailLoading" description="暂无详情" />
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showDetailDialog = false">关闭</el-button>
          <el-button v-if="currentOrder && currentOrder.status === 1" type="primary" @click="confirmPay">立即支付</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- QR Code Dialog -->
    <el-dialog
      v-model="qrCodeDialogVisible"
      title="订单核销码"
      width="400px"
      align-center
      destroy-on-close
    >
      <div class="qr-code-container">
        <QrcodeVue v-if="qrCodeData" :value="qrCodeData" :size="200" level="M" class="qr-code-img" />
        <p class="qr-code-tip">请向工作人员出示此二维码进行核销</p>
        <p class="qr-code-order-id">订单号：{{ currentQrOrder?.orderId }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import HeaderBar from '../components/HeaderBar.vue'
import { Calendar, User, CircleCheckFilled, WarningFilled, InfoFilled, Loading, Ticket, House, ForkSpoon } from '@element-plus/icons-vue'
import { getOrderList, cancelOrder, refundOrder, deleteOrder, getOrderDetail, payOrder, type OrderVO, type OrderDetailVO } from '../api/order'
import type { ApiResponse } from '../api/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import QrcodeVue from 'qrcode.vue'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('0')
const orders = ref<OrderVO[]>([])
const total = ref(0)

const showDetailDialog = ref(false)
const currentOrder = ref<OrderDetailVO | null>(null)
const detailLoading = ref(false)

const qrCodeDialogVisible = ref(false)
const currentQrOrder = ref<OrderVO | null>(null)
const qrCodeData = computed(() => {
  if (!currentQrOrder.value) return ''
  return JSON.stringify({
    orderId: currentQrOrder.value.orderId,
    type: currentQrOrder.value.type,
    timestamp: Date.now()
  })
})

const showQRCode = (order: OrderVO) => {
  currentQrOrder.value = order
  qrCodeDialogVisible.value = true
}

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  orderStatus: 0
})

const noMore = computed(() => {
  return orders.value.length >= total.value
})

const disabled = computed(() => loading.value || noMore.value)

const loadMore = () => {
  if (disabled.value) return
  queryParams.pageNum++
  fetchOrders(true)
}

const handleTabClick = (tab: any) => {
  queryParams.orderStatus = Number(tab.props.name)
  queryParams.pageNum = 1
  orders.value = []
  total.value = 0
  fetchOrders(false)
}

const fetchOrders = async (append = false) => {
  loading.value = true
  try {
    const res = await getOrderList(queryParams) as unknown as ApiResponse<any>
    
    let pageData: any = null
    
    // 情况1：返回标准的 ApiResponse { code: 200, data: { list: [...] } }
    if (res.code === 200 && res.data) {
       pageData = res.data
    } 
    // 情况2：拦截器已经解包，直接返回了 { total: 14, list: [...] }
    else if ((res as any).list) {
       pageData = res
    }
    // 情况3：拦截器返回了 res.data，但结构是 { code: 200, data: { ... } } (某些特定的 axios 配置)
    else if ((res as any).data && (res as any).data.list) {
       pageData = (res as any).data
    }

    if (pageData) {
      const newOrders = pageData.list || []
      const totalCount = pageData.total || 0
      
      if (append) {
        orders.value = [...orders.value, ...newOrders]
      } else {
        orders.value = newOrders
      }
      
      total.value = Number(totalCount)
    }
  } catch (error) {
    console.error('Failed to fetch orders', error)
  } finally {
    loading.value = false
  }
}

const getPayTypeText = (type: number) => {
  if (type === 1) return '微信支付'
  if (type === 2) return '支付宝'
  return '未知'
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待支付',
    2: '已支付',
    3: '已取消',
    4: '退款中',
    5: '已退款',
    6: '已完成'
  }
  return map[status] || '未知状态'
}

const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'warning',
    5: 'info',
    6: 'success'
  }
  return map[status] || 'info'
}

const formatTime = (time: string) => {
  if (!time) return ''
  return time.replace('T', ' ')
}

const formatDate = (start: string, end?: string) => {
  if (!start) return ''
  const s = start.replace('T', ' ')
  if (end) {
    const e = end.replace('T', ' ')
    return `${s} 至 ${e}`
  }
  return s
}

const getDefaultImage = (type: number) => {
  return type === 1 
    ? 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80' 
    : 'https://images.unsplash.com/photo-1566073771259-6a8506099945?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80'
}

const handleImageError = (e: Event, type: number) => {
  const target = e.target as HTMLImageElement
  target.src = getDefaultImage(type)
}

const handlePay = (order: OrderVO) => {
  openDetailDialog(order)
}

const confirmPay = async () => {
  if (!currentOrder.value) return
  
  try {
    const payType = currentOrder.value.payType || 2 // 默认支付宝
    const res = await payOrder(currentOrder.value.orderId, payType) as unknown as ApiResponse<any>
    
    // 兼容拦截器直接返回data的情况
    let responseData = null;
    if (res.code === 200 && res.data) {
        responseData = res.data;
    } else if (typeof res === 'string' && (res as string).startsWith('http')) {
        // 如果拦截器直接返回了字符串(URL)
        responseData = res;
    } else if ((res as any).data) {
         // 某些情况下可能还在 data 里
         responseData = (res as any).data;
    }

    if (responseData) {
      window.open(responseData, '_blank')
      showDetailDialog.value = false
      // 刷新列表
      fetchOrders(false)
    } else {
      ElMessage.error(res.msg || '支付链接获取失败')
    }
  } catch (e: any) {
    console.error(e)
    ElMessage.error(e.response?.data?.msg || '支付异常')
  }
}

const handleCancel = (order: OrderVO) => {
  const text = order.status === 2 ? '确定要申请退款吗？' : '确定要取消该订单吗？'
  ElMessageBox.confirm(text, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      if (order.status === 2) {
        // 已支付状态 -> 申请退款
        await refundOrder(order.orderId)
        ElMessage.success('退款申请已提交')
      } else {
        // 待支付状态 -> 取消订单
        await cancelOrder(order.orderId)
        ElMessage.success('订单已取消')
      }
      // Refresh list from beginning
      queryParams.pageNum = 1
      orders.value = []
      total.value = 0
      fetchOrders(false)
    } catch (error) {
    }
  })
}

const handleDelete = (order: OrderVO) => {
  ElMessageBox.confirm('确定要删除该订单记录吗？', '提示', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteOrder(order.orderId)
      ElMessage.success('订单已删除')
      // Remove locally to maintain scroll position
      const index = orders.value.findIndex(o => o.orderId === order.orderId)
      if (index !== -1) {
        orders.value.splice(index, 1)
        total.value--
      }
      // If list becomes empty, trigger load? 
      if (orders.value.length === 0) {
         queryParams.pageNum = 1
         fetchOrders(false)
      }
    } catch (error) {
    }
  })
}

const handleComment = (order: OrderVO) => {
    const path = order.type === 1 ? `/scenic/${order.targetId}` : order.type === 2 ? `/hotel/${order.targetId}` : `/food/${order.targetId}`
    router.push(path)
}

const goToDetail = (order: OrderVO) => {
  const path = order.type === 1 ? `/scenic/${order.targetId}` : order.type === 2 ? `/hotel/${order.targetId}` : `/food/${order.targetId}`
  router.push(path)
}

const openDetailDialog = async (order: OrderVO) => {
  showDetailDialog.value = true
  detailLoading.value = true
  currentOrder.value = null
  
  try {
    const res = await getOrderDetail(order.orderId) as unknown as ApiResponse<OrderDetailVO>
    
    // 兼容不同的响应结构
    if (res.code === 200 && res.data) {
      currentOrder.value = res.data
    } else if ((res as any).orderId) {
      // 拦截器已经解包，直接返回了对象
      currentOrder.value = res as unknown as OrderDetailVO
    } else {
      ElMessage.error(res.msg || '获取详情失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('获取详情失败')
  } finally {
    detailLoading.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.my-orders-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 40px;
}

.main-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 20px;
}

.page-title {
  font-size: 28px;
  color: #1f2937;
  margin-bottom: 30px;
  font-weight: 700;
}

.content-wrapper {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  padding: 24px;
  min-height: 600px;
}

.order-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #e5e7eb;
}

.order-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  height: 50px;
  line-height: 50px;
}

.order-list {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  background: #fff;
}

.order-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  border-color: #d1d5db;
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background-color: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 14px;
  color: #6b7280;
}

.order-type-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.order-type-tag.scenic {
  background-color: #ecfdf5;
  color: #059669;
}

.order-type-tag.hotel {
  background-color: #eff6ff;
  color: #2563eb;
}

.order-type-tag.restaurant {
  background-color: #fff1f2;
  color: #e11d48;
}

.order-no {
  font-family: monospace;
}

.card-body {
  padding: 24px;
  display: flex;
  gap: 24px;
  cursor: pointer;
}

.product-image {
  width: 120px;
  height: 90px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.order-card:hover .product-image img {
  transform: scale(1.05);
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
  margin: 0 0 8px;
  line-height: 1.4;
}

.product-meta {
  display: flex;
  gap: 20px;
  color: #6b7280;
  font-size: 14px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.visitor-names {
  margin-top: 8px;
  font-size: 13px;
  color: #9ca3af;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  text-align: right;
  align-self: center;
}

.currency {
  font-size: 16px;
  color: #ef4444;
  font-weight: 600;
}

.amount {
  font-size: 24px;
  color: #ef4444;
  font-weight: 700;
}

.card-footer {
  padding: 16px 24px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-right {
  margin-left: auto;
  display: flex;
  gap: 12px;
}

.pagination-container {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

/* Detail Dialog Styles */
.order-detail-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.dialog-content {
  min-height: 200px;
}

.detail-status-banner {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 24px;
}

.detail-status-banner.status-1 { background-color: #fff7e6; color: #e6a23c; } /* Pending */
.detail-status-banner.status-2 { background-color: #f0f9eb; color: #67c23a; } /* Paid */
.detail-status-banner.status-3 { background-color: #f4f4f5; color: #909399; } /* Cancelled */
.detail-status-banner.status-6 { background-color: #f0f9eb; color: #67c23a; } /* Completed */

.status-icon {
  font-size: 24px;
  margin-right: 12px;
  display: flex;
  align-items: center;
}

.status-text {
  font-size: 18px;
  font-weight: 600;
  flex: 1;
}

.status-desc {
  font-size: 13px;
  opacity: 0.8;
}

.detail-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid #409eff;
  line-height: 1;
}

.product-row {
  display: flex;
  gap: 16px;
  background: #f8f9fa;
  padding: 12px;
  border-radius: 8px;
}

.detail-thumb {
  width: 80px;
  height: 60px;
  border-radius: 4px;
  flex-shrink: 0;
}

.product-detail-info {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.pd-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.pd-meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
}

.divider {
  margin: 0 8px;
  color: #dcdfe6;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  background: #fff;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item .label {
  font-size: 12px;
  color: #909399;
}

.info-item .value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.visitor-list {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.visitor-header {
  display: flex;
  background-color: #f5f7fa;
  padding: 10px 16px;
  border-bottom: 1px solid #ebeef5;
  font-size: 13px;
  color: #909399;
  font-weight: 500;
}

.visitor-row {
  display: flex;
  padding: 10px 16px;
  border-bottom: 1px solid #ebeef5;
  font-size: 13px;
  align-items: center;
}

.visitor-row:last-child {
  border-bottom: none;
}

.vh-name, .visitor-name {
  width: 100px;
}

.vh-id, .visitor-id {
  flex: 1;
}

.vh-sku, .visitor-sku {
  width: 100px;
  text-align: right;
}

.visitor-name {
  font-weight: 600;
  color: #303133;
}

.visitor-id {
  color: #606266;
  font-family: monospace;
}

.visitor-sku {
  color: #909399;
  font-size: 12px;
}

.price-section {
  border-top: 1px solid #ebeef5;
  padding-top: 16px;
  margin-bottom: 0;
}

.price-row-final {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-row-final .label {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.price-row-final .amount {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}

.dialog-footer {
  text-align: center;
}

.loading-more, .no-more {
  text-align: center;
  padding: 20px 0;
  color: #909399;
  font-size: 14px;
}

.loading-more .el-icon {
  vertical-align: middle;
  margin-right: 5px;
}

/* QR Code Dialog Styles */
.qr-code-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

.qr-code-img {
  padding: 10px;
  background-color: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.qr-code-tip {
  margin-top: 24px;
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

.qr-code-order-id {
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
  font-family: monospace;
}
</style>
