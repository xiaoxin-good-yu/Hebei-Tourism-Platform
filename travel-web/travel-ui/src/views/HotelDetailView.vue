<template>
  <div class="common-layout hotel-theme">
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

          <div class="content-wrapper">
             <div class="left-column">
                <el-skeleton animated :rows="10" />
             </div>
             <div class="right-column">
                <el-skeleton animated :rows="5" />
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

          <!-- Hotel Overview Section -->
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
                      <span class="hotel-grade" v-if="hotelData.typecode">{{ hotelData.typecode }}</span>
                      <div class="rating-badge" v-if="hotelData.rating">
                        <span class="score">{{ hotelData.rating }}</span>
                        <span class="text">超棒</span>
                      </div>
                   </div>
                   <!-- Force Title Render -->
                   <div class="hotel-title">{{ hotelData.hotelName || '加载中...' }}</div>
                   <div class="address-row">
                      <el-icon><Location /></el-icon>
                      <span>{{ hotelData.address }}</span>
                   </div>
               </div>
               
               <div class="info-footer">
                  <div class="price-box-lg">
                     <div class="price-row">
                       <span class="currency">¥</span>
                       <span class="amount">{{ hotelData.minPrice || hotelData.cost }}</span>
                       <span class="unit">起</span>
                     </div>
                     <div class="tax-tip">已含税费，免费取消</div>
                  </div>
                  
                  <div class="action-btns-lg">
                      <div class="icon-actions">
                        <el-button circle size="large" :type="isCollected ? 'warning' : ''" @click="toggleCollection">
                          <el-icon><StarFilled v-if="isCollected" /><Star v-else /></el-icon>
                        </el-button>
                        <el-button circle size="large" :type="isLiked ? 'danger' : ''" @click="toggleLike">
                          <el-icon><HeartWithType v-if="isLiked" /><Heart v-else /></el-icon>
                        </el-button>
                      </div>
                      <el-button type="primary" class="reserve-btn-main" @click="scrollToRooms">
                        立即预订
                      </el-button>
                  </div>
               </div>
            </div>
          </div>

          <!-- Main Content Grid -->
          <div class="content-wrapper-vertical">
            
            <!-- Amenities (Simple) -->
            <div class="amenities-section">
                 <div class="amenity-item" v-for="(item, idx) in displayedAmenities" :key="idx">
                   <el-icon class="amenity-icon"><component :is="item.icon" /></el-icon>
                   <span>{{ item.name }}</span>
                 </div>
            </div>

            <!-- 1. Rooms Section -->
            <div class="section-block" id="rooms-anchor">
              <div class="section-header-row">
                <h2 class="section-title">房型预订</h2>
                
                <!-- Optimized Date Filter -->
                <div class="date-filter-box">
                  <el-date-picker
                    v-model="dateRange"
                    type="daterange"
                    range-separator="-"
                    start-placeholder="入住日期"
                    end-placeholder="离店日期"
                    format="MM月DD日"
                    value-format="YYYY-MM-DD"
                    :disabled-date="disabledDate"
                    :clearable="false"
                    @change="handleDateChange"
                    class="room-date-picker"
                    :prefix-icon="Calendar"
                  />
                  <div class="stay-info">
                    <span class="stay-label">共</span>
                    <span class="stay-count">{{ stayDays }}</span>
                    <span class="stay-label">晚</span>
                  </div>
                </div>
              </div>
              
              <!-- Table Header -->
              <div class="room-table-header">
                   <div class="th-room">房型信息</div>
                   <div class="th-bed">床型</div>
                   <div class="th-policy">政策</div>
                   <div class="th-stock">剩余房量</div>
                   <div class="th-price">价格</div>
                   <div class="th-action"></div>
              </div>

              <div class="room-list-v2">
                <template v-if="hotelData.rooms && hotelData.rooms.length > 0">
                  <div class="room-row" v-for="room in hotelData.rooms" :key="room.id">
                    <div class="td-room">
                      <div class="room-thumb" @click="previewRoomImage(room.imageUrl)">
                        <el-image :src="room.imageUrl || defaultImage" fit="cover" />
                      </div>
                      <div class="room-basic-info">
                         <div class="name">{{ room.name }}</div>
                         <div class="size">{{ room.area }}</div>
                         <div class="tags">
                           <span class="mini-tag" v-for="tag in room.tags" :key="tag">{{ tag }}</span>
                         </div>
                      </div>
                    </div>
                    <div class="td-bed">
                      <el-icon><User /></el-icon> {{ room.bed }}
                      <div class="sub-text">2人入住</div>
                    </div>
                    <div class="td-policy">
                       <div class="policy-green"><el-icon><Check /></el-icon> 免费取消</div>
                       <div class="policy-gray">需14:00后入住</div>
                    </div>
                    <!-- Stock Display (Standalone Column) -->
                    <div class="td-stock">
                       <div class="stock-info" v-if="room.stock !== undefined">
                          <span :class="{'low-stock': room.stock < 5, 'has-stock': room.stock >= 5}">
                             {{ room.stock > 0 ? `剩余 ${room.stock} 间` : '已售罄' }}
                          </span>
                       </div>
                    </div>
                    <div class="td-price">
                       <div class="price-display">
                         <span class="symbol">¥</span>
                         <span class="num">{{ room.price }}</span>
                       </div>
                       <div class="tax-tip">已含税费</div>
                    </div>
                    <div class="td-action">
                       <el-button type="primary" :disabled="room.stock === 0" @click="handleBookRoom(room)">
                         {{ room.stock === 0 ? '满房' : '预订' }}
                       </el-button>
                    </div>
                  </div>
                </template>
                <el-empty v-else description="暂无房型信息" />
              </div>
            </div>

            <!-- 2. Reviews Section -->
            <div class="section-block" id="comments">
              <div class="section-header">
                <h2 class="section-title">真实住客评价 ({{ commentTotal }})</h2>
                <div class="review-summary">
                   <span class="big-score">{{ hotelData.rating }}</span>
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
                      <span class="action-btn-text" @click="toggleReplyInput(comment.commentId, { id: comment.userId, name: comment.nickName }, comment.commentId)">
                        <el-icon><ChatDotRound /></el-icon> {{ comment.replyCount > 0 ? comment.replyCount : '回复' }}
                      </span>
                      <span class="like-action" @click="toggleCommentLike(comment)" :class="{ 'is-liked': comment.isLiked }">
                        <el-icon v-if="comment.isLiked"><StarFilled /></el-icon>
                        <el-icon v-else><Star /></el-icon> 
                        {{ comment.likeCount }}
                      </span>
                    </div>

                    <!-- Reply Section -->
                    <div class="reply-section" v-if="comment.replyCount > 0">
                      <div class="reply-trigger" @click="toggleReplies(comment)" v-if="!replyMap[comment.commentId]">
                        查看 {{ comment.replyCount }} 条回复 <el-icon><ArrowDown /></el-icon>
                      </div>
                      
                      <div class="reply-list" v-else>
                        <div v-for="reply in replyMap[comment.commentId]" :key="reply.commentId" class="reply-item">
                          <el-avatar :size="24" :src="reply.avatar" class="reply-avatar">{{ reply.nickName ? reply.nickName.charAt(0) : 'U' }}</el-avatar>
                          <div class="reply-content-box">
                            <div class="reply-user-line">
                              <span class="reply-username">{{ reply.nickName }}</span>
                              <span v-if="reply.replyUserName && reply.replyToUserId !== comment.userId" class="reply-to-text">
                                回复 <span class="reply-target">@{{ reply.replyUserName }}</span>
                              </span>
                            </div>
                            <div class="reply-text">{{ reply.content }}</div>
                            <div class="reply-footer">
                              <span class="reply-time">{{ new Date(reply.createTime).toLocaleDateString() }}</span>
                              <div class="reply-actions-right">
                                <span class="like-action-small" @click="toggleCommentLike(reply)" :class="{ 'is-liked': reply.isLiked }">
                                  <el-icon v-if="reply.isLiked"><StarFilled /></el-icon>
                                  <el-icon v-else><Star /></el-icon> 
                                  {{ reply.likeCount || 0 }}
                                </span>
                                <span class="reply-action" @click="toggleReplyInput(comment.commentId, { id: reply.userId, name: reply.nickName }, reply.commentId)">
                                  回复
                                </span>
                              </div>
                            </div>
                          </div>
                        </div>
                        <!-- Load More Replies -->
                        <div v-if="replyHasMoreMap[comment.commentId]" class="reply-trigger load-more-trigger" @click.stop="loadMoreReplies(comment.commentId)">
                           查看更多回复 <el-icon><ArrowDown /></el-icon>
                        </div>
                        <!-- Collapse Replies -->
                        <div class="reply-trigger collapse-trigger" @click="toggleReplies(comment)">
                          收起回复 <el-icon><ArrowUp /></el-icon>
                        </div>
                      </div>
                    </div>

                    <!-- Reply Input -->
                    <div class="reply-input-box" v-if="showReplyInput === comment.commentId">
                      <el-input
                        v-model="replyContent"
                        :placeholder="replyTargetUser ? `回复 @${replyTargetUser.name}` : '发布你的回复...'"
                        class="reply-input"
                        @keyup.enter="submitReply(comment.commentId)"
                      >
                        <template #append>
                          <el-button @click="submitReply(comment.commentId)">发送</el-button>
                        </template>
                      </el-input>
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

            <!-- 3. Location/Map Section -->
            <div class="section-block" id="map-anchor">
               <h2 class="section-title">酒店位置</h2>
               <div class="map-large-card">
                  <div id="hotel-map" class="map-container-lg">
                    <div class="map-placeholder" v-if="!mapLoaded">
                      <el-icon class="map-icon is-loading"><Loading /></el-icon>
                    </div>
                  </div>
                  <div class="map-info-bar">
                     <div class="address-lg">
                        <el-icon><Location /></el-icon> {{ hotelData.address }}
                     </div>
                     <el-button type="primary" @click="openNavigation">查看路线导航</el-button>
                  </div>
               </div>
            </div>

            <!-- 4. About Hotel Section -->
            <div class="section-block">
              <h2 class="section-title">关于此酒店</h2>
              <div class="about-grid">
                 <div class="about-card">
                    <h3>酒店介绍</h3>
                    <p>{{ hotelData.description || '暂无详细介绍。' }}</p>
                 </div>
                 <div class="about-card">
                    <h3>住宿规定</h3>
                    <div class="policy-list">
                      <div class="policy-row">
                         <span class="label">入住时间</span>
                         <span class="val">14:00后</span>
                      </div>
                      <div class="policy-row">
                         <span class="label">退房时间</span>
                         <span class="val">12:00前</span>
                      </div>
                      <div class="policy-row">
                         <span class="label">儿童政策</span>
                         <span class="val">欢迎儿童入住</span>
                      </div>
                    </div>
                 </div>
                 <div class="about-card">
                    <h3>联系方式</h3>
                    <div class="contact-lg">
                      <el-icon><Phone /></el-icon> {{ hotelData.phone || '暂无电话' }}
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
            <span class="title-main">确认预订</span>
          </div>
          <el-button circle class="close-btn" @click="close">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </template>

      <div class="booking-content-premium" v-if="bookingRoom">
        <!-- Top Section: Room & Price Info -->
        <div class="booking-top-summary">
           <div class="room-summary-row">
              <div class="room-thumb-mini">
                 <el-image :src="bookingRoom.imageUrl || defaultImage" fit="cover" />
              </div>
              <div class="room-info-mini">
                 <div class="ri-name">{{ bookingRoom.name }}</div>
                 <div class="ri-tags">{{ bookingRoom.bed }} · {{ bookingRoom.area }}</div>
                 <div class="ri-dates">
                    {{ dateRange[0] }} 入住 - {{ dateRange[1] }} 离店 ({{ stayDays }}晚)
                 </div>
              </div>
              <div class="price-total-mini">
                 <div class="pt-label">订单总额</div>
                 <div class="pt-amount">
                    <span class="curr">¥</span>{{ totalPrice }}
                 </div>
              </div>
           </div>
           
           <div class="policy-bar">
              <el-icon><Check /></el-icon> 
              <span>入住当天18:00前可免费取消</span>
           </div>
        </div>

        <!-- Main Form Section -->
        <div class="booking-form-container">
           <el-form :model="bookingForm" label-position="top" class="elegant-form">
              <div class="form-grid-row">
                 <el-form-item label="房间数量" class="grid-item">
                    <el-input-number 
                       v-model="bookingForm.roomCount" 
                       :min="1" 
                       :max="bookingRoom.stock || 5" 
                       style="width: 100%"
                       size="large"
                    />
                 </el-form-item>
                 <el-form-item label="联系手机" class="grid-item">
                    <el-input 
                       v-model="bookingForm.contactPhone" 
                       placeholder="接收预订短信" 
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

              <template v-for="(guest, index) in bookingForm.guests" :key="index">
                 <div class="guest-info-block">
                    <div class="block-title">房间 {{ index + 1 }} 住客信息</div>
                    <el-form-item label="住客姓名" required>
                       <el-input 
                          v-model="guest.name" 
                          placeholder="请输入实际入住人姓名" 
                          :prefix-icon="User" 
                          size="large"
                       />
                    </el-form-item>
      
                    <el-form-item label="身份证号" required>
                       <el-input 
                          v-model="guest.idCard" 
                          placeholder="请输入18位身份证号码" 
                          :prefix-icon="Postcard" 
                          size="large"
                          maxlength="18"
                       />
                    </el-form-item>
                 </div>
              </template>
           </el-form>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer-actions">
           <div class="left-action">
              <span class="price-text">¥{{ totalPrice }}</span>
              <span class="detail-link">明细</span>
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

    <!-- Comment Dialog -->
    <el-dialog 
      v-model="showCommentDialog" 
      title="发表评价" 
      width="600px"
      class="comment-dialog-premium"
      align-center
      destroy-on-close
    >
      <div class="comment-form-container">
        <el-form :model="commentForm" label-position="top">
          <!-- 评分区域 -->
          <div class="rating-section-premium">
            <div class="rating-title">入住体验</div>
            <el-rate 
              v-model="commentForm.rating" 
              size="large" 
              :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
              show-text
              :texts="['极差', '失望', '一般', '满意', '超棒']"
            />
          </div>
          
          <!-- 内容区域 -->
          <div class="content-section">
            <el-form-item class="content-item">
              <el-input 
                v-model="commentForm.content" 
                type="textarea" 
                :rows="5" 
                placeholder="分享您的入住体验，房间环境、服务质量如何？" 
                maxlength="500"
                show-word-limit
                class="premium-textarea"
              />
            </el-form-item>
          </div>

          <!-- 图片上传区域 -->
          <div class="upload-section">
            <div class="upload-header">
              <span class="upload-label">添加图片</span>
              <span class="upload-tip">最多上传 9 张</span>
            </div>
            <el-upload
              v-model:file-list="commentForm.fileList"
              action="#"
              list-type="picture-card"
              :http-request="handleUpload"
              :on-preview="handlePreview"
              :on-remove="handleRemove"
              accept="image/*"
              :limit="9"
              class="premium-upload"
            >
              <div class="upload-placeholder">
                <el-icon class="upload-icon"><Camera /></el-icon>
                <span class="upload-text">添加图片</span>
              </div>
            </el-upload>
          </div>
        </el-form>
      </div>
      
      <template #footer>
        <div class="dialog-footer-premium">
          <el-button @click="showCommentDialog = false" size="large" class="cancel-btn">取消</el-button>
          <el-button type="primary" @click="submitComment" size="large" class="submit-btn-premium">发布评价</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- Image Preview Helper -->
    <el-image-viewer 
       v-if="showImageViewer" 
       :url-list="[previewImage]" 
       @close="showImageViewer = false" 
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Location, Star, StarFilled, Position, MapLocation, Pointer, ArrowLeft, Timer, Phone, Ticket, Picture, Loading, Check, User, Calendar, Close, Plus, Minus, Postcard, Menu, Right, Camera, ChatDotRound, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import defaultImage from '@/assets/images/login.jpg'
import { ElMessage, type UploadRequestOptions, type UploadUserFile, type UploadFile, type UploadFiles } from 'element-plus'
import { getHotelDetail, type HotelDetailVO, type RoomVO, collectHotel, checkCollection, likeHotel, checkLike } from '@/api/hotel'
import { getCommentList, publishComment, publishReply, likeComment, checkLikes, type CommentVO, type ReplyVO, getReplyList } from '@/api/remark'
import { uploadAvatar } from '@/api/user'
import { createOrder, payOrder, type OrderCreateDTO } from '@/api/order'
import AMapLoader from '@amap/amap-jsapi-loader'

