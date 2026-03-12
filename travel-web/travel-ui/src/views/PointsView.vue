<template>
  <div class="points-page">
    <HeaderBar />
    
    <!-- Top Banner & User Info -->
    <div class="points-header">
      <div class="header-bg-decoration">
        <div class="circle c1"></div>
        <div class="circle c2"></div>
        <div class="circle c3"></div>
        <svg class="header-wave" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 320">
          <path fill="#f5f7fa" fill-opacity="1" d="M0,96L48,112C96,128,192,160,288,160C384,160,480,128,576,112C672,96,768,96,864,112C960,128,1056,160,1152,160C1248,160,1344,128,1392,112L1440,96L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z"></path>
        </svg>
      </div>
      <div class="header-content">
        <div class="user-info-card">
          <div class="avatar-section">
            <el-avatar :size="64" :src="avatar" />
            <div class="user-details">
              <div class="user-name">{{ nickName }}</div>
              <div class="user-points">
                <span class="points-num">{{ userPoints }}</span>
                <span class="points-label">积分</span>
              </div>
            </div>
          </div>
          <div class="check-in-section">
            <div class="check-in-days">已连续签到 <span class="days-num">{{ checkInDays }}</span> 天</div>
            <el-button type="primary" round class="check-in-btn" :disabled="isCheckedIn" @click="handleCheckIn">
              {{ isCheckedIn ? '今日已签到' : '立即签到 +10积分' }}
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="main-container">
      <el-row :gutter="20">
        <!-- Left Column: Tasks & Activities -->
        <el-col :span="16">
          <!-- Daily Check-in Progress -->
          <el-card class="section-card mb-20">
            <template #header>
              <div class="card-header">
                <span>📅 签到领好礼</span>
                <span class="sub-text">连续签到7天可获得额外大奖</span>
              </div>
            </template>
            <div class="check-in-steps">
              <div v-for="day in 7" :key="day" class="step-item" :class="{ 'active': day <= checkInDays }">
                <div class="step-circle">
                  <el-icon v-if="day <= checkInDays"><Check /></el-icon>
                  <span v-else>+{{ day === 7 ? 50 : 10 }}</span>
                </div>
                <div class="step-label">{{ day }}天</div>
              </div>
              <div class="progress-line">
                <div class="progress-bar" :style="{ width: `${(checkInDays / 7) * 100}%` }"></div>
              </div>
            </div>
          </el-card>

          <!-- Task Center -->
          <el-card class="section-card mb-20">
            <template #header>
              <div class="card-header">
                <span>📝 任务中心</span>
                <el-tag type="success" effect="plain" round size="small">做任务 赚积分</el-tag>
              </div>
            </template>
            <div class="task-list">
              <div v-for="task in tasks" :key="task.id" class="task-item">
                <div class="task-icon">
                  <el-icon :size="24" :color="task.iconColor"><component :is="task.icon" /></el-icon>
                </div>
                <div class="task-content">
                  <div class="task-title">{{ task.title }}</div>
                  <div class="task-desc">{{ task.desc }}</div>
                </div>
                <div class="task-action">
                  <span class="reward">+{{ task.reward }} 积分</span>
                  <el-button 
                    :type="task.status === 1 ? 'primary' : (task.status === 2 ? 'success' : 'info')" 
                    size="small" 
                    round
                    :disabled="task.status === 2"
                    @click="handleTask(task)"
                  >
                    {{ task.status === 0 ? (task.id === 1 ? '去签到' : '去完成') : (task.status === 1 ? '领取' : '已完成') }}
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- Right Column: Lottery & Ranking -->
        <el-col :span="8">
          <!-- Lucky Draw -->
          <el-card class="section-card mb-20 lucky-card">
            <div class="lucky-draw-box">
              <h3>🎡 积分大转盘</h3>
              <p>100积分/次，赢取千元大奖</p>
              <div class="lucky-wheel">
                <div class="wheel-pointer" @click="handleLottery">
                  <span>抽奖</span>
                </div>
              </div>
              <div class="lucky-winners">
                <div class="winner-scroll">
                  <p v-for="(winner, i) in winners" :key="i">🎉 恭喜 {{ winner }} 获得 50积分</p>
                </div>
              </div>
            </div>
          </el-card>

          <!-- Hot Exchange Ranking -->
          <el-card class="section-card">
            <template #header>
              <div class="card-header">
                <span>🔥 兑换榜单</span>
              </div>
            </template>
            <div class="ranking-list">
              <div v-for="(item, index) in rankingList" :key="index" class="ranking-item">
                <span class="rank-num" :class="`rank-${index + 1}`">{{ index + 1 }}</span>
                <div class="rank-info">
                  <div class="rank-name">{{ item.name }}</div>
                  <div class="rank-hot">🔥 {{ item.hot }}人已兑换</div>
                </div>
                <el-image :src="item.image" class="rank-img" fit="cover" />
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- Points Mall -->
      <div class="mall-section">
        <div class="section-title">
          <h2>🎁 积分商城</h2>
          <div class="mall-tabs">
            <span 
              v-for="tab in mallTabs" 
              :key="tab.value" 
              :class="{ active: currentMallTab === tab.value }"
              @click="currentMallTab = tab.value"
            >
              {{ tab.label }}
            </span>
          </div>
        </div>
        
        <div class="goods-grid">
          <el-card 
            v-for="goods in filteredGoods" 
            :key="goods.id" 
            class="goods-card" 
            :body-style="{ padding: '0px' }"
            shadow="hover"
          >
            <div class="goods-img-wrapper">
              <el-image :src="goods.image" class="goods-img" fit="cover" />
              <div class="goods-tag" v-if="goods.tag">{{ goods.tag }}</div>
            </div>
            <div class="goods-info">
              <div class="goods-name">{{ goods.name }}</div>
              <div class="goods-price">
                <span class="points">{{ goods.points }}</span> 积分
                <span v-if="goods.price" class="cash">+ ¥{{ goods.price }}</span>
              </div>
              <el-button type="primary" class="exchange-btn" @click="handleExchange(goods)">立即兑换</el-button>
            </div>
          </el-card>
        </div>
      </div>
    </div>

    <!-- Lottery Result Dialog -->
    <el-dialog v-model="showLotteryResult" title="抽奖结果" width="300px" center>
      <div class="lottery-result">
        <el-icon :size="50" color="#f56c6c"><Present /></el-icon>
        <p class="result-text">恭喜获得 <span class="highlight">20积分</span></p>
      </div>
      <template #footer>
        <el-button type="primary" @click="showLotteryResult = false">开心收下</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Edit, Share, ChatLineRound, User, Present } from '@element-plus/icons-vue'
