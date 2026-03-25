<template>
  <div class="common-layout">
    <el-container class="page-container" direction="vertical">
      <HeaderBar />
      <el-main class="main-content">
        <div class="detail-container" v-loading="loading">
          <!-- 顶部 Hero 区域 -->
          <div class="hero-container">
            <el-carousel trigger="click" height="480px" :interval="5000" arrow="hover" class="hero-carousel">
              <el-carousel-item v-for="(img, index) in bannerImages" :key="index">
                <el-image 
                  :src="img" 
                  fit="cover" 
                  class="banner-image"
                  loading="lazy"
                >
                  <template #placeholder>
                    <div class="image-placeholder">
                      <el-icon class="is-loading"><Loading /></el-icon>
                    </div>
                  </template>
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
              </el-carousel-item>
            </el-carousel>

            <div class="hero-overlay"></div>
            
            <!-- 返回按钮 -->
            <div class="back-nav" @click="router.back()">
              <el-icon><ArrowLeft /></el-icon>
              <span>返回列表</span>
            </div>

            <div class="hero-content">
              <div class="hero-badges">
                <!-- <span v-if="scenicData.is5A" class="badge badge-5a">5A景区</span> -->
                <span class="badge badge-type">风景名胜</span>
              </div>
              <h1 class="hero-title">{{ scenicData.name }}</h1>
              <div class="hero-meta">
                <div class="meta-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ scenicData.location }}</span>
                </div>
                <!-- <div class="meta-item">
                  <el-icon><StarFilled /></el-icon>
                  <span>{{ scenicData.rating }}分 超赞</span>
                </div> -->
              </div>
            </div>
          </div>

          <div class="content-wrapper">
            <div class="left-column">
              <!-- 基本信息卡片 -->
              <div class="info-card section-card">
                <div class="card-header-row">
                  <h2 class="section-title mb-0">基本信息</h2>
                  <div class="price-badge">
                    <template v-if="scenicData.cost && scenicData.cost > 0">
                      <span class="currency">¥</span>
                      <span class="amount">{{ scenicData.cost }}</span>
                      <span class="unit">起</span>
                    </template>
                    <span v-else class="free-text">免费开放</span>
                  </div>
                </div>

                <div class="info-list">
                  <div class="info-list-item">
                    <div class="item-icon">
                      <el-icon><Timer /></el-icon>
                    </div>
                    <div class="item-content">
                      <span class="label">开放时间</span>
                      <div class="value">{{ scenicData.openTimeWeek || '暂无时间信息' }}</div>
                    </div>
                  </div>

                  <div class="info-list-item">
                    <div class="item-icon">
                      <el-icon><Phone /></el-icon>
                    </div>
                    <div class="item-content">
                      <span class="label">联系电话</span>
                      <div class="value">{{ scenicData.phone || '暂无' }}</div>
                    </div>
                  </div>

                  <div class="info-list-item">
                    <div class="item-icon">
                      <el-icon><Location /></el-icon>
                    </div>
                    <div class="item-content">
                      <span class="label">详细地址</span>
                      <div class="value">{{ scenicData.address || scenicData.location }}</div>
                    </div>
                  </div>
                </div>
                
                <!-- 操作按钮组 -->
                <div class="action-bar">
                  <div class="interactive-btns">
                    <el-button 
                      :type="isCollected ? 'warning' : 'default'" 
                      :icon="isCollected ? StarFilled : Star" 
                      circle 
                      size="large"
                      @click="toggleCollection"
                    />
                    <span class="action-label">{{ isCollected ? '已收藏' : '收藏' }}</span>
                    
                    <el-button 
                      :type="isLiked ? 'danger' : 'default'" 
                      class="ml-4"
                      :icon="isLiked ? HeartWithType : Heart" 
                      circle 
                      size="large"
                      @click="toggleLike"
                    />
                    <span class="action-label">{{ isLiked ? '已点赞' : '点赞' }}</span>
                  </div>

                  <el-button 
                    v-if="scenicData.cost && scenicData.cost > 0"
                    type="primary" 
                    size="large" 
                    class="buy-btn"
                    @click="handleBuyTicket"
                  >
                    立即购票
                  </el-button>
                </div>
              </div>

              <!-- 景点介绍 -->
              <div class="intro-card section-card">
                <h2 class="section-title">景点介绍</h2>
                <div class="intro-content">
                  <p>{{ scenicData.description || '暂无详细介绍，欢迎实地探索这个美丽的地方。' }}</p>
                  <!-- <div class="tags-container">
                    <el-tag v-for="tag in scenicData.tags" :key="tag" effect="plain" round>{{ tag }}</el-tag>
                  </div> -->
                </div>
              </div>

              <!-- 评论区 -->
              <div class="comments-card section-card" id="comments">
                <div class="section-header">
                  <h2 class="section-title">游客评价 ({{ comments.length }})</h2>
                  <el-button type="primary" link @click="showCommentDialog = true">写评价</el-button>
                </div>
                
                <div class="comment-list">
                  <div v-for="(comment, index) in comments" :key="index" class="comment-item">
                    <el-avatar :size="40" :src="comment.avatar">{{ comment.nickName ? comment.nickName.charAt(0) : 'U' }}</el-avatar>
                    <div class="comment-body">
                      <div class="comment-header">
                        <span class="username">{{ comment.nickName }}</span>
                        <!-- <el-rate v-model="comment.rating" disabled size="small" /> -->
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

                      <!-- 回复列表区域 -->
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
                          <!-- 加载更多回复按钮 -->
                          <div v-if="replyHasMoreMap[comment.commentId]" class="reply-trigger load-more-trigger" @click.stop="loadMoreReplies(comment.commentId)">
                             查看更多回复 <el-icon><ArrowDown /></el-icon>
                          </div>
                          <!-- 收起回复按钮 -->
                          <div class="reply-trigger collapse-trigger" @click="toggleReplies(comment)">
                            收起回复 <el-icon><ArrowUp /></el-icon>
                          </div>
                        </div>
                      </div>

                      <!-- 回复输入框 -->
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
                  <!-- 评论列表的加载更多按钮 -->
                  <div v-if="hasMoreComments" class="load-more-comments" @click="loadMoreComments">
                    <span v-if="!isFetchingComments">查看更多评论 <el-icon><ArrowDown /></el-icon></span>
                    <span v-else>加载中... <el-icon class="is-loading"><Loading /></el-icon></span>
                  </div>
                  <p v-else-if="comments.length > 0" class="no-more-text">没有更多评论了</p>
                </div>
              </div>
            </div>

            <!-- 右侧侧边栏 -->
            <div class="right-column">
              <div class="map-preview-card section-card">
                <h3 class="card-title">位置地图</h3>
                <div id="scenic-map" class="map-container">
                  <div class="map-placeholder" v-if="!mapLoaded">
                    <el-icon class="map-icon is-loading"><Loading /></el-icon>
                    <span>地图加载中...</span>
                  </div>
                </div>
                <el-button class="nav-btn" type="primary" plain round @click="openNavigation">
                  <el-icon><Position /></el-icon> 导航去这里
                </el-button>
              </div>

              <div class="weather-card section-card">
                <div class="weather-bg-shape shape-1"></div>
                <div class="weather-bg-shape shape-2"></div>
                <h3 class="card-title text-white relative z-10">当地天气</h3>
                <div class="weather-content relative z-10">
                  <div class="weather-main-row">
                    <div class="temp-display">
                      <span class="temp-num">{{ scenicData.temperature || '--' }}</span>
                      <span class="degree">°</span>
                    </div>
                    <div class="weather-icon-wrapper">
                      <el-icon :size="56" class="weather-icon"><component :is="weatherIcon" /></el-icon>
                      <span class="weather-text">{{ scenicData.weather || '晴' }}</span>
                    </div>
                  </div>
                  
                  <div class="weather-details-row">
                    <div class="weather-item">
                      <span class="w-label">风力</span>
                      <span class="w-value">{{ scenicData.windPower || '3级' }}</span>
                    </div>
                    <div class="weather-divider"></div>
                    <div class="weather-item">
                      <span class="w-label">湿度</span>
                      <span class="w-value">{{ scenicData.humidity || '45%' }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-main>
    </el-container>

    <!-- 购票弹窗 -->
    <el-dialog 
      v-model="showBuyDialog" 
      :title="null"
      width="760px"
      class="booking-dialog"
      destroy-on-close
      align-center
      :show-close="false"
    >
      <template #header="{ close }">
        <div class="booking-dialog-header">
          <div class="header-title">
            <span class="title-main">购票预订</span>
            <span class="title-sub">{{ scenicData.name }}</span>
          </div>
          <el-button circle class="close-btn" @click="close">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </template>

      <div class="booking-content-wide">
        <el-form :model="bookingForm" label-position="top" class="booking-form">
          <!-- 票种选择 -->
          <div class="form-section">
            <div class="section-label">选择票种与数量</div>
            <div class="ticket-cards-grid">
              <div 
                v-for="type in ticketTypes" 
                :key="type.id" 
                class="ticket-card-with-counter"
                :class="{ active: (ticketCounts[type.id] || 0) > 0 }"
              >
                <div class="ticket-info">
                  <div class="ticket-name">{{ type.name }}</div>
                  <div class="ticket-price">
                    <span class="currency">¥</span>
                    <span class="amount">{{ (scenicData.cost || 0) * type.priceRate }}</span>
                  </div>
                  <div class="ticket-desc">{{ type.desc }}</div>
                </div>
                
                <div class="ticket-counter">
                  <el-button 
                    circle 
                    size="small" 
                    :icon="Minus" 
                    :disabled="!ticketCounts[type.id]"
                    @click="updateTicketCount(type.id, -1)"
                  />
                  <span class="count-display">{{ ticketCounts[type.id] || 0 }}</span>
                  <el-button 
                    circle 
                    size="small" 
                    :icon="Plus" 
                    type="primary" 
                    plain
                    @click="updateTicketCount(type.id, 1)"
                  />
                </div>
              </div>
            </div>
          </div>

          <!-- 提示信息 -->
          <div class="validity-notice">
            <el-alert
              title="门票有效期：购买后30天内有效，过期自动退款"
              type="info"
              show-icon
              :closable="false"
            />
          </div>

          <!-- 游客信息 -->
          <div class="form-section-title" v-if="bookingForm.visitors.length > 0">
            游客信息 
            <span class="sub-text">需填写 {{ bookingForm.visitors.length }} 位游客信息</span>
          </div>
          
          <div class="visitors-grid">
            <div v-for="(visitor, index) in bookingForm.visitors" :key="index" class="visitor-row-card">
              <div class="visitor-num">{{ index + 1 }}</div>
              <div class="visitor-type-tag">{{ getTicketType(visitor.ticketTypeId)?.name }}</div>
              <div class="visitor-inputs">
                <el-row :gutter="16">
                  <el-col :span="10">
                    <el-input v-model="visitor.name" placeholder="姓名" :prefix-icon="User" />
                  </el-col>
                  <el-col :span="14">
                    <el-input 
                      v-if="getTicketType(visitor.ticketTypeId)?.needIdCard" 
                      v-model="visitor.idCard" 
                      placeholder="身份证号" 
                      :prefix-icon="Postcard" 
                    />
                    <div v-else class="no-id-tip-inline">无需证件</div>
                  </el-col>
                </el-row>
              </div>
            </div>
          </div>

          <!-- 联系人信息 -->
          <div class="form-section-title">联系人信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item required>
                <el-input v-model="bookingForm.contactName" placeholder="联系人姓名" :prefix-icon="User" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item required>
                <el-input v-model="bookingForm.contactPhone" placeholder="联系人手机号" :prefix-icon="Phone" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <!-- 支付方式 -->
          <div class="form-section">
            <div class="form-section-title">支付方式</div>
            <el-radio-group v-model="bookingForm.payType" size="large" class="pay-type-group">
               <el-radio :label="2" border class="pay-radio">
                 <div class="pay-option">
                   <el-icon class="pay-icon" style="color: #1678ff; font-size: 24px;"><Wallet /></el-icon>
                   <span>支付宝</span>
                 </div>
               </el-radio>
               <el-radio :label="1" border class="pay-radio">
                 <div class="pay-option">
                   <el-icon class="pay-icon" style="color: #09bb07; font-size: 24px;"><Wallet /></el-icon>
                   <span>微信支付</span>
                 </div>
               </el-radio>
            </el-radio-group>
          </div>
        </el-form>
      </div>
      
      <template #footer>
        <div class="dialog-footer-wide">
          <div class="price-info">
            <span class="label">总计:</span>
            <span class="currency">¥</span>
            <span class="total-amount">{{ totalPrice }}</span>
            <span class="detail-text">(共 {{ totalQuantity }} 张)</span>
          </div>
          <div class="footer-btns">
            <el-button @click="showBuyDialog = false" size="large">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="confirmBooking" class="pay-btn" size="large">
              立即支付
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog 
      v-model="showCommentDialog" 
      title="发表评价" 
      width="640px"
      class="comment-dialog"
      align-center
      destroy-on-close
    >
      <div class="comment-form-container">
        <el-form :model="commentForm" label-position="top">
          <!-- 评分区域 -->
          <div class="rating-section">
            <div class="rating-title">您的评分</div>
            <div class="rating-wrapper">
              <el-rate 
                v-model="commentForm.rating" 
                size="large" 
                :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
                show-text
                :texts="['极差', '失望', '一般', '满意', '超赞']"
              />
            </div>
          </div>
          
          <!-- 内容区域 -->
          <div class="content-section">
            <el-form-item label="评价内容" class="content-item">
              <el-input 
                v-model="commentForm.content" 
                type="textarea" 
                :rows="5" 
                placeholder="分享您的游玩体验，帮助更多人..." 
                maxlength="500"
                show-word-limit
                class="custom-textarea"
              />
            </el-form-item>
          </div>

          <!-- 图片上传区域 -->
          <div class="upload-section">
            <div class="upload-header">
              <span class="upload-label">添加图片</span>
              <span class="upload-tip">支持 jpg/png 格式，最多上传 9 张</span>
            </div>
            <el-upload
              v-model:file-list="commentForm.fileList"
              action="#"
              list-type="picture-card"
              :http-request="handleUpload"
              :on-success="handleUploadSuccess"
              :on-preview="handlePreview"
              :on-remove="handleRemove"
              accept="image/*"
              :limit="9"
              class="custom-upload"
            >
              <div class="upload-placeholder">
                <el-icon class="upload-icon"><Camera /></el-icon>
                <span class="upload-text">上传图片</span>
              </div>
            </el-upload>
          </div>
        </el-form>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showCommentDialog = false" size="large" class="cancel-btn">取消</el-button>
          <el-button type="primary" :loading="isSubmittingComment" @click="submitComment" size="large" class="submit-btn">发布评价</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { Location, Star, StarFilled, Position, MapLocation, Pointer, ArrowLeft, Timer, Phone, Ticket, Picture, Loading, Sunny, Cloudy, Pouring, Lightning, PartlyCloudy, User, Postcard, Check, Plus, Minus, Camera, ChatDotRound, ArrowDown, ArrowUp, Wallet } from '@element-plus/icons-vue'
// 由于 Element Plus 没有 Heart 图标，这里用 Star 代替或需要自行引入
// 为了演示，假设已存在 Heart 图标，实际代码中使用 Star 替代 Like 的心形
const Heart = Star
const HeartWithType = StarFilled

import defaultImage from '@/assets/images/login.jpg'
import { ElMessage, type UploadRequestOptions, type UploadUserFile, type UploadFile, type UploadFiles } from 'element-plus'
import { getViewDetail, type ViewDetailVO, collectView, checkCollection, likeView, checkLike, reportView } from '@/api/view'
import { getCommentList, publishComment, publishReply, likeComment, checkLikes, type CommentVO, type ReplyVO, getReplyList } from '@/api/remark'
import { uploadAvatar } from '@/api/user'
import { createOrder, payOrder, type OrderCreateDTO } from '@/api/order'
import AMapLoader from '@amap/amap-jsapi-loader'

// 声明 window 上的 AMapSecurityConfig 属性
declare global {
  interface Window {
    _AMapSecurityConfig: { securityJsCode: string }
  }
}

// 设置安全密钥
window._AMapSecurityConfig = {
  securityJsCode: '1fbe261cba5f2b12ed91f037ec003898',
}

const route = useRoute()
const router = useRouter()
const loading = ref(true)

// 地图相关
const mapLoaded = ref(false)
let mapInstance: any = null
let markerInstance: any = null

// 数据
const scenicData = ref<Partial<ViewDetailVO>>({})
const isCollected = ref(false)
const isLiked = ref(false)
const showCommentDialog = ref(false)
const showBuyDialog = ref(false)
const isSubmittingComment = ref(false)

const bannerImages = computed(() => {
  if (scenicData.value.url) {
    return scenicData.value.url.split(',').filter(url => url && url.trim() !== '')
  }
  return [defaultImage]
})

const weatherIcon = computed(() => {
  const weather = scenicData.value.weather || ''
  if (weather.includes('晴')) return Sunny
  if (weather.includes('多云') || weather.includes('阴')) return Cloudy
  if (weather.includes('雨')) return Pouring
  if (weather.includes('雷')) return Lightning
  return PartlyCloudy
})

const commentForm = ref({
  rating: 5,
  content: '',
  fileList: [] as UploadUserFile[]
})

const comments = ref<CommentVO[]>([])
// 新增回复相关的状态
const replyMap = ref<Record<string, ReplyVO[]>>({}) // 存储每个评论的回复列表
const replyPageMap = ref<Record<string, number>>({}) // 存储每个评论的回复分页
const replyHasMoreMap = ref<Record<string, boolean>>({}) // 存储每个评论是否有更多回复
const showReplyInput = ref<string>('') // 当前正在回复的评论ID（一级评论ID）
const replyContent = ref('') // 回复内容
const replyTargetUser = ref<{ id: string, name: string } | null>(null) // 被回复的用户信息
const currentReplyPid = ref<string>('') // 当前回复的父级ID (可以是rootId或二级评论Id)

// 评论分页相关
const commentPage = ref(1)
const hasMoreComments = ref(true)
const isFetchingComments = ref(false)
const commentTotal = ref(0)

// 获取评论列表
const fetchComments = async (id: string, isLoadMore = false) => {
  if (isFetchingComments.value) return
  isFetchingComments.value = true

  try {
    const page = isLoadMore ? commentPage.value + 1 : 1
    const res = await getCommentList(id, page)
    if (res.code === 200) {
      const data = res.data || { list: [], total: 0 }
      const list = data.list || []
      
      // 检查当前页评论的点赞状态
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
      // 如果返回列表长度小于5，说明没有更多了
      hasMoreComments.value = list.length === 5 && comments.value.length < (data.total || 0)
    }
  } catch (e) {
    console.error('获取评论失败', e)
  } finally {
    isFetchingComments.value = false
  }
}

// 加载更多评论
const loadMoreComments = () => {
  if (hasMoreComments.value && !isFetchingComments.value) {
    fetchComments(route.params.id as string, true)
  }
}

// 获取回复列表
const fetchReplies = async (rootId: string, isLoadMore = false) => {
  const currentPage = replyPageMap.value[rootId] || 1
  const page = isLoadMore ? currentPage + 1 : 1

  try {
    const res = await getReplyList(route.params.id as string, rootId, page)
    if (res.code === 200) {
      const data = res.data || { list: [], total: 0 }
      const list = data.list || []
      
      // 检查回复点赞状态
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
      
      // Check if more replies exist
      replyHasMoreMap.value[rootId] = list.length === 5 && replyMap.value[rootId].length < (data.total || 0)
    }
  } catch (e) {
    console.error('获取回复失败', e)
  }
}

// 加载更多回复
const loadMoreReplies = (rootId: string) => {
  fetchReplies(rootId, true)
}

// 切换回复框显示
const toggleReplyInput = (commentId: string, user?: { id: string, name: string }, pid?: string) => {
  const targetPid = pid || commentId

  // 如果点击的是同一个评论的同一个回复位置，则关闭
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
    // 如果传递了pid则使用传递的pid，否则默认使用commentId作为pid
    currentReplyPid.value = targetPid
  } else {
    // 默认回复楼主
    const comment = comments.value.find(c => c.commentId === commentId)
    if (comment) {
      replyTargetUser.value = { id: comment.userId, name: comment.nickName }
    } else {
      replyTargetUser.value = null
    }
    currentReplyPid.value = commentId
  }
}