const Heart = Star
const HeartWithType = StarFilled

// Global declaration for AMap
declare global {
  interface Window {
    _AMapSecurityConfig: { securityJsCode: string }
  }
}

window._AMapSecurityConfig = {
  securityJsCode: '1fbe261cba5f2b12ed91f037ec003898',
}

const route = useRoute()
const router = useRouter()
const loading = ref(true)

// Map related
const mapLoaded = ref(false)
let mapInstance: any = null
let markerInstance: any = null

// Data
const hotelData = ref<Partial<HotelDetailVO>>({})
const isCollected = ref(false)
const isLiked = ref(false)
const showCommentDialog = ref(false)

const showImageViewer = ref(false)
const previewImage = ref('')

// Date State
const dateRange = ref<[string, string]>(['', ''])
const stayDays = computed(() => {
  if (!dateRange.value || !dateRange.value[0] || !dateRange.value[1]) return 0
  const start = new Date(dateRange.value[0])
  const end = new Date(dateRange.value[1])
  const diffTime = Math.abs(end.getTime() - start.getTime())
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24)) 
})

const disabledDate = (time: Date) => {
  return time.getTime() < Date.now() - 8.64e7 // Disable past dates
}

const handleDateChange = () => {
  // Reload rooms with new date range
  fetchDetail()
}

