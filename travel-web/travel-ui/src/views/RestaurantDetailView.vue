<template>
  <div class="common-layout restaurant-theme">
    <el-container class="page-container" direction="vertical">
      <HeaderBar />
      <el-main class="main-content">
        <!-- Skeleton Loading State -->
        <div class="detail-container" v-if="loading">
          <div class="nav-header">
            <el-skeleton animated>
              <template #template>
                <el-skeleton-item variant="text" style="width: 100px" />
              </template>
            </el-skeleton>
          </div>
          
          <div class="gallery-section">
            <el-skeleton animated item-class="gallery-grid" style="height: 100%">
               <template #template>
                  <el-skeleton-item variant="image" style="width: 100%; height: 400px; border-radius: 12px" />
               </template>
            </el-skeleton>
          </div>

          <div class="hotel-header-info">
             <div class="header-left" style="width: 60%">
               <el-skeleton animated :rows="3" />
             </div>
             <div class="header-right" style="width: 30%">
               <el-skeleton animated :rows="3" />
             </div>
          </div>
        </div>

          <!-- Real Content -->
        <div class="detail-container" v-else>
          
          <!-- Breadcrumb & Back -->
          <div class="nav-header">
             <el-button link @click="router.back()">
               <el-icon><ArrowLeft /></el-icon> 返回搜索结果
             </el-button>
          </div>

          <!-- Restaurant Overview Section -->
          <div class="hotel-overview-card">
            <div class="overview-left-gallery">
               <el-carousel trigger="click" height="360px" :interval="5000" arrow="hover">
                  <el-carousel-item v-for="(img, idx) in bannerImages" :key="idx">
                    <el-image 
                      :src="img" 
                      fit="cover" 
                      class="overview-carousel-img"
                      :preview-src-list="bannerImages"
                      :initial-index="idx"
                    />
                  </el-carousel-item>
               </el-carousel>
            </div>
            
            <div class="overview-right-info">
               <div class="info-header">
                  <div class="title-badges">
                      <span class="hotel-grade" v-if="restaurantData.tag">{{ restaurantData.tag }}</span>
                      <div class="rating-badge" v-if="restaurantData.rating">
                        <span class="score">{{ restaurantData.rating }}</span>
                        <span class="text">分</span>
                      </div>
                   </div>
                   <!-- Force Title Render -->
                   <div class="hotel-title">{{ restaurantData.name || '加载中...' }}</div>
                   <div class="address-row">
                      <el-icon><Location /></el-icon>
                      <span>{{ restaurantData.address }}</span>
                   </div>
               </div>
               
               <div class="info-footer">
                  <div class="price-box-lg">
                     <div class="price-row">
                       <span class="currency">¥</span>
                       <span class="amount">{{ restaurantData.cost }}</span>
                       <span class="unit">/人均</span>
                     </div>
                     <div class="tax-tip">营业时间：{{ restaurantData.openTimeWeek }} {{ restaurantData.openTimeToday }}</div>
                  </div>
                  
                  <div class="action-btns-lg" v-if="restaurantData.hasPackage">
                      <el-button type="primary" class="reserve-btn-main" @click="scrollToPackages">
                        查看团购
                      </el-button>
                  </div>
                  <div class="action-btns-lg" v-else>
                      <el-button disabled class="reserve-btn-main">
                        仅支持线下点餐
                      </el-button>
                  </div>
               </div>
            </div>
          </div>

          <!-- Main Content Grid -->
          <div class="content-wrapper-vertical">
            
            <!-- Packages Section -->
            <div class="section-block" id="packages-anchor" v-if="restaurantData.hasPackage && restaurantData.packages && restaurantData.packages.length > 0">
               <h2 class="section-title">团购套餐</h2>
               <div class="package-list">
                 <div class="package-card" v-for="pkg in restaurantData.packages" :key="pkg.id">
                   <div class="package-info">
                     <h3 class="pkg-name">{{ pkg.name }}</h3>
                     <p class="pkg-desc">{{ pkg.description }}</p>
                     <div class="pkg-sales">已售 {{ pkg.salesCount }}</div>
                   </div>
                   <div class="package-action">
                     <div class="pkg-price-row">
                       <span class="pkg-price"><span class="curr">¥</span>{{ pkg.price }}</span>
                       <span class="pkg-original">¥{{ pkg.originalPrice }}</span>
                     </div>
                     <el-button type="primary" @click="handleBuyPackage(pkg)">立即抢购</el-button>
                   </div>
                 </div>
               </div>
            </div>
            
            <!-- Reviews Section -->
            <div class="section-block" id="comments">
              <div class="section-header">
                <h2 class="section-title">食客评价 ({{ commentTotal }})</h2>
                <div class="review-summary">
                   <span class="big-score">{{ restaurantData.rating }}</span>
                   <span class="total-reviews">({{ commentTotal }}条评价)</span>
                   <el-button type="primary" plain size="small" @click="showCommentDialog = true">写评价</el-button>
                </div>
              </div>
              
              <div class="comment-list-container">
                <div v-for="(comment, index) in comments" :key="index" class="comment-item">
                  <el-avatar :size="40" :src="comment.avatar">{{ comment.nickName ? comment.nickName.charAt(0) : 'U' }}</el-avatar>
                  <div class="comment-body">
                    <div class="comment-header">
                      <span class="username">{{ comment.nickName }}</span>
                      <span class="date">{{ new Date(comment.createTime).toLocaleDateString() }}</span>
                    </div>
                    <p class="comment-text">{{ comment.content }}</p>
                    <div class="comment-images" v-if="comment.images && comment.images.length > 0">
                      <el-image 
                        v-for="(img, idx) in comment.images" 
                        :key="idx" 
                        :src="img" 
                        :preview-src-list="comment.images"
                        :initial-index="idx"
                        fit="cover"
                        class="comment-img-item"
                        :preview-teleported="true"
                        :hide-on-click-modal="true"
                      />
                    </div>
                    <div class="comment-actions">
                      <span class="like-action" @click="toggleCommentLike(comment)" :class="{ 'is-liked': comment.isLiked }">
                        <el-icon v-if="comment.isLiked"><StarFilled /></el-icon>
                        <el-icon v-else><Star /></el-icon> 
                        {{ comment.likeCount }}
                      </span>
                    </div>
                  </div>
                </div>
                <!-- Load More Comments Button -->
                <div v-if="hasMoreComments" class="load-more-comments" @click="loadMoreComments">
                  <span v-if="!isFetchingComments">查看更多评论 <el-icon><ArrowDown /></el-icon></span>
                  <span v-else>加载中... <el-icon class="is-loading"><Loading /></el-icon></span>
                </div>
                <p v-else-if="comments.length > 0" class="no-more-text">没有更多评论了</p>
                <el-empty v-if="comments.length === 0" description="暂无评价，快来抢沙发吧" />
              </div>
            </div>

            <!-- Location/Map Section -->
            <div class="section-block" id="map-anchor">
               <h2 class="section-title">餐厅位置</h2>
               <div class="map-large-card">
                  <div id="restaurant-map" class="map-container-lg">
                    <div class="map-placeholder" v-if="!mapLoaded">
                      <el-icon class="map-icon is-loading"><Loading /></el-icon>
                    </div>
                  </div>
                  <div class="map-info-bar">
                     <div class="address-lg">
                        <el-icon><Location /></el-icon> {{ restaurantData.address }}
                     </div>
                     <el-button type="primary" @click="openNavigation">查看路线导航</el-button>
                  </div>
               </div>
            </div>

            <!-- About Restaurant Section -->
            <div class="section-block">
              <h2 class="section-title">关于此餐厅</h2>
              <div class="about-grid">
                 <div class="about-card">
                    <h3>特色标签</h3>
                    <p>{{ restaurantData.tag || '暂无标签' }}</p>
                 </div>
                 <div class="about-card">
                    <h3>营业时间</h3>
                    <div class="policy-list">
                      <div class="policy-row">
                         <span class="label">每周</span>
                         <span class="val">{{ restaurantData.openTimeWeek || '暂无数据' }}</span>
                      </div>
                      <div class="policy-row">
                         <span class="label">今日</span>
                         <span class="val">{{ restaurantData.openTimeToday || '暂无数据' }}</span>
                      </div>
                    </div>
                 </div>
                 <div class="about-card">
                    <h3>联系方式</h3>
                    <div class="contact-lg">
                      <el-icon><Phone /></el-icon> {{ restaurantData.tel || '暂无电话' }}
                    </div>
                 </div>
              </div>
            </div>

          </div>
        </div>
      </el-main>
    </el-container>

    <!-- Booking Dialog -->
    <el-dialog 
      v-model="showBookingDialog" 
      :title="null"
      width="640px"
      class="booking-dialog premium-dialog"
      destroy-on-close
      align-center
      :show-close="false"
    >
      <template #header="{ close }">
        <div class="booking-dialog-header">
          <div class="header-title">
            <span class="title-main">确认订单</span>
          </div>
          <el-button circle class="close-btn" @click="close">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </template>

      <div class="booking-content-premium" v-if="selectedPackage">
        <!-- Top Section: Restaurant Info -->
        <div class="booking-top-summary">
           <div class="room-summary-row">
              <div class="room-thumb-mini">
                 <el-image :src="bannerImages[0]" fit="cover" />
              </div>
              <div class="room-info-mini">
                 <div class="ri-name">{{ restaurantData.name }}</div>
                 <div class="ri-tags">{{ selectedPackage.name }}</div>
              </div>
              <div class="price-total-mini">
                 <div class="pt-label">套餐单价</div>
                 <div class="pt-amount">
                    <span class="curr">¥</span>{{ selectedPackage.price }}
                 </div>
              </div>
           </div>
        </div>

        <!-- Main Form Section -->
        <div class="booking-form-container">
           <el-form :model="bookingForm" label-position="top" class="elegant-form">
              <div class="form-grid-row">
                 <el-form-item label="购买数量" class="grid-item">
                    <el-input-number 
                       v-model="bookingForm.count" 
                       :min="1" 
                       :max="10" 
                       style="width: 100%"
                       size="large"
                    />
                 </el-form-item>
                 <el-form-item label="联系手机" class="grid-item">
                    <el-input 
                       v-model="bookingForm.contactPhone" 
                       placeholder="接收团购券码短信" 
                       size="large"
                       maxlength="11"
                    />
                 </el-form-item>
              </div>

              <!-- Payment Method Selection -->
              <el-form-item label="支付方式" class="grid-item">
                <el-radio-group v-model="bookingForm.payType" size="large">
                  <el-radio :label="1" border>
                    <div style="display: flex; align-items: center; gap: 8px;">
                       <span style="font-weight: 500; color: #09bb07;">微信支付</span>
                    </div>
                  </el-radio>
                  <el-radio :label="2" border>
                    <div style="display: flex; align-items: center; gap: 8px;">
                       <span style="font-weight: 500; color: #1678ff;">支付宝</span>
                    </div>
                  </el-radio>
                </el-radio-group>
              </el-form-item>

              <div class="guest-info-block">
                <div class="block-title">联系人信息</div>
                <el-form-item label="姓名" required>
                    <el-input 
                      v-model="bookingForm.contactName" 
                      placeholder="请输入联系人姓名" 
                      :prefix-icon="User" 
                      size="large"
                    />
                </el-form-item>
              </div>
           </el-form>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer-actions">
           <div class="left-action">
              <span class="price-text">¥{{ totalPrice }}</span>
           </div>
           <div class="right-actions">
              <el-button @click="showBookingDialog = false" size="large">取消</el-button>
              <el-button 
                 type="primary" 
                 :loading="submitting" 
                 @click="confirmBooking" 
                 size="large" 
                 class="confirm-pay-btn"
              >
                 立即支付
              </el-button>
           </div>
        </div>
      </template>
    </el-dialog>

    <!-- Publish Comment Dialog -->
    <el-dialog v-model="showCommentDialog" title="发表评价" width="500px">
      <el-form>
        <el-form-item>
          <el-input
            v-model="newCommentContent"
            type="textarea"
            :rows="4"
            placeholder="分享你的就餐体验..."
          />
        </el-form-item>
        <el-form-item>
           <el-upload
            action="#"
            v-model:file-list="newCommentImages"
            :http-request="handleHttpRequest"
            list-type="picture-card"
            :on-remove="handleRemove"
            :limit="9"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCommentDialog = false">取消</el-button>
          <el-button type="primary" @click="submitComment" :loading="submittingComment">
            发表
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Location, ArrowLeft, Phone, Loading, Close, User, ArrowDown, Star, StarFilled, Plus } from '@element-plus/icons-vue'
import defaultImage from '@/assets/images/login.jpg'
import { ElMessage } from 'element-plus'
import { getRestaurantDetail, type RestaurantDetailVO, type RestaurantPackageVO } from '@/api/food'
import { createOrder, payOrder, type OrderCreateDTO } from '@/api/order'
import { getCommentList, publishComment, likeComment, type CommentVO } from '@/api/remark'
import { uploadAvatar } from '@/api/user'
import AMapLoader from '@amap/amap-jsapi-loader'

