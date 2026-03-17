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
                    :disabled="task.status === 2 || task.status === 3"
                    @click="handleTask(task)"
                  >
                    {{ task.status === 0 ? (task.id === 1 ? '去签到' : '去完成') : (task.status === 1 ? '领取' : (task.status === 2 ? '已完成' : '待开放')) }}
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
              <div class="lucky-header">
                <h3>🎡 积分大转盘</h3>
                <el-popover
                  placement="bottom"
                  title="🎁 奖品说明"
                  :width="250"
                  trigger="hover"
                >
                  <template #reference>
                    <el-icon class="info-icon"><InfoFilled /></el-icon>
                  </template>
                  <div class="prize-info-content">
                    <p class="prize-tip">单次抽奖消耗 100 积分</p>
                    <div class="prize-list">
                      <div class="prize-item" v-for="(item, i) in prizeList" :key="i">
                        <span class="prize-name">{{ item.name }}</span>
                        <span class="prize-rate">{{ item.rate }}%</span>
                      </div>
                    </div>
                  </div>
                </el-popover>
              </div>
              <p class="sub-title">100积分/次，赢取千元大奖</p>
              <div class="lucky-wheel">
                <div class="wheel-pointer" @click="handleLottery">
                  <span>抽奖</span>
                </div>
              </div>
              <div class="lucky-winners">
                <div class="winner-scroll" :style="scrollStyle" @transitionend="handleTransitionEnd">
                  <p v-for="(winner, i) in winnersList" :key="i">🎉 恭喜 <span>{{ winner.name }}</span> 获得 <span class="highlight-prize">{{ winner.prize }}</span></p>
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
              <div class="ranking-scroll-area">
                <div v-for="(item, index) in rankingList" :key="index" class="ranking-item">
                  <span class="rank-num" :class="`rank-${index + 1}`">{{ index + 1 }}</span>
                  <div class="rank-info">
                    <div class="rank-name">{{ item.name }}</div>
                    <div class="rank-hot">🔥 {{ item.exchangeCount }}人已兑换</div>
                  </div>
                  <el-image :src="item.image" class="rank-img" fit="cover" />
                </div>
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
              @click="handleTabChange(tab.value)"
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
    <el-dialog v-model="showLotteryResult" title="🎉 抽奖结果" width="300px" center>
      <div class="lottery-result">
        <el-icon :size="50" color="#f56c6c"><Present /></el-icon>
        <p class="result-text" v-if="lotteryPrize === '谢谢参与'">很遗憾，这次没有中奖哦~</p>
        <p class="result-text" v-else>恭喜获得 <span class="highlight">{{ lotteryPrize }}</span></p>
      </div>
      <template #footer>
        <el-button type="primary" @click="showLotteryResult = false">开心收下</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Edit, Share, ChatLineRound, User, Present, InfoFilled } from '@element-plus/icons-vue'
import { sign, isSign, getSignDays, checkHotView, claimHotViewReward, claimSignReward, checkSignReward, checkHotViewReward, claimUserInfoReward, checkUserInfoReward, getGoodsQuery, getGoodsExchangeRank, lottery, lotteryReward } from '@/api/point'
import type { GoodsVO, GoodsRankVO } from '@/api/point'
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
  await fetchGoods(0)
  await fetchRankingList()
  startWinnerScroll()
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
  { id: 1, title: '每日签到', desc: '连续签到有惊喜', reward: 10, status: 0, icon: 'Check', iconColor: '#67C23A' }, // 0:去签到 1:领取 2:已完成 3:待开放
  { id: 2, title: '浏览热门景点', desc: '浏览3个热门景点详情页', reward: 20, status: 0, icon: 'View', iconColor: '#409EFF' },
  { id: 3, title: '完善个人信息', desc: '补充昵称、头像等资料', reward: 50, status: 0, icon: 'User', iconColor: '#E6A23C' },
  { id: 4, title: '分享活动', desc: '分享活动给好友', reward: 30, status: 3, icon: 'Share', iconColor: '#909399' },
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
const lotteryPrize = ref('')

const prizeList = [
  { id: 1, name: '1000元旅行基金', rate: 0.1 },
  { id: 2, name: '50元无门槛代金券', rate: 1 },
  { id: 3, name: '1000积分', rate: 5 },
  { id: 4, name: '200积分', rate: 20 },
  { id: 5, name: '50积分', rate: 40 },
  { id: 6, name: '谢谢参与', rate: 33.9 }
]