// Amenities Configuration
  const displayedAmenities = computed(() => {
    // In a real app, this would be derived from hotelData.amenities or tags
    // Here we simulate different amenities based on hotel type or random
    const base = [
      { icon: Check, name: '高速Wi-Fi' },
      { icon: Check, name: '24小时热水' },
      { icon: User, name: '前台服务' },
    ]
    
    const cost = hotelData.value.cost || 0
    if (hotelData.value.typecode?.includes('豪华') || cost > 500) {
        base.push({ icon: Check, name: '行政酒廊' })
        base.push({ icon: Check, name: '西餐厅' })
        base.push({ icon: Check, name: '接送机服务' })
    } else {
        base.push({ icon: Check, name: '行李寄存' })
        base.push({ icon: Check, name: '独立卫浴' })
    }
    
    return base
  })

const bannerImages = computed(() => {
  if (hotelData.value.images && hotelData.value.images.length > 0) {
      return hotelData.value.images
  }
  if (hotelData.value.imageUrl) {
    return hotelData.value.imageUrl.split(',').filter(url => url && url.trim() !== '')
  }
  return [defaultImage]
})

const commentForm = ref({
  rating: 5,
  content: '',
  fileList: [] as UploadUserFile[]
})

const comments = ref<CommentVO[]>([])
const replyMap = ref<Record<string, ReplyVO[]>>({})
const replyPageMap = ref<Record<string, number>>({})
const replyHasMoreMap = ref<Record<string, boolean>>({})
const showReplyInput = ref<string>('')
const replyContent = ref('')
const replyTargetUser = ref<{ id: string, name: string } | null>(null)
const currentReplyPid = ref<string>('')

const commentPage = ref(1)
const hasMoreComments = ref(true)
const isFetchingComments = ref(false)
const commentTotal = ref(0)
const isSubmittingComment = ref(false)