// Global declaration for AMap
declare global {
  interface Window {
    _AMapSecurityConfig: { securityJsCode: string }
  }
}

window._AMapSecurityConfig = {
  securityJsCode: '1fbe261cba5f2b12ed91f037ec003898',
}

import type { UploadRequestOptions, UploadFile, UploadFiles } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(true)

// Map related
const mapLoaded = ref(false)
let mapInstance: any = null
let markerInstance: any = null

// Comments
const comments = ref<CommentVO[]>([])
const commentTotal = ref(0)
const commentPage = ref(1)
const hasMoreComments = ref(true)
const isFetchingComments = ref(false)
const showCommentDialog = ref(false)
const newCommentContent = ref('')
const newCommentImages = ref<any[]>([])
const submittingComment = ref(false)
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

// Data
const restaurantData = ref<Partial<RestaurantDetailVO>>({})
const showBookingDialog = ref(false)
const submitting = ref(false)
const selectedPackage = ref<RestaurantPackageVO | null>(null)

const bannerImages = computed(() => {
  if (restaurantData.value.images && restaurantData.value.images.length > 0) {
      return restaurantData.value.images
  }
  if (restaurantData.value.imageUrl) {
    return restaurantData.value.imageUrl.split(',').filter(url => url && url.trim() !== '')
  }
  return [defaultImage]
})