// 提交回复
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
      // 刷新该评论的回复列表
      await fetchReplies(rootId)
      // 更新评论回复数（本地乐观更新）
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

// 展开/收起回复
const toggleReplies = async (comment: CommentVO) => {
  // 如果已经加载过且显示中，这部分逻辑可以根据需求调整，比如是否隐藏
  if (replyMap.value[comment.commentId]) {
    // 收起逻辑：直接从 map 中删除该评论的回复列表，触发 v-else 显示“查看回复”按钮
    delete replyMap.value[comment.commentId]
    return
  }
  await fetchReplies(comment.commentId)
}


// 上传图片处理
const handleUpload = async (options: UploadRequestOptions) => {
  try {
    const res = await uploadAvatar(options.file)
    if (res.code === 200 && res.data) {
      // 显式更新 fileList 中的文件状态和 url
      // 注意：必须直接修改 commentForm.value.fileList 中的对象，以确保响应式更新
      const file = commentForm.value.fileList.find(f => f.uid === options.file.uid)
      if (file) {
        file.url = res.data // 直接将远程 URL 赋值给 url 属性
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

const handleUploadSuccess = (response: any, uploadFile: UploadFile, uploadFiles: UploadFiles) => {
  // 仅做状态同步，避免覆盖已设置的 url
  if (response && uploadFile.status === 'success') {
     // 再次确认 url 已设置
     if (!uploadFile.url && typeof response === 'string') {
        uploadFile.url = response
     }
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
  if (!scenicData.value.location) return

  const [lng, lat] = scenicData.value.location.split(',').map(Number)
  
  AMapLoader.load({
    key: "93d4ac7c4786553142265cc79021f942", 
    version: "2.0", 
    plugins: ['AMap.ToolBar', 'AMap.Scale'],
  }).then((AMap) => {
    mapInstance = new AMap.Map("scenic-map", {
      viewMode: '2D',
      zoom: 15,
      center: [lng, lat],
      mapStyle: "amap://styles/normal",
    })
    
    // 添加标记
    markerInstance = new AMap.Marker({
      position: [lng, lat],
      title: scenicData.value.name
    })
    mapInstance.add(markerInstance)
    
    // 添加工具条
    mapInstance.addControl(new AMap.ToolBar())
    mapInstance.addControl(new AMap.Scale())
    
    mapLoaded.value = true
  }).catch((e) => {
    console.error(e)
    ElMessage.error('地图加载失败')
  })
}

const openNavigation = () => {
  if (!scenicData.value.location) return
  const [lng, lat] = scenicData.value.location.split(',')
  // 跳转到高德地图Web版导航
  window.open(`https://uri.amap.com/marker?position=${lng},${lat}&name=${scenicData.value.name}`)
}

const initMapLazy = () => {
  const mapElement = document.getElementById('scenic-map')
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

onMounted(async () => {
  const id = route.params.id as string
  loading.value = true
  try {
    const res = await getViewDetail(id)
    if (res.data) {
      scenicData.value = res.data
      
      // 上报浏览任务
      reportViewTask(id)

      // 获取评论列表
      fetchComments(id)
      
      // 检查是否已收藏
      try {
        const collectRes = await checkCollection([id])
        if (collectRes.data && collectRes.data.length > 0) {
          isCollected.value = true
        }
      } catch (e) {
        console.error('检查收藏状态失败', e)
      }

      // 检查是否已点赞
      try {
        const likeRes = await checkLike(id)
        if (likeRes.code === 200) {
          isLiked.value = likeRes.data === true
        }
      } catch (e) {
        console.error('检查点赞状态失败', e)
      }
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取详情失败')
  } finally {
    loading.value = false
    nextTick(() => {
      if (scenicData.value.location) {
        initMapLazy()
      }
    })
  }
})

const reportViewTask = async (viewId: string) => {
  try {
    await reportView(viewId)
  } catch (e) {
    console.error('上报浏览任务失败', e)
  }
}

onUnmounted(() => {
  if (mapInstance) {
    mapInstance.destroy()
  }
})

const toggleCollection = async () => {
  const id = (scenicData.value.id || route.params.id) as string
  if (!id) return
  
  try {
    const res = await collectView({
      viewId: id,
      isCollect: !isCollected.value
    })
    
    if (res.code === 200) {
      isCollected.value = !isCollected.value
      ElMessage.success(isCollected.value ? '收藏成功' : '已取消收藏')
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const toggleLike = async () => {
  const id = (scenicData.value.id || route.params.id) as string
  if (!id) return

  try {
    const res = await likeView({
      viewId: id,
      isLike: !isLiked.value
    })
    
    if (res.code === 200) {
      isLiked.value = !isLiked.value
      ElMessage.success(isLiked.value ? '点赞成功' : '已取消点赞')
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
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

// 票种定义
interface TicketType {
  id: string | number
  name: string
  priceRate: number // 价格倍率
  needIdCard: boolean
  desc: string
}

const ticketTypes = ref<TicketType[]>([
  { id: 1, name: '成人票', priceRate: 1, needIdCard: true, desc: '需携带身份证入园' },
  { id: 2, name: '儿童票', priceRate: 0.5, needIdCard: false, desc: '1.2米以下或6周岁以下' },
  { id: 3, name: '学生票', priceRate: 0.5, needIdCard: true, desc: '需持有效学生证' },
  { id: 4, name: '老年票', priceRate: 0.5, needIdCard: true, desc: '60周岁以上' }
])

// 票种数量状态
const ticketCounts = ref<Record<string, number>>({})

interface Visitor {
  name: string
  idCard: string
  ticketTypeId: string | number
}

const bookingForm = ref({
  contactName: '',
  contactPhone: '',
  payType: 2,
  visitors: [] as Visitor[]
})

// 获取票种信息辅助函数
const getTicketType = (id: string | number) => ticketTypes.value.find(t => t.id == id)

const submitting = ref(false)

// 计算总价
const totalPrice = computed(() => {
  let total = 0
  const basePrice = scenicData.value.cost || 0
  
  for (const [id, count] of Object.entries(ticketCounts.value)) {
    const type = getTicketType(id)
    if (type) {
      total += basePrice * type.priceRate * count
    }
  }
  return total.toFixed(2)
})

// 计算总票数
const totalQuantity = computed(() => {
  return Object.values(ticketCounts.value).reduce((a, b) => a + b, 0)
})

// 处理票数变更
const updateTicketCount = (typeId: string | number, delta: number) => {
  const currentCount = ticketCounts.value[typeId] || 0
  const newCount = currentCount + delta
  
  if (newCount < 0) return
  if (newCount > 99) return // 简单限制
  
  ticketCounts.value[typeId] = newCount
  
  if (delta > 0) {
    // 增加：添加一个该类型的游客
    bookingForm.value.visitors.push({
      name: '',
      idCard: '',
      ticketTypeId: typeId
    })
  } else {
    // 减少：移除最后一个该类型的游客
    // 优先移除信息为空的，如果都填了，就移除最后一个
    const visitorsOfType = bookingForm.value.visitors
      .map((v, idx) => ({ ...v, idx }))
      .filter(v => v.ticketTypeId == typeId)
      
    const lastVisitor = visitorsOfType[visitorsOfType.length - 1]
    if (lastVisitor) {
      bookingForm.value.visitors.splice(lastVisitor.idx, 1)
    }
  }
}

// 简单的身份证校验
const validateIdCard = (id: string) => {
  return /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/.test(id)
}

const confirmBooking = async () => {
  if (bookingForm.value.visitors.length === 0) {
    ElMessage.warning('请至少选择一张门票')
    return
  }
  
  // 验证游客信息
  for (let i = 0; i < bookingForm.value.visitors.length; i++) {
    const visitor = bookingForm.value.visitors[i]
    if (!visitor) continue
    const ticketType = getTicketType(visitor.ticketTypeId.toString()) // Ensure string for lookup if needed, or update helper
    
    if (!visitor.name) {
      ElMessage.warning(`请输入第 ${i + 1} 位游客 (${ticketType?.name}) 的姓名`)
      return
    }
    
    if (ticketType?.needIdCard) {
      if (!visitor.idCard) {
        ElMessage.warning(`请输入第 ${i + 1} 位游客 (${ticketType?.name}) 的身份证号`)
        return
      }
      if (!validateIdCard(visitor.idCard)) {
        ElMessage.warning(`第 ${i + 1} 位游客 (${ticketType?.name}) 身份证号格式不正确`)
        return
      }
    }
  }

  if (!bookingForm.value.contactName) {
    ElMessage.warning('请输入联系人姓名')
    return
  }
  if (!bookingForm.value.contactPhone) {
    ElMessage.warning('请输入联系人手机号码')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(bookingForm.value.contactPhone)) {
    ElMessage.warning('联系人手机号格式不正确')
    return
  }
  
  submitting.value = true
  try {
    const scenicId = scenicData.value.id || route.params.id as string
    if (!scenicId) {
        ElMessage.error('景区信息缺失')
        return
    }

    // 构建订单对象
    const orderDTO: OrderCreateDTO = {
        type: 1, // 景点
        targetId: scenicId.toString(),
        targetName: scenicData.value.name || '未知景点',
        contactName: bookingForm.value.contactName,
        contactPhone: bookingForm.value.contactPhone,
        // 景点门票通常是当日有效，这里简单处理为今天
        useStartTime: new Date().toISOString().split('T')[0] + ' 00:00:00',
        useEndTime: new Date().toISOString().split('T')[0] + ' 23:59:59',
        items: bookingForm.value.visitors.map(visitor => {
            const type = getTicketType(visitor.ticketTypeId.toString())
            return {
                skuId: visitor.ticketTypeId,
                skuName: type?.name || '门票',
                price: (scenicData.value.cost || 0) * (type?.priceRate || 1),
                visitorName: visitor.name,
                visitorIdCard: visitor.idCard
            }
        }),
        payType: bookingForm.value.payType || 2
    }

    // 创建订单
    const createRes = await createOrder(orderDTO)
    if (createRes.code === 200 && createRes.data) {
        const orderId = createRes.data
        ElMessage.success('订单创建成功，正在跳转支付...')
        
        // 发起支付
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
            
            showBuyDialog.value = false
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

// 初始化时设置默认联系人（模拟）
const handleBuyTicket = () => {
  // 重置票数
  ticketTypes.value.forEach(t => ticketCounts.value[t.id] = 0)
  // 默认一张成人票
  ticketCounts.value[1] = 1
  
  bookingForm.value = {
    contactName: '张三', 
    contactPhone: '13800138000',
    payType: 2,
    visitors: [{ name: '', idCard: '', ticketTypeId: 1 }]
  }
  showBuyDialog.value = true
}

const submitComment = async () => {
  if (!commentForm.value.content) {
    ElMessage.warning('请输入评价内容')
    return
  }

  isSubmittingComment.value = true
  
  try {
    // 检查是否有正在上传的图片
    const uploadingFiles = commentForm.value.fileList.filter(f => f.status === 'uploading' || f.status === 'ready')
    if (uploadingFiles.length > 0) {
      ElMessage.warning('图片正在上传中，请稍候...')
      isSubmittingComment.value = false
      return
    }

    // 提取上传成功的图片 URL
    // 直接使用文件的 url 属性，因为我们在 handleUpload 中已经将其设置为远程地址
    const uploadedImages = commentForm.value.fileList
      .filter(file => file.status === 'success' && file.url && file.url.startsWith('http'))
      .map(file => file.url as string)
      .join(',')

    // 实际调用发布接口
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
.common-layout {
  min-height: 100vh;
  background-color: #f6f9fc;
}

.main-content {
  padding: 0;
  display: flex;
  justify-content: center;
}

.detail-container {
  width: 100%;
  background: #f6f9fc;
}

/* Hero Section */
.hero-container {
  height: 480px;
  position: relative;
  background-color: #f0f2f5;
  border-radius: 0 0 32px 32px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0,0,0,0.08);
  margin-bottom: 20px;
}

.hero-carousel {
  width: 100%;
  height: 100%;
}

.banner-image {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,0.1) 0%, rgba(0,0,0,0.3) 50%, rgba(0,0,0,0.8) 100%);
  pointer-events: none;
  z-index: 1;
}

.back-nav {
  position: absolute;
  top: 24px;
  left: 24px;
  z-index: 10;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #fff;
  cursor: pointer;
  padding: 8px 16px;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(8px);
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.back-nav:hover {
  background: rgba(0, 0, 0, 0.6);
  transform: translateX(-2px);
  border-color: rgba(255, 255, 255, 0.4);
}

.hero-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 2;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 0 20px 100px; /* Increased bottom padding to avoid overlap with content cards */
  animation: slideUp 0.8s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero-badges {
  margin-bottom: 12px;
  display: flex;
  gap: 10px;
}

.badge {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 600;
  backdrop-filter: blur(4px);
  color: #fff;
}

.badge-5a {
  background: linear-gradient(135deg, #fbbf24 0%, #d97706 100%);
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.badge-type {
  background: rgba(0, 0, 0, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.hero-title {
  font-size: 42px;
  font-weight: 800;
  margin: 0 0 16px;
  color: #fff;
  text-shadow: 0 2px 10px rgba(0,0,0,0.6);
  letter-spacing: 1px;
}

.hero-meta {
  display: flex;
  gap: 24px;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.95);
  text-shadow: 0 1px 4px rgba(0,0,0,0.6);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* Content Layout */
.content-wrapper {
  max-width: 1200px;
  margin: -60px auto 40px;
  padding: 0 20px;
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  align-items: start; /* Ensure items start at the top */
}

.section-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.02);
  transition: all 0.3s ease;
}

.section-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.right-column {
  position: sticky;
  top: 84px; /* Header height + padding */
  height: fit-content;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
  margin: 0 0 20px;
  padding-left: 12px;
  border-left: 4px solid #3b82f6;
  line-height: 1;
}

.section-title.mb-0 {
  margin-bottom: 0;
}

.card-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f3f4f6;
}

/* Info List Layout */
.info-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;
}

.info-list-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.item-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #eff6ff;
  color: #3b82f6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.item-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.label {
  font-size: 13px;
  color: #6b7280;
}

.value {
  font-size: 16px;
  color: #111827;
  font-weight: 500;
  line-height: 1.5;
}

.price-badge {
  display: flex;
  align-items: baseline;
  color: #ef4444;
}

.currency { font-size: 16px; font-weight: 600; margin-right: 2px; }
.amount { font-size: 32px; font-weight: 800; line-height: 1; }
.unit { font-size: 13px; color: #6b7280; margin-left: 4px; }
.free-text { color: #10b981; font-weight: 700; font-size: 24px; }

/* Action Bar */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid #f3f4f6;
}

.interactive-btns {
  display: flex;
  align-items: center;
}

.action-label {
  font-size: 12px;
  color: #6b7280;
  margin-left: 8px;
  margin-right: 24px;
}

.buy-btn {
  padding: 0 40px;
  font-weight: 600;
  font-size: 16px;
  border-radius: 50px;
}

/* Intro & Tags */
.intro-content p {
  color: #4b5563;
  line-height: 1.8;
  margin-bottom: 16px;
}

.tags-container {
  display: flex;
  gap: 8px;
}

/* Comments */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.comment-item {
  display: flex;
  gap: 20px;
  padding: 24px 0;
  border-bottom: 1px solid #f0f0f0;
  transition: background-color 0.2s;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.username {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.date {
  font-size: 13px;
  color: #9ca3af;
}

.comment-text {
  color: #4b5563;
  font-size: 15px;
  line-height: 1.6;
  margin-bottom: 12px;
}

.comment-actions {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-top: 8px;
}

.action-btn-text, .like-action {
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
  padding: 4px 8px;
  border-radius: 6px;
}

.action-btn-text:hover, .like-action:hover {
  background-color: #f3f4f6;
  color: #3b82f6;
}

.like-action.is-liked {
  color: #F7BA2A;
}

/* Reply Section */
.reply-section {
  margin-top: 16px;
  background-color: #f8fafc;
  border-radius: 12px;
  padding: 16px 20px;
  border: 1px solid #f1f5f9;
}

.reply-trigger {
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: 16px;
  transition: all 0.2s;
  background-color: #fff;
  border: 1px solid #e5e7eb;
}

.reply-trigger:hover {
  background-color: #eff6ff;
  color: #3b82f6;
  border-color: #bfdbfe;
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

/* Right Column */
.map-preview-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.map-container {
  height: 200px;
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.map-placeholder {
  background: #e5e7eb;
  height: 100%;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  gap: 8px;
}

.map-icon { font-size: 32px; }

.nav-btn {
  width: 100%;
}

.weather-card {
  background: linear-gradient(135deg, #60a5fa 0%, #2563eb 100%);
  color: #fff;
  position: relative;
  overflow: hidden;
  border: none;
  box-shadow: 0 10px 30px -10px rgba(37, 99, 235, 0.4);
}

.weather-bg-shape {
  position: absolute;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  pointer-events: none;
}

.shape-1 {
  top: -30px;
  right: -30px;
  width: 140px;
  height: 140px;
}

.shape-2 {
  bottom: -40px;
  left: -20px;
  width: 100px;
  height: 100px;
  opacity: 0.6;
}

.card-title.text-white {
  color: #fff;
  border-left-color: rgba(255, 255, 255, 0.6);
  margin-bottom: 20px;
  font-size: 18px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.weather-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 0 8px;
}

.weather-main-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.temp-display {
  display: flex;
  align-items: flex-start;
  line-height: 1;
}

.temp-num {
  font-size: 56px;
  font-weight: 700;
  letter-spacing: -2px;
  text-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.degree {
  font-size: 28px;
  font-weight: 500;
  margin-top: 6px;
  opacity: 0.9;
}

.weather-icon-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.weather-icon {
  filter: drop-shadow(0 4px 6px rgba(0,0,0,0.1));
}

.weather-text {
  font-size: 15px;
  font-weight: 500;
  opacity: 0.95;
}

.weather-details-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  padding: 16px 24px;
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  margin-bottom: 8px;
}

.weather-divider {
  width: 1px;
  height: 24px;
  background: rgba(255, 255, 255, 0.3);
}

.weather-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.w-label {
  font-size: 12px;
  opacity: 0.8;
  letter-spacing: 0.5px;
}

.w-value {
  font-size: 16px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

@media (max-width: 768px) {
  .content-wrapper {
    grid-template-columns: 1fr;
    margin-top: -40px;
  }
  
  .hero-section {
    height: 300px;
  }
  
  .hero-title {
    font-size: 28px;
  }

  .ticket-cards-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .ticket-cards-grid {
    grid-template-columns: 1fr;
  }
}

/* Booking Dialog Styles */
:deep(.booking-dialog) {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}

:deep(.booking-dialog .el-dialog__header) {
  margin: 0;
  padding: 0;
  border-bottom: 1px solid #f0f0f0;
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
  align-items: baseline;
  gap: 12px;
}

.title-main {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.title-sub {
  font-size: 14px;
  color: #6b7280;
  font-weight: 400;
}

.close-btn {
  border: none;
  font-size: 18px;
  color: #9ca3af;
  transition: all 0.2s;
}

.close-btn:hover {
  background-color: #f3f4f6;
  color: #4b5563;
}

:deep(.booking-dialog .el-dialog__body) {
  padding: 0;
}

.booking-content-wide {
  padding: 24px 32px;
  max-height: 60vh;
  overflow-y: auto;
}

/* Form Section */
.form-section {
  margin-bottom: 24px;
}

.section-label {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
}

/* Ticket Cards Grid */
.ticket-cards-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

/* Ticket Cards with Counter */
.ticket-card-with-counter {
  position: relative;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
  background: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 140px;
  transition: all 0.2s;
}

.ticket-card-with-counter:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.ticket-card-with-counter.active {
  border-color: #3b82f6;
  background-color: #eff6ff;
}

.ticket-info {
  text-align: center;
}

.ticket-counter {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px dashed #e5e7eb;
}

.count-display {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
  min-width: 24px;
  text-align: center;
}

.visitor-type-tag {
  background: #e0e7ff;
  color: #4338ca;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  margin-right: 12px;
  white-space: nowrap;
  font-weight: 500;
}

.ticket-name {
  font-weight: 600;
  color: #111827;
  margin-bottom: 4px;
}

.ticket-price {
  color: #ef4444;
  font-weight: 700;
  margin-bottom: 4px;
}

.ticket-price .amount {
  font-size: 20px;
}

.ticket-desc {
  font-size: 12px;
  color: #9ca3af;
  line-height: 1.2;
}

/* Visitors Grid */
.visitors-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.visitor-row-card {
  display: flex;
  align-items: center;
  background: #f9fafb;
  border-radius: 8px;
  padding: 12px 16px;
  border: 1px solid #f3f4f6;
}

.visitor-num {
  width: 24px;
  height: 24px;
  background: #e5e7eb;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #6b7280;
  margin-right: 16px;
  flex-shrink: 0;
}

.visitor-inputs {
  flex: 1;
}

.no-id-tip-inline {
  display: flex;
  align-items: center;
  height: 32px;
  font-size: 13px;
  color: #9ca3af;
  padding-left: 12px;
  background: #f3f4f6;
  border-radius: 4px;
}

.form-section-title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
  margin: 24px 0 16px;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.sub-text {
  font-size: 12px;
  color: #6b7280;
  font-weight: 400;
}

:deep(.booking-dialog .el-dialog__footer) {
  padding: 0;
}

.dialog-footer-wide {
  padding: 16px 32px;
  background-color: #fff;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-info {
  display: flex;
  align-items: baseline;
  color: #111827;
}

.price-info .label {
  font-size: 14px;
  margin-right: 8px;
}

.price-info .total-amount {
  font-size: 32px;
  font-weight: 700;
  color: #ef4444;
  line-height: 1;
  margin-right: 8px;
}

.price-info .currency {
  font-size: 18px;
  font-weight: 600;
  color: #ef4444;
  margin-right: 2px;
}

.detail-text {
  font-size: 13px;
  color: #9ca3af;
}

.footer-btns {
  display: flex;
  gap: 12px;
}

.pay-btn {
  padding: 0 40px;
  font-weight: 600;
  font-size: 16px;
}
/* Validity Notice */
.validity-notice {
  margin-bottom: 24px;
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

/* Comment Dialog Styles */
:deep(.comment-dialog) {
  border-radius: 20px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

:deep(.comment-dialog .el-dialog__header) {
  margin: 0;
  padding: 24px 32px;
  border-bottom: 1px solid #f3f4f6;
  background: #fff;
}

:deep(.comment-dialog .el-dialog__title) {
  font-weight: 700;
  font-size: 20px;
  color: #111827;
}

:deep(.comment-dialog .el-dialog__body) {
  padding: 32px;
  background: #fff;
}

:deep(.comment-dialog .el-dialog__footer) {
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
.rating-section {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 24px;
  margin-bottom: 24px;
  border-bottom: 1px dashed #e5e7eb;
}

.rating-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  min-width: 70px; /* 固定宽度对齐 */
}

/* Content Section */
.content-section {
  width: 100%;
  margin-bottom: 28px;
}

:deep(.custom-textarea .el-textarea__inner) {
  border-radius: 12px;
  padding: 16px;
  font-size: 15px;
  background-color: #f9fafb;
  border: 1px solid #e5e7eb;
  transition: all 0.2s;
  margin-top: 8px; /* 输入框与标题间距 */
}

:deep(.el-form-item__label) {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 0; /* 移除默认margin，由内部元素控制 */
  line-height: 1.5;
}

/* Upload Section */
.upload-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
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
  gap: 4px;
}

.upload-icon {
  font-size: 24px;
}

.upload-text {
  font-size: 12px;
}

:deep(.custom-upload .el-upload--picture-card) {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  border: 1px dashed #d1d5db;
  background-color: #f9fafb;
  transition: all 0.2s;
}

:deep(.custom-upload .el-upload--picture-card:hover) {
  border-color: #3b82f6;
  background-color: #eff6ff;
  color: #3b82f6;
}

:deep(.custom-upload .el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  border: none;
}

/* Footer Buttons */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
}

.cancel-btn {
  padding: 0 32px;
  border-radius: 8px;
  font-weight: 500;
}

.submit-btn {
  padding: 0 40px;
  border-radius: 8px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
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
.comment-body {
  flex: 1;
}

.load-more-comments {
  text-align: center;
  padding: 12px 24px;
  color: #6b7280;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.3s;
  background-color: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 20px;
  margin: 24px auto 0;
  width: fit-content;
  box-shadow: 0 2px 6px rgba(0,0,0,0.05);
}

.pay-type-group {
  display: flex;
  gap: 20px;
}

.pay-radio {
  margin-right: 0 !important;
  height: auto !important;
  padding: 12px 20px !important;
  border-radius: 8px !important;
}

.pay-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pay-icon {
  width: 24px;
  height: 24px;
}
</style>