// Dynamic Winners List
const winnerScrollIndex = ref(0)
const baseNames = ['张', '王', '李', '赵', '刘', '陈', '杨', '黄', '吴', '周']
const generateRandomWinners = () => {
  const list = []
  for (let i = 0; i < 20; i++) {
    const randomName = baseNames[Math.floor(Math.random() * baseNames.length)] + '**'
    // 过滤掉"谢谢参与"，只展示中奖信息
    const validPrizes = prizeList.filter(p => p.name !== '谢谢参与')
    // 赋予不同概率，小奖概率高
    let randomPrize = ''
    const rand = Math.random()
    if (rand < 0.05 && validPrizes.length > 0) randomPrize = validPrizes[0]?.name || '' // 1000元
    else if (rand < 0.15 && validPrizes.length > 1) randomPrize = validPrizes[1]?.name || '' // 50元券
    else if (rand < 0.3 && validPrizes.length > 2) randomPrize = validPrizes[2]?.name || '' // 1000积分
    else if (rand < 0.6 && validPrizes.length > 3) randomPrize = validPrizes[3]?.name || '' // 200积分
    else if (validPrizes.length > 4) randomPrize = validPrizes[4]?.name || '' // 50积分
    else randomPrize = validPrizes[0]?.name || '神秘大奖'
    
    list.push({ name: randomName, prize: randomPrize })
  }
  return list
}
const winnersList = ref<{ name: string; prize: string }[]>(generateRandomWinners())
// 复制第一条到最后，用于实现无缝滚动
if (winnersList.value.length > 0) {
  const firstItem = winnersList.value[0]
  if (firstItem) {
    winnersList.value.push({ 
      name: firstItem.name, 
      prize: firstItem.prize 
    })
  }
}

let scrollInterval: any = null
const isTransitioning = ref(true)

const scrollStyle = computed(() => {
  return {
    transform: `translateY(-${winnerScrollIndex.value * 30}px)`,
    transition: isTransitioning.value ? 'transform 0.5s ease-in-out' : 'none'
  }
})

const startWinnerScroll = () => {
  if (scrollInterval) clearInterval(scrollInterval)
  scrollInterval = setInterval(() => {
    // Check if document is hidden to pause the animation when tab is inactive
    if (document.hidden) return
    
    isTransitioning.value = true
    winnerScrollIndex.value++
  }, 2000) // 每2秒滚动一次
}

const handleTransitionEnd = () => {
  // 如果滚动到了最后一条（也就是第一条的复制）
  if (winnerScrollIndex.value === winnersList.value.length - 1) {
    // 关闭过渡动画，瞬间拉回顶部
    isTransitioning.value = false
    winnerScrollIndex.value = 0
  }
}

// 监听标签页可见性变化，优化后台休眠时的动画堆积问题
const handleVisibilityChange = () => {
  if (document.hidden) {
    if (scrollInterval) {
      clearInterval(scrollInterval)
      scrollInterval = null
    }
  } else {
    startWinnerScroll()
  }
}

onMounted(async () => {
  await fetchUserInfo()
  await checkSignStatus()
  await fetchSignDays()
  await checkHotViewTaskStatus()
  await fetchGoods(0)
  await fetchRankingList()
  
  // 监听标签页可见性变化，优化后台休眠时的动画堆积问题
  document.addEventListener('visibilitychange', handleVisibilityChange)
  // Only start scroll if page is visible initially
  if (!document.hidden) {
    startWinnerScroll()
  }
})

onUnmounted(() => {
  if (scrollInterval) {
    clearInterval(scrollInterval)
  }
  document.removeEventListener('visibilitychange', handleVisibilityChange)
})