const fetchComments = async (id: string, isLoadMore = false) => {
  if (isFetchingComments.value) return
  isFetchingComments.value = true

  try {
    const page = isLoadMore ? commentPage.value + 1 : 1
    const res = await getCommentList(id, page)
    if (res.code === 200) {
      const data = res.data || { list: [], total: 0 }
      const list = data.list || []
      
      const ids = list.map(c => c.commentId)
      if (ids.length > 0) {
        try {
          const checkRes = await checkLikes(ids)
          if (checkRes.code === 200) {
            const likedSet = new Set(checkRes.data)
            list.forEach(c => {
              c.isLiked = likedSet.has(c.commentId)
            })
          }
        } catch (e) {
          console.error('检查点赞状态失败', e)
        }
      }

      if (isLoadMore) {
        comments.value.push(...list)
        commentPage.value = page
      } else {
        comments.value = list
        commentPage.value = 1
      }
      
      commentTotal.value = data.total || 0
      hasMoreComments.value = list.length === 5 && comments.value.length < (data.total || 0)
    }
  } catch (e) {
    console.error('获取评论失败', e)
  } finally {
    isFetchingComments.value = false
  }
}

const loadMoreComments = () => {
  if (hasMoreComments.value && !isFetchingComments.value) {
    fetchComments(route.params.id as string, true)
  }
}

const fetchReplies = async (rootId: string, isLoadMore = false) => {
  const currentPage = replyPageMap.value[rootId] || 1
  const page = isLoadMore ? currentPage + 1 : 1

  try {
    const res = await getReplyList(route.params.id as string, rootId, page)
    if (res.code === 200) {
      const data = res.data || { list: [], total: 0 }
      const list = data.list || []
      
      const ids = list.map(r => r.commentId)
      if (ids.length > 0) {
        try {
          const checkRes = await checkLikes(ids)
          if (checkRes.code === 200) {
            const likedSet = new Set(checkRes.data)
            list.forEach(r => {
              r.isLiked = likedSet.has(r.commentId)
            })
          }
        } catch (e) {
          console.error('检查回复点赞状态失败', e)
        }
      }

      if (isLoadMore) {
        if (!replyMap.value[rootId]) replyMap.value[rootId] = []
        replyMap.value[rootId].push(...list)
        replyPageMap.value[rootId] = page
      } else {
        replyMap.value[rootId] = list
        replyPageMap.value[rootId] = 1
      }
      
      replyHasMoreMap.value[rootId] = list.length === 5 && replyMap.value[rootId].length < (data.total || 0)
    }
  } catch (e) {
    console.error('获取回复失败', e)
  }
}

const loadMoreReplies = (rootId: string) => {
  fetchReplies(rootId, true)
}

const toggleReplyInput = (commentId: string, user?: { id: string, name: string }, pid?: string) => {
  const targetPid = pid || commentId

  if (showReplyInput.value === commentId && currentReplyPid.value === targetPid) {
    showReplyInput.value = ''
    replyContent.value = ''
    replyTargetUser.value = null
    currentReplyPid.value = ''
    return
  }
  
  showReplyInput.value = commentId
  replyContent.value = ''
  
  if (user) {
    replyTargetUser.value = user
    currentReplyPid.value = targetPid
  } else {
    const comment = comments.value.find(c => c.commentId === commentId)
    if (comment) {
      replyTargetUser.value = { id: comment.userId, name: comment.nickName }
    } else {
      replyTargetUser.value = null
    }
    currentReplyPid.value = commentId
  }
}

const submitReply = async (rootId: string) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  try {
    const res = await publishReply({
      targetId: route.params.id as string,
      content: replyContent.value,
      replyToUserId: replyTargetUser.value?.id || '',
      pid: currentReplyPid.value,
      rootId: rootId
    })

    if (res.code === 200) {
      ElMessage.success('回复成功')
      replyContent.value = ''
      showReplyInput.value = ''
      replyTargetUser.value = null
      await fetchReplies(rootId)
      const comment = comments.value.find(c => c.commentId === rootId)
      if (comment) {
        comment.replyCount = (comment.replyCount || 0) + 1
      }
    } else {
      ElMessage.error(res.msg || '回复失败')
    }
  } catch (e) {
    ElMessage.error('回复出错')
    console.error(e)
  }
}

const toggleReplies = async (comment: CommentVO) => {
  if (replyMap.value[comment.commentId]) {
    delete replyMap.value[comment.commentId]
    return
  }
  await fetchReplies(comment.commentId)
}