const bookingForm = ref({
  count: 1,
  contactName: '',
  contactPhone: '',
  payType: 2 // 默认支付宝
})

const totalPrice = computed(() => {
  if (!selectedPackage.value) return 0
  return selectedPackage.value.price * bookingForm.value.count
})

const scrollToPackages = () => {
  document.getElementById('packages-anchor')?.scrollIntoView({ behavior: 'smooth' })
}

const initMap = () => {
  let lng, lat;
  if (restaurantData.value.location && restaurantData.value.location.includes(',')) {
      [lng, lat] = restaurantData.value.location.split(',').map(Number)
  } else {
      lng = 114.51486
      lat = 38.042307
  }
  
  AMapLoader.load({
    key: "93d4ac7c4786553142265cc79021f942", 
    version: "2.0", 
    plugins: ['AMap.ToolBar', 'AMap.Scale'],
  }).then((AMap) => {
    mapInstance = new AMap.Map("restaurant-map", {
      viewMode: '2D',
      zoom: 15,
      center: [lng, lat],
      mapStyle: "amap://styles/normal",
    })
    
    markerInstance = new AMap.Marker({
      position: [lng, lat],
      title: restaurantData.value.name
    })
    mapInstance.add(markerInstance)
    mapInstance.addControl(new AMap.Scale())
    
    mapLoaded.value = true
  }).catch((e) => {
    console.error(e)
    ElMessage.error('地图加载失败')
  })
}