import { sign, isSign, getSignDays, checkHotView, claimHotViewReward, claimSignReward, checkSignReward, checkHotViewReward, claimUserInfoReward, checkUserInfoReward } from '@/api/point'
import { getUserInfo } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const router = useRouter()

// User Data
const userPoints = ref(0)
const checkInDays = ref(3)
const isCheckedIn = ref(false)
const nickName = ref('用户')
const avatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

const fetchUserInfo = async (skipProfileCheck = false) => {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      console.log('fetchUserInfo success', res.data)
      userPoints.value = res.data.points || 0
      nickName.value = res.data.nickName || '用户'
      if (res.data.avatar) {
        avatar.value = res.data.avatar
      }
      // Update store as well
      userStore.setUserInfo(res.data)
      if (!skipProfileCheck) {
        checkProfileTaskStatus(res.data)
      }
    }
  } catch (error) {
    console.error('Failed to fetch user info', error)
  }
}

const checkSignStatus = async () => {
  try {
    const res = await isSign()
    if (res.code === 200) {
      isCheckedIn.value = !!res.data
      updateSignInTaskStatus()
    }
  } catch (error) {
    console.error('Failed to check sign status', error)
  }
}

const updateSignInTaskStatus = async () => {
  const signInTask = tasks.value.find(t => t.id === 1)
  if (signInTask) {
    if (!isCheckedIn.value) {
      signInTask.status = 0
    } else {
      // Check if reward is already claimed
      try {
        const res = await checkSignReward()
        if (res.code === 200 && res.data) {
          signInTask.status = 2 // Already claimed
        } else {
          signInTask.status = 1 // Can claim
        }
      } catch (e) {
        console.error('Check sign reward failed', e)
        signInTask.status = 1 // Fallback to claim
      }
    }
  }
}

const fetchSignDays = async () => {
  try {
    const res = await getSignDays()
    if (res.code === 200 && typeof res.data === 'number') {
      checkInDays.value = res.data
    }
  } catch (error) {
    console.error('Failed to fetch sign days', error)
  }
}