const handleLottery = () => {
  if (userPoints.value < 100) {
    ElMessage.warning('积分不足100，无法抽奖')
    return
  }
  
  ElMessageBox.confirm('确定消耗100积分进行抽奖吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 1. 调用抽奖接口（消耗积分）
      const lotRes = await lottery(100)
      if (lotRes.code === 200) {
        userPoints.value -= 100 // 扣减本地积分
        
        // 模拟转盘动画时间
        setTimeout(async () => {
          // 根据概率计算抽到的奖品
          const rand = Math.random() * 100
          let accumulatedRate = 0
          let selectedPrize = prizeList[prizeList.length - 1] // 默认谢谢参与
          
          for (const prize of prizeList) {
            accumulatedRate += prize.rate
            if (rand <= accumulatedRate) {
              selectedPrize = prize
              break
            }
          }
          // 安全获取最终奖品（兜底逻辑）
          const finalPrize = selectedPrize || prizeList[prizeList.length - 1]
          if (!finalPrize) return // 理论上绝不会触发，满足TS检查

          lotteryPrize.value = finalPrize.name
          showLotteryResult.value = true
          
          // 如果中奖了（不是谢谢参与），调用发奖接口
          if (finalPrize.id !== 6) {
            const rewardRes = await lotteryReward(finalPrize.id)
            if (rewardRes.code === 200) {
              // 发奖成功，如果是积分奖励，直接更新本地数值
              if (finalPrize.name.includes('积分')) {
                const addPoints = parseInt(finalPrize.name.replace('积分', ''))
                if (!isNaN(addPoints)) {
                  userPoints.value += addPoints
                }
              }
            } else {
              ElMessage.error(rewardRes.msg || '奖品发放失败')
            }
          }
        }, 1500) // 假设动画持续 1.5 秒
      } else {
        ElMessage.error(lotRes.msg || '抽奖失败')
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.msg || error.msg || '抽奖接口调用失败')
    }
  }).catch(() => {})
}

// Ranking Data
const rankingList = ref<GoodsRankVO[]>([])

const fetchRankingList = async () => {
  try {
    const res = await getGoodsExchangeRank()
    if (res.code === 200 && res.data) {
      rankingList.value = res.data
    }
  } catch (error) {
    console.error('Failed to fetch ranking list', error)
  }
}

// Mall Data
const currentMallTab = ref<number>(0) // 0: all, 1: coupon, 2: gift, 3: virtual
const mallTabs = [
  { label: '全部商品', value: 0 },
  { label: '超值券包', value: 1 },
  { label: '实物好礼', value: 2 },
  { label: '虚拟权益', value: 3 },
]

const allGoods = ref<GoodsVO[]>([])
const filteredGoods = ref<GoodsVO[]>([])

const fetchGoods = async (type: number) => {
  try {
    const res = await getGoodsQuery(type)
    if (res.code === 200 && res.data) {
      if (type === 0) {
        allGoods.value = res.data
      }
      filteredGoods.value = res.data
    }
  } catch (error) {
    console.error('Failed to fetch goods', error)
  }
}

const handleTabChange = (value: number) => {
  currentMallTab.value = value
  fetchGoods(value)
}

const handleExchange = (goods: any) => {
  router.push(`/points/goods/${goods.id}`)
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

.lucky-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 5px;
}

.lucky-header h3 {
  color: #ff5e62;
  margin: 0;
}

.info-icon {
  color: #909399;
  cursor: pointer;
  font-size: 16px;
  transition: color 0.3s;
}

.info-icon:hover {
  color: #ff5e62;
}

.sub-title {
  font-size: 12px;
  color: #999;
  margin-bottom: 20px;
}

.prize-info-content {
  padding: 5px;
}

.prize-tip {
  font-size: 12px;
  color: #606266;
  margin-bottom: 10px;
  text-align: center;
}

.prize-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.prize-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #303133;
  padding-bottom: 4px;
  border-bottom: 1px dashed #ebeef5;
}

.prize-item:last-child {
  border-bottom: none;
}

.prize-rate {
  color: #909399;
  font-size: 12px;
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
  margin-top: 15px;
  background: rgba(255,255,255,0.5);
  border-radius: 8px;
  padding: 10px;
  height: 40px;
  overflow: hidden;
  position: relative;
}

.winner-scroll {
  /* Transition is now handled dynamically via inline style */
}

.winner-scroll p {
  margin: 0;
  height: 30px;
  line-height: 30px;
  font-size: 13px;
  color: #666;
}

.highlight-prize {
  color: #ff5e62;
  font-weight: 500;
  margin-left: 4px;
}

/* Ranking */
.ranking-list {
  display: flex;
  flex-direction: column;
}

.ranking-scroll-area {
  max-height: 180px; /* Approximately height of 3 items (40px + 12px gap) * 3 */
  overflow-y: auto;
  padding-right: 5px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* Custom Scrollbar for Ranking List */
.ranking-scroll-area::-webkit-scrollbar {
  width: 4px;
}

.ranking-scroll-area::-webkit-scrollbar-track {
  background: #f1f1f1; 
  border-radius: 4px;
}

.ranking-scroll-area::-webkit-scrollbar-thumb {
  background: #dcdfe6; 
  border-radius: 4px;
}

.ranking-scroll-area::-webkit-scrollbar-thumb:hover {
  background: #c0c4cc; 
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