const openNavigation = () => {
  let lng, lat;
  if (restaurantData.value.location && restaurantData.value.location.includes(',')) {
      [lng, lat] = restaurantData.value.location.split(',')
  } else {
       return
  }
  window.open(`https://uri.amap.com/marker?position=${lng},${lat}&name=${restaurantData.value.name}`)
}

const initMapLazy = () => {
  const mapElement = document.getElementById('restaurant-map')
  if (!mapElement) return

  const observer = new IntersectionObserver((entries) => {
    const entry = entries[0]
    if (entry && entry.isIntersecting) {
      initMap()
      observer.disconnect()
    }
  })
  observer.observe(mapElement)
}

const fetchDetail = async () => {
  const id = route.params.id as string
  loading.value = true
  try {
    const res = await getRestaurantDetail(id)
    if (res.data) {
      restaurantData.value = res.data
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取详情失败')
  } finally {
    loading.value = false
    nextTick(() => {
        initMapLazy()
    })
  }
}

const fetchComments = async () => {
  if (isFetchingComments.value || !hasMoreComments.value) return
  isFetchingComments.value = true
  try {
    const res = await getCommentList(route.params.id as string, commentPage.value)
    if (res.code === 200 && res.data) {
      comments.value.push(...res.data.list)
      commentTotal.value = res.data.total
      if (comments.value.length >= res.data.total) {
        hasMoreComments.value = false
      } else {
        commentPage.value++
      }
    }
  } catch (error) {
    console.error('Failed to fetch comments:', error)
  } finally {
    isFetchingComments.value = false
  }
}

const loadMoreComments = () => {
  fetchComments()
}

const toggleCommentLike = async (comment: CommentVO) => {
  try {
    const res = await likeComment({
      liked: !comment.isLiked,
      commentId: comment.commentId
    })
    if (res.code === 200) {
      comment.isLiked = !comment.isLiked
      comment.likeCount += comment.isLiked ? 1 : -1
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('Failed to like comment:', error)
  }
}

const handleHttpRequest = async (options: UploadRequestOptions) => {
  try {
    const response = await uploadAvatar(options.file)
    if (response.code === 200) {
      // 获取到上传成功后的图片 URL
      const imageUrl = response.data
      
      // 更新 Element Plus 内部维护的文件列表状态
      const file = newCommentImages.value.find(f => f.uid === options.file.uid)
      if (file) {
        file.url = imageUrl
        file.status = 'success'
        file.response = imageUrl
      }
      
      options.onSuccess(imageUrl)
    } else {
      options.onError(new Error(response.msg) as any)
      ElMessage.error(response.msg || '上传失败')
    }
  } catch (error) {
    options.onError(error as any)
    ElMessage.error('图片上传失败')
  }
}

const handleRemove = (uploadFile: UploadFile, uploadFiles: UploadFiles) => {
  // 当用户移除图片时，同步更新绑定列表
  newCommentImages.value = uploadFiles
}

const submitComment = async () => {
  if (!newCommentContent.value.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  submittingComment.value = true
  try {
    // 从 el-upload 的 fileList 结构中提取出真实的 url 数组，并过滤掉未上传成功的
    const imageUrls = newCommentImages.value
      .map(file => file.url || file.response)
      .filter(url => url && !url.startsWith('blob:'))

    const res = await publishComment({
      targetId: route.params.id as string,
      rating: 5, // 默认好评
      content: newCommentContent.value,
      imageUrl: imageUrls // 传回数组形式，与后端 List<String> 对应
    })
    if (res.code === 200) {
      ElMessage.success('评价成功')
      showCommentDialog.value = false
      newCommentContent.value = ''
      newCommentImages.value = []
      
      commentPage.value = 1
      comments.value = []
      hasMoreComments.value = true
      fetchComments()
    } else {
      ElMessage.error(res.msg || '评价失败')
    }
  } catch (error) {
    console.error('Failed to publish comment:', error)
    ElMessage.error('评价失败')
  } finally {
    submittingComment.value = false
  }
}

onMounted(async () => {
  fetchDetail()
  fetchComments()
})

onUnmounted(() => {
  if (mapInstance) {
    mapInstance.destroy()
  }
})

const handleBuyPackage = (pkg: RestaurantPackageVO) => {
  selectedPackage.value = pkg
  bookingForm.value = {
    count: 1,
    contactName: '',
    contactPhone: '',
    payType: 2
  }
  showBookingDialog.value = true
}

const confirmBooking = async () => {
  if (!bookingForm.value.contactName) {
    ElMessage.warning('请输入联系人姓名')
    return
  }
  if (!bookingForm.value.contactPhone) {
    ElMessage.warning('请输入联系手机')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(bookingForm.value.contactPhone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }

  submitting.value = true
  try {
    const restaurantId = route.params.id as string
    if (!restaurantId || !selectedPackage.value) {
        ElMessage.error('餐厅或套餐信息缺失')
        return
    }

    // 对于团购，可能不需要具体使用时间，这里传当前时间作为下单时间，或者让用户选时间。目前按简易版处理，传当前时间。
    const now = new Date()
    const orderTime = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:00`

    const orderDTO: OrderCreateDTO = {
        type: 3, // 3-餐厅预订
        targetId: restaurantId,
        targetName: restaurantData.value.name || '未知餐厅',
        contactName: bookingForm.value.contactName,
        contactPhone: bookingForm.value.contactPhone,
        useStartTime: orderTime,
        useEndTime: orderTime,
        items: Array(bookingForm.value.count).fill({
            skuId: selectedPackage.value.id,
            skuName: selectedPackage.value.name,
            price: selectedPackage.value.price,
            visitorName: bookingForm.value.contactName,
            visitorIdCard: ''
        }),
        payType: bookingForm.value.payType
    }

    const createRes = await createOrder(orderDTO)
    if (createRes.code === 200 && createRes.data) {
        const orderId = createRes.data
        ElMessage.success('订单创建成功，正在跳转支付...')
        
        const payRes = await payOrder(orderId, bookingForm.value.payType)
        if (payRes.code === 200 && payRes.data) {
            const payContent = payRes.data
            
            if (payContent.startsWith('http')) {
                window.open(payContent, '_blank')
            } else {
                const div = document.createElement('div')
                div.innerHTML = payContent
                const form = div.getElementsByTagName('form')[0]
                if (form) {
                    document.body.appendChild(div)
                    form.submit()
                } else {
                    ElMessage.error('支付数据解析失败')
                }
            }
            
            showBookingDialog.value = false
        } else {
            ElMessage.error(payRes.msg || '发起支付失败')
        }
    } else {
        ElMessage.error(createRes.msg || '创建订单失败')
    }
  } catch (e) {
      console.error(e)
      ElMessage.error('系统异常，请稍后重试')
  } finally {
      submitting.value = false
  }
}
</script>

<style scoped>
.package-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.package-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s;
}

.package-card:hover {
  border-color: #cbd5e1;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.package-info {
  flex: 1;
}

.pkg-name {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px;
}

.pkg-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 8px;
}

.pkg-sales {
  font-size: 12px;
  color: #94a3b8;
}

.package-action {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
}

.pkg-price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.pkg-price {
  font-size: 24px;
  font-weight: 800;
  color: #ef4444;
}

.pkg-price .curr {
  font-size: 14px;
  margin-right: 2px;
}

.pkg-original {
  font-size: 14px;
  color: #94a3b8;
  text-decoration: line-through;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.review-summary {
  display: flex;
  align-items: center;
  gap: 12px;
}

.big-score {
  font-size: 24px;
  font-weight: 800;
  color: #f56c6c;
}

.total-reviews {
  color: #909399;
  font-size: 14px;
}

.comment-list-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.comment-item {
  display: flex;
  gap: 16px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.comment-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.comment-body {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.username {
  font-weight: 600;
  color: #303133;
}

.date {
  color: #909399;
  font-size: 13px;
}

.comment-text {
  color: #606266;
  line-height: 1.6;
  margin: 0 0 12px;
  white-space: pre-wrap;
}

.comment-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.comment-img-item {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  cursor: pointer;
}

.comment-actions {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 14px;
}

.like-action {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  transition: color 0.3s;
}

.like-action:hover, .like-action.is-liked {
  color: #409eff;
}

.load-more-comments {
  text-align: center;
  padding: 16px 0;
  color: #409eff;
  cursor: pointer;
  font-size: 14px;
}

.load-more-comments:hover {
  opacity: 0.8;
}

.no-more-text {
  text-align: center;
  color: #909399;
  font-size: 14px;
  padding: 16px 0;
}

/* Hero Header Section - Removed */

.common-layout.restaurant-theme {
  min-height: 100vh;
  background-color: #fff9f0; /* Very soft warm orange/yellow background for food */
  position: relative;
}

.page-container {
  position: relative;
  z-index: 1;
}

.main-content {
  padding: 0;
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.detail-container {
  width: 100%;
  max-width: 1140px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

.nav-header {
  padding: 16px 0;
  margin-bottom: 10px;
}

.nav-header .el-button {
  color: #606266;
  font-size: 15px;
  font-weight: 500;
}
.nav-header .el-button:hover {
  color: #e6a23c;
}

.hotel-overview-card {
  display: flex;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(230, 162, 60, 0.12); /* Warm shadow for food */
  margin-bottom: 32px;
  height: 380px;
  border: 1px solid #faecd8;
}

.overview-left-gallery {
  flex: 1.2;
  position: relative;
  background: #000;
}

.overview-carousel-img {
  width: 100%;
  height: 100%;
}

.overview-right-info {
  flex: 1;
  padding: 32px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  border-left: 1px solid #f2f6fc;
}

.info-header {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
}

.title-badges {
  display: flex;
  gap: 8px;
  align-items: center;
}

.hotel-title {
  font-size: 24px;
  font-weight: 800;
  color: #303133;
  margin: 12px 0;
  line-height: 1.4;
  display: block;
  width: 100%;
}

.hotel-grade {
  font-size: 12px;
  color: #409eff;
  background: #ecf5ff;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 600;
}

.rating-badge {
  display: inline-flex;
  align-items: center;
  background: #409eff;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  gap: 4px;
}

.address-row {
  display: flex;
  align-items: center;
  color: #606266;
  font-size: 15px;
  gap: 6px;
}

.info-footer {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.price-box-lg {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.price-row {
  color: #303133;
  display: flex;
  align-items: baseline;
}

.price-row .amount {
  font-size: 40px;
  font-weight: 800;
  color: #f56c6c;
  line-height: 1;
  margin: 0 4px;
}

.price-row .currency {
  font-size: 20px;
  font-weight: 600;
  color: #f56c6c;
}

.price-row .unit {
  font-size: 14px;
  color: #909399;
}

.tax-tip {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.action-btns-lg {
  display: flex;
  gap: 16px;
  align-items: center;
}

.reserve-btn-main {
  flex: 1;
  height: 48px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 24px;
  background: linear-gradient(135deg, #409eff 0%, #3a8ee6 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transition: all 0.3s;
}

.reserve-btn-main:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.content-wrapper-vertical {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

.section-block {
  background: #fff;
  border-radius: 20px;
  padding: 32px;
  box-shadow: 0 8px 30px rgba(230, 162, 60, 0.08); /* Warm food shadow */
  border: 1px solid #faecd8;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
  margin: 0 0 24px;
  display: flex;
  align-items: center;
}

.map-large-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  background: #fff;
  border: 1px solid #ebeef5;
}

.map-container-lg {
  width: 100%;
  height: 400px;
}

.map-info-bar {
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-top: 1px solid #ebeef5;
}

.address-lg {
  font-size: 16px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.about-grid {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  gap: 24px;
}

.about-card {
  background: #f9fafb;
  padding: 24px;
  border-radius: 12px;
}

.about-card h3 {
  margin: 0 0 16px;
  font-size: 18px;
  color: #303133;
  font-weight: 700;
}

.about-card p {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.policy-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.policy-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  padding-bottom: 8px;
  border-bottom: 1px dashed #ebeef5;
}

.policy-row:last-child {
  border-bottom: none;
}

.policy-row .label {
  color: #909399;
}

.policy-row .val {
  color: #303133;
  font-weight: 500;
}

.contact-lg {
  font-size: 18px;
  color: #003580;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

@media (max-width: 992px) {
  .hotel-overview-card {
    flex-direction: column;
    height: auto;
  }
  
  .overview-left-gallery {
    height: 240px;
  }
  
  .about-grid {
    grid-template-columns: 1fr;
  }
}

/* Booking Dialog */
:deep(.premium-dialog) {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}

:deep(.premium-dialog .el-dialog__header) {
  margin: 0;
  padding: 0;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.premium-dialog .el-dialog__body) {
  padding: 0;
}

:deep(.premium-dialog .el-dialog__footer) {
  padding: 0;
}

.booking-dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
}

.header-title {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title-main { font-size: 18px; font-weight: 700; color: #111827; }

.booking-content-premium {
  background: #fff;
}

.booking-top-summary {
  background: #f8f9fc;
  padding: 20px 24px;
  border-bottom: 1px solid #eaecf0;
}

.room-summary-row {
  display: flex;
  gap: 16px;
  align-items: center;
}

.room-thumb-mini {
  width: 80px;
  height: 60px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
  border: 1px solid #e5e7eb;
}

.room-thumb-mini .el-image { width: 100%; height: 100%; }

.room-info-mini {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.ri-name { font-size: 16px; font-weight: 700; color: #111827; }
.ri-tags { font-size: 13px; color: #6b7280; }

.price-total-mini {
  text-align: right;
}

.pt-label { font-size: 12px; color: #6b7280; margin-bottom: 2px; }
.pt-amount { font-size: 24px; font-weight: 800; color: #ef4444; line-height: 1; }
.pt-amount .curr { font-size: 14px; font-weight: 600; margin-right: 2px; }

.booking-form-container {
  padding: 24px 24px 8px;
}

.form-grid-row {
  display: flex;
  gap: 20px;
}

.grid-item {
  flex: 1;
}

.elegant-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.guest-info-block {
  background-color: #f8fafc;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
  border: 1px solid #e2e8f0;
}

.block-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.block-title::before {
  content: '';
  display: block;
  width: 4px;
  height: 16px;
  background-color: #3b82f6;
  margin-right: 8px;
  border-radius: 2px;
}

.elegant-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
  padding-bottom: 6px;
}

.elegant-form :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #e5e7eb inset;
}

.elegant-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #d1d5db inset;
}

.elegant-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset !important;
}

.dialog-footer-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-top: 1px solid #f0f0f0;
  background: #fff;
}

.price-text {
  font-size: 20px;
  font-weight: 700;
  color: #ef4444;
}

.right-actions {
  display: flex;
  gap: 12px;
}

.confirm-pay-btn {
  padding: 10px 24px;
  font-weight: 600;
  font-size: 15px;
  border-radius: 6px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
}

.confirm-pay-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.3);
}
</style>