const checkHotViewTaskStatus = async () => {
  try {
    // 1. Check if already claimed
    let isClaimed = false
    try {
      // Use checkHotViewReward from backend
      const claimedRes = await checkHotViewReward()
      isClaimed = !!(claimedRes.code === 200 && claimedRes.data)
      console.log('checkHotViewTaskStatus: isClaimed', isClaimed)
    } catch (e) {
      console.error('Check task claimed status failed', e)
    }

    const hotViewTask = tasks.value.find(t => t.id === 2)
    if (!hotViewTask) return

    if (isClaimed) {
      hotViewTask.status = 2 // Completed
      hotViewTask.desc = '已完成浏览任务'
      console.log('checkHotViewTaskStatus: task marked as completed (claimed)')
      return
    }

    // 2. Check progress
    const res = await checkHotView()
    if (res.code === 200) {
      const count = res.data || 0
      if (count >= 3) {
        hotViewTask.status = 1 // Claim
        hotViewTask.desc = `已浏览 ${count}/3 个热门景点`
      } else {
        hotViewTask.status = 0 // Go to complete
        hotViewTask.desc = `已浏览 ${count}/3 个热门景点`
      }
    }
  } catch (error) {
    console.error('Failed to check hot view task status', error)
  }
}

const checkProfileTaskStatus = async (userInfo: any) => {
  const profileTask = tasks.value.find(t => t.id === 3)
  if (!profileTask) return

  // Check if reward is already claimed from backend
  try {
    const res = await checkUserInfoReward()
    if (res.code === 200 && res.data) {
      profileTask.status = 2 // Completed
      return
    }
  } catch (e) {
    console.error('Check profile reward status failed', e)
  }

  // Check completion: nickName and avatar must not be null
  // Note: Backend might return 'null' string or actual null value, handle both if necessary
  // Assuming standard null or empty string check
  if (userInfo.nickName && userInfo.avatar) {
    profileTask.status = 1 // Claim
  } else {
    profileTask.status = 0 // Go to complete
  }
}

onMounted(async () => {
  await fetchUserInfo()
  await checkSignStatus()
  await fetchSignDays()
  await checkHotViewTaskStatus()
})

// Check-in
const handleCheckIn = async () => {
  if (isCheckedIn.value) return
  
  try {
    const res = await sign()
    if (res.code === 200) {
      isCheckedIn.value = true
      checkInDays.value++
      // Refresh user info to get latest points
      await fetchUserInfo()
      await checkSignStatus()
      await fetchSignDays()
      updateSignInTaskStatus()
      ElMessage.success('签到成功！积分 +10')
    } else {
      ElMessage.error(res.msg || '签到失败')
      if (res.msg && res.msg.includes('已签到')) {
        isCheckedIn.value = true
        updateSignInTaskStatus()
        await fetchSignDays()
      }
    }
  } catch (error: any) {
    console.error('Sign in failed', error)
    if (error.response && error.response.data && error.response.data.msg) {
      ElMessage.error(error.response.data.msg)
      // If error indicates already signed in, update UI state
      if (error.response.data.msg.includes('已签到')) {
        isCheckedIn.value = true
        updateSignInTaskStatus()
        await fetchSignDays()
      }
    } else {
      ElMessage.error('签到失败，请稍后重试')
    }
  }
}

// Tasks Data
const tasks = ref([
  { id: 1, title: '每日签到', desc: '连续签到有惊喜', reward: 10, status: 0, icon: 'Check', iconColor: '#67C23A' }, // 0:去签到 1:领取 2:已完成
  { id: 2, title: '浏览热门景点', desc: '浏览3个热门景点详情页', reward: 20, status: 0, icon: 'View', iconColor: '#409EFF' },
  { id: 3, title: '完善个人信息', desc: '补充昵称、头像等资料', reward: 50, status: 0, icon: 'User', iconColor: '#E6A23C' },
  { id: 4, title: '分享活动', desc: '分享活动给好友', reward: 30, status: 2, icon: 'Share', iconColor: '#F56C6C' },
])