const toggleCommentLike = async (comment: CommentVO | ReplyVO) => {
  const isLiked = !!comment.isLiked
  try {
    const res = await likeComment({
      liked: !isLiked,
      commentId: comment.commentId
    })
    
    if (res.code === 200) {
      comment.isLiked = !isLiked
      if (comment.isLiked) {
        comment.likeCount = (comment.likeCount || 0) + 1
        ElMessage.success('点赞成功')
      } else {
        comment.likeCount = Math.max((comment.likeCount || 0) - 1, 0)
        ElMessage.success('取消点赞')
      }
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

// 上传图片处理
const handleUpload = async (options: UploadRequestOptions) => {
  try {
    const res = await uploadAvatar(options.file)
    if (res.code === 200 && res.data) {
      // 显式更新 fileList 中的文件状态和 url
      const file = commentForm.value.fileList.find(f => f.uid === options.file.uid)
      if (file) {
        file.url = res.data
        file.status = 'success'
        file.response = res.data
      }
      options.onSuccess(res.data)
    } else {
      ElMessage.error(res.msg || '上传失败')
      options.onError(new Error(res.msg) as any)
    }
  } catch (e) {
    ElMessage.error('上传出错')
    options.onError(e as any)
  }
}

const handleRemove = (uploadFile: UploadFile, uploadFiles: UploadFiles) => {
  console.log('Remove file:', uploadFile)
}

const handlePreview = (uploadFile: UploadFile) => {
  if (uploadFile.url) {
    window.open(uploadFile.url, '_blank')
  }
}

const initMap = () => {
  let lng, lat;
  if (hotelData.value.location && hotelData.value.location.includes(',')) {
      [lng, lat] = hotelData.value.location.split(',').map(Number)
  } else {
      lng = 114.51486
      lat = 38.042307
  }
  
  AMapLoader.load({
    key: "93d4ac7c4786553142265cc79021f942", 
    version: "2.0", 
    plugins: ['AMap.ToolBar', 'AMap.Scale'],
  }).then((AMap) => {
    mapInstance = new AMap.Map("hotel-map", {
      viewMode: '2D',
      zoom: 15,
      center: [lng, lat],
      mapStyle: "amap://styles/normal",
    })
    
    markerInstance = new AMap.Marker({
      position: [lng, lat],
      title: hotelData.value.hotelName
    })
    mapInstance.add(markerInstance)
    
    // Minimal controls for small map
    mapInstance.addControl(new AMap.Scale())
    
    mapLoaded.value = true
  }).catch((e) => {
    console.error(e)
    ElMessage.error('地图加载失败')
  })
}

const openNavigation = () => {
  let lng, lat;
  if (hotelData.value.location && hotelData.value.location.includes(',')) {
      [lng, lat] = hotelData.value.location.split(',')
  } else {
       return
  }
  window.open(`https://uri.amap.com/marker?position=${lng},${lat}&name=${hotelData.value.hotelName}`)
}

const initMapLazy = () => {
  const mapElement = document.getElementById('hotel-map')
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

const scrollToRooms = () => {
  document.getElementById('rooms-anchor')?.scrollIntoView({ behavior: 'smooth' })
}

const scrollToMap = () => {
  document.getElementById('map-anchor')?.scrollIntoView({ behavior: 'smooth' })
}

const fetchDetail = async () => {
  const id = route.params.id as string
  loading.value = true
  try {
    const startDate = dateRange.value?.[0]
    const endDate = dateRange.value?.[1]
    const res = await getHotelDetail(id, startDate, endDate)
    if (res.data) {
      hotelData.value = res.data
      const hotelId = id
      
      // Check collection status
      try {
        const collectRes = await checkCollection([hotelId])
        if (collectRes.code === 200 && collectRes.data && collectRes.data.length > 0) {
           isCollected.value = true
        }
      } catch (e) {
        console.error('Check collection failed', e)
      }

      // Check like status
      try {
        const likeRes = await checkLike(hotelId)
        if (likeRes.code === 200) {
           // Ensure strict boolean conversion
           isLiked.value = likeRes.data === true
        }
      } catch (e) {
         console.error('Check like failed', e)
      }

      fetchComments(hotelId)
      
      // Mock Rooms if empty (for demo purpose)
      if (!hotelData.value.rooms || hotelData.value.rooms.length === 0) {
          hotelData.value.rooms = [
              { id: 1, name: '标准大床房', price: 398, imageUrl: defaultImage, tags: ['含早', '免费取消'], area: '25m²', bed: '1张1.8米大床', stock: 10 },
              { id: 2, name: '豪华双床房', price: 568, imageUrl: defaultImage, tags: ['含早', '立即确认'], area: '35m²', bed: '2张1.35米床', stock: 5 },
              { id: 3, name: '行政套房', price: 1288, imageUrl: defaultImage, tags: ['行政礼遇', '浴缸'], area: '60m²', bed: '1张2米特大床', stock: 2 }
          ]
      }
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取详情失败')
    hotelData.value = {
        hotelName: '示例酒店（数据加载失败）',
        address: '石家庄市长安区',
        cost: 300,
        rating: '4.8',
        rooms: [
              { id: 1, name: '标准大床房', price: 398, imageUrl: defaultImage, tags: ['含早', '免费取消'], area: '25m²', bed: '1张1.8米大床', stock: 10 },
              { id: 2, name: '豪华双床房', price: 568, imageUrl: defaultImage, tags: ['含早', '立即确认'], area: '35m²', bed: '2张1.35米床', stock: 0 }
        ]
    }
  } finally {
    loading.value = false
    nextTick(() => {
        initMapLazy()
    })
  }
}

const previewRoomImage = (url: string) => {
  if (url) {
    previewImage.value = url
    showImageViewer.value = true
  }
}

onMounted(async () => {
  // Initialize Date from Query Params
  if (route.query.startDate && route.query.endDate) {
      dateRange.value = [
          route.query.startDate as string,
          route.query.endDate as string
      ]
  } else if (route.query.dates) {
    // Legacy support or fallback
    const dates = (route.query.dates as string).split(' - ')
    // ... (existing logic or just ignore)
    const today = new Date()
    const tomorrow = new Date(today)
    tomorrow.setDate(today.getDate() + 1)
    dateRange.value = [
        today.toISOString().split('T')[0],
        tomorrow.toISOString().split('T')[0]
    ] as [string, string]
  } else {
      const today = new Date()
      const tomorrow = new Date(today)
      tomorrow.setDate(today.getDate() + 1)
      dateRange.value = [
          today.toISOString().split('T')[0],
          tomorrow.toISOString().split('T')[0]
      ] as [string, string]
  }

  fetchDetail()
})

onUnmounted(() => {
  if (mapInstance) {
    mapInstance.destroy()
  }
})

const toggleCollection = async () => {
  const hotelId = route.params.id as string
  if (!hotelId) return
  try {
    await collectHotel({ 
      hotelId: hotelId, 
      isCollect: !isCollected.value 
    })
    isCollected.value = !isCollected.value
    ElMessage.success(isCollected.value ? '收藏成功' : '已取消收藏')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const toggleLike = async () => {
  const hotelId = route.params.id as string
  if (!hotelId) return
  try {
    await likeHotel({ 
      hotelId: hotelId, 
      isLike: !isLiked.value 
    })
    isLiked.value = !isLiked.value
    ElMessage.success(isLiked.value ? '点赞成功' : '已取消点赞')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleBookRoom = (room: RoomVO) => {
  bookingRoom.value = room
  bookingForm.value = {
    roomCount: 1,
    contactPhone: '13800138000',
    payType: 2,
    guests: [{ name: '张三', idCard: '' }]
  }
  showBookingDialog.value = true
}

const submitting = ref(false)
const showBookingDialog = ref(false)
const bookingRoom = ref<RoomVO | null>(null)
const bookingForm = ref({
  roomCount: 1,
  contactPhone: '',
  payType: 2, // 默认支付宝
  guests: [] as { name: string; idCard: string }[]
})

watch(() => bookingForm.value.roomCount, (newVal) => {
  const diff = newVal - bookingForm.value.guests.length
  if (diff > 0) {
    for (let i = 0; i < diff; i++) {
      bookingForm.value.guests.push({ name: '', idCard: '' })
    }
  } else if (diff < 0) {
    bookingForm.value.guests.splice(newVal)
  }
})

const totalPrice = computed(() => {
  if (!bookingRoom.value) return 0
  return bookingRoom.value.price * bookingForm.value.roomCount * stayDays.value
})

const confirmBooking = async () => {
  if (!bookingForm.value.contactPhone) {
    ElMessage.warning('请输入联系手机')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(bookingForm.value.contactPhone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }

  // 验证每位住客信息
  for (let i = 0; i < bookingForm.value.guests.length; i++) {
    const guest = bookingForm.value.guests[i]
    if (!guest) continue

    if (!guest.name) {
      ElMessage.warning(`请输入第 ${i + 1} 间房的住客姓名`)
      return
    }
    if (!guest.idCard) {
      ElMessage.warning(`请输入第 ${i + 1} 间房的住客身份证号`)
      return
    }
    if (!/(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/.test(guest.idCard)) {
      ElMessage.warning(`第 ${i + 1} 间房的身份证号格式不正确`)
      return
    }
  }

  submitting.value = true
  try {
    // 1. 构建订单对象
    // 优先使用路由参数中的ID (即 business hotelId)，其次尝试使用 hotelData 中的 hotelId
    const hotelId = route.params.id as string
    if (!bookingRoom.value || !hotelId) {
        ElMessage.error('酒店信息缺失')
        return
    }
    
    if (bookingForm.value.guests.length === 0) {
        ElMessage.error('请填写住客信息')
        return
    }

    const orderDTO: OrderCreateDTO = {
        type: 2, // 酒店
        targetId: hotelId.toString(), // 酒店ID作为TargetId
        targetName: hotelData.value.hotelName || '未知酒店',
        contactName: bookingForm.value.guests[0]?.name || '', // 默认取第一个人作为联系人
        contactPhone: bookingForm.value.contactPhone,
        useStartTime: dateRange.value[0] + ' 14:00:00',
        useEndTime: dateRange.value[1] + ' 12:00:00',
        items: bookingForm.value.guests.map(guest => ({
            skuId: bookingRoom.value!.id,
            skuName: bookingRoom.value!.name,
            price: bookingRoom.value!.price,
            visitorName: guest.name,
            visitorIdCard: guest.idCard
        })),
        payType: bookingForm.value.payType
    }

    // 2. 创建订单
    const createRes = await createOrder(orderDTO)
    if (createRes.code === 200 && createRes.data) {
        const orderId = createRes.data
        ElMessage.success('订单创建成功，正在跳转支付...')
        
        // 3. 发起支付
        const payRes = await payOrder(orderId, bookingForm.value.payType)
        if (payRes.code === 200 && payRes.data) {
            const payContent = payRes.data
            
            // 无论是支付宝还是微信，模拟环境统一返回URL
            if (payContent.startsWith('http')) {
                // 使用新窗口打开支付页，避免当前页面被覆盖
                window.open(payContent, '_blank')
            } else {
                // 兼容旧逻辑：如果是HTML表单
                const div = document.createElement('div')
                div.innerHTML = payContent
                const form = div.getElementsByTagName('form')[0]
                if (form) {
                    document.body.appendChild(div)
                    form.submit()
                } else {
                    ElMessage.error('支付数据解析失败')
                    console.error('Pay Content:', payContent)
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

const submitComment = async () => {
  if (!commentForm.value.content) {
    ElMessage.warning('请输入评价内容')
    return
  }

  isSubmittingComment.value = true
  
  try {
    const uploadingFiles = commentForm.value.fileList.filter(f => f.status === 'uploading' || f.status === 'ready')
    if (uploadingFiles.length > 0) {
      ElMessage.warning('图片正在上传中，请稍候...')
      isSubmittingComment.value = false
      return
    }

    const uploadedImages = commentForm.value.fileList
      .filter(file => file.status === 'success' && file.url && file.url.startsWith('http'))
      .map(file => file.url as string)
      .join(',')

    const res = await publishComment({
      targetId: route.params.id as string,
      rating: commentForm.value.rating,
      content: commentForm.value.content,
      imageUrl: uploadedImages ? uploadedImages.split(',') : []
    })
    
    if (res.code === 200) {
      ElMessage.success('评价发表成功')
      
      // 添加1秒延时，等待后端异步AI审核和数据库状态更新完成
      setTimeout(async () => {
        // 刷新列表
        await fetchComments(route.params.id as string)
      }, 1000)
      
      showCommentDialog.value = false
      commentForm.value.content = ''
      commentForm.value.rating = 5
      commentForm.value.fileList = []
    } else {
      ElMessage.error(res.msg || '评价失败')
    }
  } catch(e) {
    console.error(e)
    ElMessage.error('评价提交出错')
  } finally {
    isSubmittingComment.value = false
  }
}
</script>

<style scoped>
/* Hero Header Section - Removed */

.common-layout.hotel-theme {
  min-height: 100vh;
  background-color: #f0f4f8; /* A slightly cooler, soft grey-blue for hotels */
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

/* Nav Header */
.nav-header {
  padding: 16px 0;
  margin-bottom: 10px;
}
.nav-header .el-button {
  color: #606266;
  font-size: 15px;
}
.nav-header .el-button:hover {
  color: #409eff;
}

/* Hotel Overview Card */
.hotel-overview-card {
  display: flex;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(64, 158, 255, 0.08); /* Cool blue shadow */
  margin-bottom: 32px;
  height: 380px;
  border: 1px solid #e4e7ed;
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
  display: block; /* Ensure block display */
  width: 100%;    /* Ensure full width */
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

/* Info Footer */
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

.icon-actions {
  display: flex;
  gap: 12px;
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

/* Date Filter Box - Optimized */
.date-filter-box {
  display: flex;
  align-items: center;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 4px;
  border: 1px solid #ebeef5;
}

.room-date-picker {
  width: 260px !important;
}

.room-date-picker :deep(.el-input__wrapper) {
  background-color: transparent;
  box-shadow: none !important;
  padding-left: 8px;
}

.room-date-picker :deep(.el-range-input) {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.room-date-picker :deep(.el-range-separator) {
  color: #909399;
  font-size: 12px;
}

.stay-info {
  display: flex;
  align-items: baseline;
  padding: 0 12px;
  border-left: 1px solid #dcdfe6;
  margin-left: 4px;
  white-space: nowrap;
}

.stay-label {
  font-size: 12px;
  color: #606266;
}

.stay-count {
  font-size: 16px;
  font-weight: 700;
  color: #409eff;
  margin: 0 2px;
}

/* Room List Card Style */
.room-list-v2 {
  display: flex;
  flex-direction: column;
  gap: 16px;
  border: none;
}

.room-table-header {
  display: flex;
  background: #f5f7fa;
  padding: 12px 20px;
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  border-radius: 8px;
  margin-bottom: 12px;
}

.th-room { flex: 3; padding-left: 20px; } /* Increased padding to match content */
.th-bed { flex: 1; text-align: center; }
.th-policy { flex: 1.5; text-align: center; }
.th-stock { flex: 1; text-align: center; transform: translateX(20px); }
.th-price { flex: 2; text-align: center; transform: translateX(20px); }
.th-action { width: 100px; }

.room-row {
  display: flex;
  padding: 0; /* Remove padding from row container */
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  align-items: stretch;
  box-shadow: 0 2px 12px rgba(0,0,0,0.02);
  transition: all 0.3s ease;
  overflow: hidden; /* Ensure border radius */
}

.td-room {
  flex: 3;
  display: flex;
  gap: 16px;
  align-items: center;
  padding: 20px; /* Move padding to cell */
}

.td-bed, .td-policy, .td-stock, .td-price {
   padding: 20px 0; /* Vertical padding only */
}

.td-action {
   padding: 20px;
}

.room-row:hover {
  box-shadow: 0 8px 20px rgba(0,0,0,0.06);
  transform: translateY(-2px);
  border-color: #dcdfe6;
}

.room-thumb {
  width: 140px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.room-basic-info {
  display: flex;
  flex-direction: column;
  justify-content: center; /* Center content vertically */
  padding: 4px 0;
}

.room-basic-info .name {
  font-size: 18px;
  color: #303133;
  font-weight: 700;
}

.room-basic-info .size {
  color: #909399;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.td-bed {
  flex: 1;
  font-size: 13px;
  color: #303133;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  border-left: 1px dashed #ebeef5;
}

.td-policy {
  flex: 1.5;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center; /* Add center alignment */
  padding: 0 16px;
  border-left: 1px dashed #ebeef5;
}

.td-stock {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  border-left: 1px dashed #ebeef5;
}

.stock-info {
  font-size: 13px;
  font-weight: 500;
  text-align: center;
}

.policy-green {
  color: #67c23a;
  font-weight: 500;
  margin-bottom: 4px;
}

.td-price {
  flex: 2;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center; /* Changed from flex-end to center */
  text-align: center;  /* Changed from right to center */
  padding-right: 0;    /* Removed padding */
  border-left: 1px dashed #ebeef5;
}

.price-display .num {
  font-size: 28px;
  color: #f56c6c;
}

.td-action {
  width: auto;
  display: flex;
  align-items: center;
  justify-content: center;
}

.reserve-btn-lg {
  padding: 10px 24px;
  font-size: 16px;
  font-weight: 600;
  height: auto;
  border-radius: 8px;
}

/* Sidebar Optimizations */
.sidebar-card {
  box-shadow: 0 4px 16px rgba(0,0,0,0.04);
  border: none;
  border-radius: 12px;
}

.map-card-small {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.amenities-section {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
  margin-bottom: 32px;
}

.amenity-item {
  justify-content: center;
  background: #f5f7fa;
  border: none;
  border-radius: 8px;
  padding: 12px;
  color: #606266;
  font-weight: 500;
}

.amenity-icon {
  font-size: 18px;
  color: #409eff;
}

/* Comment Cards */
.comment-card {
  background: #fff;
  border: none;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  padding: 20px;
}

.comment-grid {
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.user-meta {
  display: flex;
  flex-direction: column;
}

.user-meta .name {
  font-size: 13px;
  font-weight: 600;
}

.user-meta .date {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  font-size: 13px;
  color: #303133;
  line-height: 1.5;
}

/* Vertical Content Layout */
.content-wrapper-vertical {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

/* Map Large Card */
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

/* About Grid */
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
  .about-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .room-table-header {
    display: none;
  }

  .room-row {
    flex-direction: column;
    padding: 16px;
    gap: 12px;
  }

  .td-room {
    flex: none;
    width: 100%;
    padding: 0;
  }

  .td-bed, .td-policy, .td-stock, .td-price {
    flex: none;
    width: 100%;
    text-align: left;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 4px 0;
    transform: none; /* Reset transform */
  }

  /* Add labels for mobile */
  .td-bed::before { content: "床型"; color: #909399; font-size: 13px; }
  .td-policy::before { content: "早餐/政策"; color: #909399; font-size: 13px; }
  .td-stock::before { content: "剩余"; color: #909399; font-size: 13px; }
  
  /* Price section special handling */
  .td-price {
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    margin-top: 8px;
    border-top: 1px dashed #ebeef5;
    padding-top: 12px;
  }

  .price-col {
    text-align: left;
  }

  .td-action {
    width: 100%;
    margin-top: 12px;
  }

  .book-btn {
    width: 100%;
    height: 44px;
  }

  .date-filter-box {
    flex-direction: column;
    align-items: stretch;
  }

  .room-date-picker {
    width: 100% !important;
  }

  .stay-info {
    border-left: none;
    border-top: 1px solid #dcdfe6;
    margin-left: 0;
    margin-top: 8px;
    padding-top: 8px;
    justify-content: center;
  }
}

@media (max-width: 992px) {
  .hotel-overview-card {
    flex-direction: column;
    height: auto;
  }
  
  .overview-left-gallery {
    height: 240px;
  }
  
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  
  .comment-grid {
    grid-template-columns: 1fr;
  }
}

/* Booking Dialog Premium */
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

/* Top Summary Section */
.booking-top-summary {
  background: #f8f9fc;
  padding: 20px 24px;
  border-bottom: 1px solid #eaecf0;
}

.room-summary-row {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 12px;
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
.ri-dates { font-size: 12px; color: #3b82f6; background: #eff6ff; display: inline-block; padding: 2px 6px; border-radius: 4px; width: fit-content; }

.price-total-mini {
  text-align: right;
}

.pt-label { font-size: 12px; color: #6b7280; margin-bottom: 2px; }
.pt-amount { font-size: 24px; font-weight: 800; color: #ef4444; line-height: 1; }
.pt-amount .curr { font-size: 14px; font-weight: 600; margin-right: 2px; }

.policy-bar {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #059669;
  background: #fff;
  border: 1px solid #d1fae5;
  padding: 8px 12px;
  border-radius: 6px;
}

/* Form Container */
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

.elegant-form :deep(.el-input__wrapper),
.elegant-form :deep(.el-input-number__decrease),
.elegant-form :deep(.el-input-number__increase) {
  box-shadow: 0 0 0 1px #e5e7eb inset;
}

.elegant-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #d1d5db inset;
}

.elegant-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset !important;
}

/* Footer Actions */
.dialog-footer-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-top: 1px solid #f0f0f0;
  background: #fff;
}

.left-action {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price-text {
  font-size: 20px;
  font-weight: 700;
  color: #ef4444;
}

.detail-link {
  font-size: 13px;
  color: #3b82f6;
  cursor: pointer;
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

/* Premium Comment Dialog */
:deep(.comment-dialog-premium) {
  border-radius: 20px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

:deep(.comment-dialog-premium .el-dialog__header) {
  margin: 0;
  padding: 24px 32px;
  border-bottom: 1px solid #f3f4f6;
  background: #fff;
}

:deep(.comment-dialog-premium .el-dialog__title) {
  font-weight: 700;
  font-size: 20px;
  color: #111827;
  letter-spacing: -0.5px;
}

:deep(.comment-dialog-premium .el-dialog__body) {
  padding: 32px;
  background: #fff;
}

:deep(.comment-dialog-premium .el-dialog__footer) {
  padding: 20px 32px;
  border-top: 1px solid #f3f4f6;
  background: #f9fafb;
}

.comment-form-container {
  display: flex;
  flex-direction: column;
  gap: 28px;
}

/* Rating Section */
.rating-section-premium {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-bottom: 24px;
  margin-bottom: 24px;
  border-bottom: 1px dashed #e5e7eb;
}

.rating-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  min-width: 80px;
}

/* Content Section */
.content-section {
  width: 100%;
  margin-bottom: 28px;
}

:deep(.premium-textarea .el-textarea__inner) {
  border-radius: 12px;
  padding: 16px;
  font-size: 15px;
  background-color: #f9fafb;
  border: 1px solid #e5e7eb;
  transition: all 0.2s;
  box-shadow: none;
}

:deep(.premium-textarea .el-textarea__inner:focus) {
  background-color: #fff;
  border-color: #3b82f6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
}

/* Upload Section */
.upload-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.upload-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.upload-label {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.upload-tip {
  font-size: 13px;
  color: #9ca3af;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  gap: 6px;
}

.upload-icon {
  font-size: 24px;
  color: #d1d5db;
  transition: color 0.2s;
}

.upload-text {
  font-size: 12px;
  color: #6b7280;
}

:deep(.premium-upload .el-upload--picture-card) {
  width: 110px;
  height: 110px;
  border-radius: 12px;
  border: 1px dashed #d1d5db;
  background-color: #f9fafb;
  transition: all 0.2s;
}

:deep(.premium-upload .el-upload--picture-card:hover) {
  border-color: #3b82f6;
  background-color: #eff6ff;
}

:deep(.premium-upload .el-upload--picture-card:hover .upload-icon) {
  color: #3b82f6;
}

:deep(.premium-upload .el-upload-list--picture-card .el-upload-list__item) {
  width: 110px;
  height: 110px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

/* Footer Buttons */
.dialog-footer-premium {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
}

.cancel-btn {
  padding: 0 32px;
  border-radius: 8px;
  font-weight: 500;
  color: #4b5563;
}

.submit-btn-premium {
  padding: 0 40px;
  border-radius: 8px;
  font-weight: 600;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.25);
  transition: all 0.2s;
}

.submit-btn-premium:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.35);
}

/* Comments */
.comment-item {
  display: flex;
  gap: 16px;
  padding: 20px 0;
  border-bottom: 1px solid #f3f4f6;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-body {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.username {
  font-weight: 600;
  color: #111827;
}

.date {
  font-size: 12px;
  color: #9ca3af;
  margin-left: auto;
}

.comment-text {
  color: #4b5563;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 8px;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
}

.action-btn-text {
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-right: 16px;
  transition: color 0.2s;
}

.action-btn-text:hover {
  color: #3b82f6;
}

.like-action {
  font-size: 13px;
  color: #9ca3af;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: color 0.2s;
}

.like-action.is-liked {
  color: #F7BA2A;
}

.like-action:hover {
  color: #F7BA2A;
}

/* Reply Section */
.reply-section {
  margin-top: 12px;
  background-color: #f9fafb;
  border-radius: 8px;
  padding: 12px;
}

.reply-trigger {
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.reply-trigger:hover {
  color: #3b82f6;
}

.reply-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reply-item {
  display: flex;
  gap: 12px;
}

.reply-avatar {
  flex-shrink: 0;
  margin-top: 2px;
}

.reply-content-box {
  flex: 1;
}

.reply-user-line {
  font-size: 13px;
  margin-bottom: 2px;
}

.reply-username {
  font-weight: 600;
  color: #374151;
  margin-right: 6px;
}

.reply-to-text {
  color: #6b7280;
}

.reply-target {
  color: #3b82f6;
  font-weight: 500;
}

.reply-text {
  font-size: 13px;
  color: #4b5563;
  line-height: 1.5;
  margin-bottom: 4px;
}

.reply-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 4px;
}

.reply-actions-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reply-time {
  font-size: 12px;
  color: #9ca3af;
}

.like-action-small {
  font-size: 12px;
  color: #9ca3af;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 3px;
  transition: color 0.2s;
}

.like-action-small.is-liked {
  color: #F7BA2A;
}

.like-action-small:hover {
  color: #F7BA2A;
}

.collapse-trigger {
  margin-top: 8px;
  justify-content: center;
  padding: 8px 0;
  border-top: 1px dashed #e5e7eb;
}

.collapse-trigger:hover {
  background-color: rgba(0,0,0,0.02);
}

.reply-action {
  cursor: pointer;
  font-weight: 500;
}

.reply-action:hover {
  color: #3b82f6;
}

.reply-input-box {
  margin-top: 12px;
}

.reply-input :deep(.el-input-group__append) {
  background-color: #3b82f6;
  color: white;
  border-color: #3b82f6;
  font-weight: 600;
  cursor: pointer;
}

.reply-input :deep(.el-input-group__append:hover) {
  background-color: #2563eb;
  border-color: #2563eb;
}

/* Comment Images */
.comment-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.comment-img-item {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
}

.comment-img-item:hover {
  transform: scale(1.05);
}

/* Reviews Scroll Container */
.comment-list-container {
  max-height: 600px;
  overflow-y: auto;
  padding-right: 12px; /* Space for scrollbar */
  margin-right: -12px; /* Offset padding to align visual edge */
  
  /* Scrollbar Styling */
  scrollbar-width: thin;
  scrollbar-color: #dcdfe6 transparent;
}

.comment-list-container::-webkit-scrollbar {
  width: 6px;
}

.comment-list-container::-webkit-scrollbar-track {
  background: transparent;
}

.comment-list-container::-webkit-scrollbar-thumb {
  background-color: #dcdfe6;
  border-radius: 3px;
  border: 2px solid transparent;
  background-clip: content-box;
}

.comment-list-container::-webkit-scrollbar-thumb:hover {
  background-color: #c0c4cc;
}

/* Section Block Styling */
.section-block {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.05); /* Matching cool shadow */
  border: 1px solid #ebeef5;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
  margin: 0 0 24px;
  display: flex;
  align-items: center;
}

.loading-text, .no-more-text {
  text-align: center;
  color: #9ca3af;
  font-size: 13px;
  padding: 12px 0;
}

.load-more-trigger {
  margin-top: 8px;
  justify-content: center;
  padding: 8px 0;
  border-top: 1px dashed #e5e7eb;
}

.load-more-trigger:hover {
  background-color: rgba(0,0,0,0.02);
}

.load-more-comments {
  text-align: center;
  padding: 12px 0;
  color: #6b7280;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  transition: all 0.2s;
  background-color: #f9fafb;
  border-radius: 8px;
  margin-top: 16px;
}

.load-more-comments:hover {
  background-color: #f3f4f6;
  color: #3b82f6;
}

</style>