const handleTask = async (task: any) => {
  if (task.status === 0) {
    if (task.id === 1) {
      // For check-in task, scroll to top
      window.scrollTo({ top: 0, behavior: 'smooth' })
    } else if (task.id === 2) {
      // For hot view task, navigate to home (or wherever hot scenics are)
      router.push('/') 
    } else if (task.id === 3) {
      // For complete profile task, navigate to profile page
      router.push('/personal-info')
    } else {
      ElMessage.info('跳转到相关页面...')
      // Router push logic here
    }
  } else if (task.status === 1) {
    if (task.id === 2) {
      try {
        const res = await claimHotViewReward()
        if (res.code === 200) {
          task.status = 2
          userPoints.value += task.reward
          ElMessage.success(`领取成功！积分 +${task.reward}`)
        } else {
          ElMessage.error(res.msg || '领取失败')
        }
      } catch (e: any) {
        ElMessage.error(e.msg || '领取失败')
      }
      return
    } else if (task.id === 1) {
      // Daily sign-in reward claim
      try {
        const res = await claimSignReward()
        if (res.code === 200) {
          task.status = 2
          userPoints.value += task.reward
          ElMessage.success(`领取成功！积分 +${task.reward}`)
          await fetchUserInfo() // Refresh points
        } else {
          ElMessage.error(res.msg || '领取失败')
        }
      } catch (e: any) {
        ElMessage.error(e.msg || '领取失败')
      }
      return
    } else if (task.id === 3) {
       // Profile task claim
       const userId = userStore.userInfo?.id || userStore.userInfo?.userMobile
       if (userId) {
          try {
             const res = await claimUserInfoReward()
             if (res.code === 200) {
                localStorage.setItem(`profile_reward_claimed_${userId}`, 'true')
                // Force update task status in the reactive array
                const taskIndex = tasks.value.findIndex(t => t.id === 3)
                if (taskIndex !== -1 && tasks.value[taskIndex]) {
                   tasks.value[taskIndex]!.status = 2
                }
                userPoints.value += task.reward
                ElMessage.success(`领取成功！积分 +${task.reward}`)
                await fetchUserInfo(true) // Refresh points but skip profile status check to avoid overwrite
             } else {
                ElMessage.error(res.msg || '领取失败')
             }
          } catch (e: any) {
             ElMessage.error(e.msg || '领取失败')
          }
       }
       return
    }
    
    task.status = 2
    userPoints.value += task.reward
    ElMessage.success(`领取成功！积分 +${task.reward}`)
  }
}

// Lottery
const showLotteryResult = ref(false)
const winners = ref(['用户88**', '用户小**', '用户Tr**', '用户李**'])
const handleLottery = () => {
  if (userPoints.value < 100) {
    ElMessage.warning('积分不足100，无法抽奖')
    return
  }
  
  ElMessageBox.confirm('确定消耗100积分进行抽奖吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userPoints.value -= 100
    // Simulate lottery delay
    setTimeout(() => {
      showLotteryResult.value = true
      userPoints.value += 20 // Simulate win
    }, 1000)
  }).catch(() => {})
}

// Ranking Data
const rankingList = ref([
  { name: '10元无门槛券', hot: 2345, image: 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?ixlib=rb-1.2.1&auto=format&fit=crop&w=200&q=80' },
  { name: '景区门票9折券', hot: 1890, image: 'https://images.unsplash.com/photo-1552566626-52f8b828add9?ixlib=rb-1.2.1&auto=format&fit=crop&w=200&q=80' },
  { name: '定制旅行背包', hot: 1200, image: 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?ixlib=rb-1.2.1&auto=format&fit=crop&w=200&q=80' },
])

// Mall Data
const currentMallTab = ref('all')
const mallTabs = [
  { label: '全部商品', value: 'all' },
  { label: '超值券包', value: 'coupon' },
  { label: '实物好礼', value: 'gift' },
  { label: '虚拟权益', value: 'virtual' },
]

const allGoods = [
  { id: 1, name: '10元无门槛代金券', points: 1000, type: 'coupon', image: 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80', tag: '热销' },
  { id: 2, name: '景区门票9折券', points: 500, type: 'coupon', image: 'https://images.unsplash.com/photo-1552566626-52f8b828add9?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80' },
  { id: 3, name: '定制旅行背包', points: 5000, price: 0, type: 'gift', image: 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80', tag: '限量' },
  { id: 4, name: '舒适U型枕', points: 2000, price: 0, type: 'gift', image: 'https://images.unsplash.com/photo-1520697968532-6192138a4d40?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80' },
  { id: 5, name: 'VIP月卡会员', points: 3000, type: 'virtual', image: 'https://images.unsplash.com/photo-1611162617474-5b21e879e113?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80' },
  { id: 6, name: '50元酒店抵扣券', points: 4500, type: 'coupon', image: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80' },
  { id: 7, name: '旅行收纳袋套装', points: 1500, price: 9.9, type: 'gift', image: 'https://images.unsplash.com/photo-1553531580-652231dae097?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80' },
  { id: 8, name: '快速通道权益', points: 800, type: 'virtual', image: 'https://images.unsplash.com/photo-1519817914152-22d216bb9170?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80' },
]

const filteredGoods = computed(() => {
  if (currentMallTab.value === 'all') return allGoods
  return allGoods.filter(g => g.type === currentMallTab.value)
})

const handleExchange = (goods: any) => {
  if (userPoints.value < goods.points) {
    ElMessage.error('积分不足，无法兑换')
    return
  }
  
  ElMessageBox.confirm(`确定消耗 ${goods.points} 积分兑换 "${goods.name}" 吗？`, '兑换确认', {
    confirmButtonText: '确认兑换',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    userPoints.value -= goods.points
    ElMessage.success('兑换成功！请在"我的订单"或"卡券包"查看')
  }).catch(() => {})
}
</script>

<style scoped>
.points-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 40px;
}

.points-header {
  height: 200px;
  position: relative;
  margin-bottom: 60px;
  /* Removed overflow: hidden to allow user-info-card to overflow */
}

.header-bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden; /* Only clip the background decorations */
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 99%, #fecfef 100%);
  background-image: linear-gradient(to top, #ff0844 0%, #ffb199 100%);
  z-index: 0;
}

.header-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: auto;
  z-index: 1;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(5px);
}

.c1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -50px;
  background: radial-gradient(circle, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0) 70%);
  animation: float 6s ease-in-out infinite;
}

.c2 {
  width: 200px;
  height: 200px;
  top: 50px;
  right: 10%;
  background: radial-gradient(circle, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0) 70%);
  animation: float 8s ease-in-out infinite;
  animation-delay: 1s;
}

.c3 {
  width: 100px;
  height: 100px;
  bottom: 50px;
  left: 20%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0) 70%);
  animation: float 7s ease-in-out infinite;
  animation-delay: 2s;
}

@keyframes float {
  0% { transform: translateY(0px); }
  50% { transform: translateY(-20px); }
  100% { transform: translateY(0px); }
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: flex-end;
  padding-bottom: 0;
  position: relative;
  z-index: 1; /* Ensure content is above background */
}

.user-info-card {
  background: white;
  border-radius: 16px;
  padding: 24px 40px;
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 8px 20px rgba(0,0,0,0.1);
  transform: translateY(50%); /* Half overlap */
  margin: 0 20px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.points-num {
  font-size: 32px;
  font-weight: 700;
  color: #ff5e62;
  margin-right: 4px;
}

.points-label {
  font-size: 14px;
  color: #999;
}

.check-in-section {
  text-align: right;
}

.check-in-days {
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
}

.days-num {
  color: #ff5e62;
  font-weight: 700;
  font-size: 18px;
}

.check-in-btn {
  background: linear-gradient(90deg, #ff9966, #ff5e62);
  border: none;
  padding: 12px 30px;
  font-size: 16px;
  box-shadow: 0 4px 10px rgba(255, 94, 98, 0.3);
}

.check-in-btn:disabled {
  background: #e0e0e0;
  color: #999;
  box-shadow: none;
}

.main-container {
  max-width: 1200px;
  margin: 60px auto 0;
  padding: 0 20px;
  position: relative;
  z-index: 2; /* Ensure main content is above header card as requested */
}

.mb-20 {
  margin-bottom: 20px;
}

.section-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
}

.sub-text {
  font-size: 12px;
  color: #999;
  font-weight: normal;
  margin-left: 10px;
}

/* Check-in Steps */
.check-in-steps {
  position: relative;
  display: flex;
  justify-content: space-between;
  padding: 20px 10px;
}

.progress-line {
  position: absolute;
  top: 35px;
  left: 30px;
  right: 30px;
  height: 4px;
  background: #f0f0f0;
  z-index: 0;
  border-radius: 2px;
}

.progress-bar {
  height: 100%;
  background: #ff5e62;
  border-radius: 2px;
  transition: width 0.5s ease;
}

.step-item {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.step-circle {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: #fff;
  border: 2px solid #ddd;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 12px;
  color: #999;
  transition: all 0.3s;
}

.step-item.active .step-circle {
  background: #ff5e62;
  border-color: #ff5e62;
  color: white;
  box-shadow: 0 2px 8px rgba(255, 94, 98, 0.4);
}

.step-label {
  font-size: 12px;
  color: #999;
}

.step-item.active .step-label {
  color: #333;
  font-weight: 500;
}

/* Task List */
.task-item {
  display: flex;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.task-item:last-child {
  border-bottom: none;
}

.task-icon {
  width: 40px;
  height: 40px;
  background: #f9f9f9;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 16px;
}

.task-content {
  flex: 1;
}

.task-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.task-desc {
  font-size: 12px;
  color: #999;
}

.task-action {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reward {
  color: #ff5e62;
  font-weight: 600;
  font-size: 14px;
}

/* Lucky Draw */
.lucky-card {
  background: linear-gradient(135deg, #fff5f5 0%, #fff 100%);
}

.lucky-draw-box {
  text-align: center;
  padding: 10px;
}

.lucky-draw-box h3 {
  color: #ff5e62;
  margin-bottom: 5px;
}

.lucky-draw-box p {
  font-size: 12px;
  color: #999;
  margin-bottom: 20px;
}

.lucky-wheel {
  width: 180px;
  height: 180px;
  background: url('https://cdn-icons-png.flaticon.com/512/3659/3659918.png') no-repeat center/contain; /* Placeholder wheel */
  margin: 0 auto 20px;
  position: relative;
  animation: rotate 10s linear infinite;
}

.wheel-pointer {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: #ff5e62;
  border-radius: 50%;
  color: white;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  cursor: pointer;
  border: 4px solid white;
  box-shadow: 0 4px 10px rgba(0,0,0,0.2);
  z-index: 10;
}

.lucky-winners {
  background: rgba(255,255,255,0.8);
  border-radius: 8px;
  padding: 10px;
  font-size: 12px;
  color: #666;
  height: 40px;
  overflow: hidden;
}

/* Ranking */
.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rank-num {
  width: 20px;
  height: 20px;
  background: #eee;
  border-radius: 4px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 12px;
  color: #999;
  font-weight: bold;
}

.rank-1 { background: #ff5e62; color: white; }
.rank-2 { background: #ff9966; color: white; }
.rank-3 { background: #ffcc00; color: white; }

.rank-info {
  flex: 1;
}

.rank-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rank-hot {
  font-size: 12px;
  color: #999;
}

.rank-img {
  width: 40px;
  height: 40px;
  border-radius: 4px;
}

/* Mall Section */
.mall-section {
  margin-top: 30px;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title h2 {
  font-size: 24px;
  color: #333;
}

.mall-tabs {
  display: flex;
  gap: 20px;
}

.mall-tabs span {
  cursor: pointer;
  padding: 6px 16px;
  border-radius: 20px;
  color: #666;
  transition: all 0.3s;
}

.mall-tabs span.active {
  background: #ff5e62;
  color: white;
  font-weight: 500;
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.goods-card {
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.3s;
}

.goods-card:hover {
  transform: translateY(-5px);
}

.goods-img-wrapper {
  position: relative;
  height: 160px;
}

.goods-img {
  width: 100%;
  height: 100%;
}

.goods-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: #ff5e62;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.goods-info {
  padding: 16px;
}

.goods-name {
  font-size: 15px;
  color: #333;
  margin-bottom: 10px;
  height: 42px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.goods-price {
  color: #ff5e62;
  font-size: 14px;
  margin-bottom: 12px;
}

.goods-price .points {
  font-size: 20px;
  font-weight: 700;
}

.goods-price .cash {
  font-size: 12px;
  color: #999;
  margin-left: 4px;
}

.exchange-btn {
  width: 100%;
  background-color: #ff5e62;
  border-color: #ff5e62;
}

.exchange-btn:hover {
  background-color: #ff787b;
  border-color: #ff787b;
}

.lottery-result {
  text-align: center;
  padding: 20px 0;
}

.result-text {
  font-size: 18px;
  margin-top: 10px;
  color: #333;
}

.highlight {
  color: #ff5e62;
  font-weight: bold;
}

@media (max-width: 768px) {
  .goods-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>