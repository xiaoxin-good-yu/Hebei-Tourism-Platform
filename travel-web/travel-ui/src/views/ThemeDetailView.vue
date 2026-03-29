<template>
  <div class="common-layout">
    <el-container class="page-container">
      <HeaderBar />
      <el-main class="main-content" v-if="themeData">
        
        <!-- 新增返回按钮 -->
        <div class="back-btn-container" @click="router.push('/')">
          <el-button class="back-home-btn" circle>
            <el-icon><Back /></el-icon>
          </el-button>
          <span class="back-text">返回主页</span>
        </div>

        <!-- 沉浸式 Hero 区域 (支持视频或图片背景) -->
        <div class="theme-hero">
          <div v-if="themeData.heroVideo" class="video-background">
            <video autoplay loop muted playsinline>
              <source :src="themeData.heroVideo" type="video/mp4">
            </video>
          </div>
          <div v-else class="image-background" :style="{ backgroundImage: `url(${themeData.heroImage})` }"></div>
          
          <div class="hero-overlay"></div>
          <div class="hero-content">
            <el-tag effect="dark" round class="theme-tag" :color="themeData.color">{{ themeData.name }}</el-tag>
            <h1 class="hero-title">{{ themeData.title }}</h1>
            <p class="hero-subtitle">{{ themeData.subtitle }}</p>
            <div class="hero-stats">
              <div class="stat-item">
                <span class="stat-num">{{ themeData.stats.spots }}</span>
                <span class="stat-label">代表景点</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-num">{{ themeData.stats.history }}</span>
                <span class="stat-label">历史底蕴</span>
              </div>
            </div>
          </div>
        </div>

        <div class="theme-container">
          <!-- 核心文化引言 -->
          <div class="culture-intro">
            <el-icon class="quote-icon left"><ChatLineSquare /></el-icon>
            <p class="intro-text">{{ themeData.intro }}</p>
            <el-icon class="quote-icon right"><ChatLineSquare /></el-icon>
          </div>

          <!-- 交互式卷轴/时间线 -->
          <div class="section scroll-section" v-if="themeData.timeline && themeData.timeline.length > 0">
            <div class="section-header">
              <h2><el-icon><Timer /></el-icon> {{ themeData.timelineTitle || '历史印记' }}</h2>
              <p class="section-desc">沿着时间的脉络，追寻燕赵大地的岁月回响</p>
            </div>
            
            <el-timeline class="culture-timeline">
              <el-timeline-item
                v-for="(item, index) in themeData.timeline"
                :key="index"
                :timestamp="item.year"
                placement="top"
                :color="themeData.color"
                size="large"
              >
                <el-card class="timeline-card" shadow="hover">
                  <div class="timeline-content">
                    <div class="timeline-text">
                      <h4>{{ item.title }}</h4>
                      <p>{{ item.desc }}</p>
                    </div>
                    <div class="timeline-image" v-if="item.image">
                      <el-image 
                        :src="item.image" 
                        fit="cover" 
                        :preview-src-list="[item.image]" 
                        :initial-index="0"
                        hide-on-click-modal
                        preview-teleported
                      />
                    </div>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>

          <!-- 代表性非遗/技艺/风物展示 (图文+视频) -->
          <div class="section heritage-section">
            <div class="section-header">
              <h2><el-icon><MagicStick /></el-icon> {{ themeData.highlightsTitle || '文化瑰宝' }}</h2>
              <p class="section-desc">感受匠心独运，体验活态传承</p>
            </div>

            <el-row :gutter="30">
              <el-col :xs="24" :md="12" v-for="(highlight, index) in themeData.highlights" :key="index">
                <div class="heritage-card">
                  <div class="heritage-media">
                    <img :src="highlight.image" :alt="highlight.title" />
                    <div class="play-btn" v-if="highlight.videoUrl" @click="openVideo(highlight)">
                      <el-icon><VideoPlay /></el-icon>
                    </div>
                  </div>
                  <div class="heritage-info">
                    <h3>{{ highlight.title }}</h3>
                    <el-tag size="small" effect="plain" class="custom-tag">{{ highlight.tag }}</el-tag>
                    <p class="desc">{{ highlight.desc }}</p>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>

          <!-- 推荐打卡地图/路线 -->
          <div class="section route-section">
            <div class="section-header">
              <h2><el-icon><MapLocation /></el-icon> 推荐探寻路线</h2>
              <p class="section-desc">跟着路线，开启一段深度文化之旅</p>
            </div>
            
            <div class="route-card">
              <div class="route-map-mock">
                <!-- 这里可以用真实的地图组件替代，目前用漂亮的背景图+路线节点模拟 -->
                <div class="map-bg" :style="{ backgroundImage: `url(${themeData.mapImage})` }"></div>
                <div class="route-nodes">
                  <div 
                    v-for="(node, index) in themeData.route" 
                    :key="index" 
                    class="route-node"
                    :style="{ left: node.x + '%', top: node.y + '%' }"
                    @click="showNodeInfo(node)"
                  >
                    <div class="node-marker"></div>
                    <div class="node-label">{{ node.name }}</div>
                  </div>
                  <!-- SVG连线模拟 -->
                  <svg class="route-svg" width="100%" height="100%">
                     <polyline :points="svgPoints" fill="none" :stroke="themeData.color" stroke-width="3" stroke-dasharray="5,5" />
                  </svg>
                </div>
              </div>
              <div class="route-details">
                <h3>{{ themeData.routeName }}</h3>
                <p class="route-intro">{{ themeData.routeDesc }}</p>
                <div class="route-steps">
                  <div class="step-item" v-for="(node, index) in themeData.route" :key="index">
                    <div class="step-num" :style="{ backgroundColor: themeData.color }">{{ Number(index) + 1 }}</div>
                    <div class="step-content">
                      <h4>{{ node.name }}</h4>
                      <p>{{ node.desc }}</p>
                      <el-button type="primary" link size="small" @click="router.push(`/scenic/${node.id}`)" v-if="node.id">
                        查看景点详情 <el-icon><ArrowRight /></el-icon>
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
        </div>
      </el-main>
      
      <!-- 视频播放弹窗 -->
      <el-dialog
        v-model="videoDialogVisible"
        :title="currentVideoTitle"
        width="70%"
        destroy-on-close
        align-center
        class="dark-dialog"
        @close="handleVideoClose"
      >
        <div class="video-container-dialog">
          <video ref="videoPlayerRef" :src="currentVideoUrl" controls autoplay class="dialog-video"></video>
        </div>
      </el-dialog>
      
      <el-empty v-if="!themeData && !loading" description="未找到该主题数据" />
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HeaderBar from '@/components/HeaderBar.vue'
import { ChatLineSquare, Timer, MagicStick, MapLocation, VideoPlay, ArrowRight, Back } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import videoZhengding from '@/assets/video/正定古城.mp4'
import videoQingdongling from '@/assets/video/清东陵.mp4'
import videoSaihanba from '@/assets/video/塞罕坝.mp4'
import videoBaiyangdian from '@/assets/video/白洋淀.mp4'
import videoXibaipo from '@/assets/video/西柏坡纪念馆.mp4'
import videoRanzhuang from '@/assets/video/冉庄地道战.mp4'
import videoWuqiao from '@/assets/video/吴桥杂技.mp4'
import videoDashuhua from '@/assets/video/打树花.mp4'
import imgZhengding from '@/assets/images/zhengding.jpg'
import imgQingdongling from '@/assets/images/qingdongling.jpg'
import imgXibaipo from '@/assets/images/西柏坡纪念馆.jpg'
import imgRanzhuang from '@/assets/images/冉庄地道战.jpg'
import imgDashuhua from '@/assets/images/打树花.jpg'
import imgJianzhi from '@/assets/images/剪纸.jpg'
import imgLangyashan from '@/assets/images/狼牙山五壮士.jpg'

const route = useRoute()
const router = useRouter()

const themeId = ref(route.params.id as string)
const loading = ref(true)
const themeData = ref<any>(null)

const videoDialogVisible = ref(false)
const currentVideoUrl = ref('')
const currentVideoTitle = ref('')
const videoPlayerRef = ref<HTMLVideoElement | null>(null)

const handleVideoClose = () => {
  if (videoPlayerRef.value) {
    videoPlayerRef.value.pause()
  }
}

// 模拟的主题数据 (实际应用中应从后端 API 获取)
const mockThemeData: Record<string, any> = {
  '1': {
    id: '1',
    name: '文化古迹',
    color: '#8B4513',
    title: '探寻历史的足迹，感受千年的沧桑',
    subtitle: '从皇家园林到古城墙，翻开一部活着的中国历史',
    heroImage: imgZhengding,
    stats: { spots: '200+', history: '3000年+' },
    intro: '河北，这片古老的土地，曾是燕赵争霸的舞台，也是大明王朝的后花园。这里有世界文化遗产承德避暑山庄及周围寺庙，有万里长城之首山海关，有“天下第一桥”赵州桥。每一砖每一瓦，都在诉说着不朽的传奇。',
    audioSrc: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3',
    timelineTitle: '千年回眸',
    timeline: [
      { year: '公元605年', title: '赵州桥建成', desc: '李春设计建造，是世界上现存年代最久远、跨度最大、保存最完整的单孔坦弧敞肩石拱桥。', image: 'https://images.unsplash.com/photo-1548661710-7f540c9c56d6?auto=format&fit=crop&q=80&w=400' },
      { year: '1381年', title: '山海关筑城', desc: '明太祖朱元璋下令筑城建关，因其依山襟海，故名山海关，有“天下第一关”之称。', image: 'https://images.unsplash.com/photo-1508804185872-d7badad00f7d?auto=format&fit=crop&q=80&w=400' },
      { year: '1703年', title: '承德避暑山庄始建', desc: '历经清康熙、雍正、乾隆三朝，耗时89年建成，是中国现存占地最大的古代帝王宫苑。', image: 'https://images.unsplash.com/photo-1599839619722-39751411ea63?auto=format&fit=crop&q=80&w=400' }
    ],
    highlightsTitle: '古建营造技艺',
    highlights: [
      { title: '正定古建群', tag: '木作营造', desc: '梁思成誉为“古建艺术宝库”，隆兴寺摩尼殿等建筑代表了宋代建筑的最高成就。', image: imgZhengding, videoUrl: videoZhengding },
      { title: '清东陵/西陵石雕', tag: '石作技艺', desc: '中国现存规模最宏大、体系最完整、布局最得体的帝王陵墓建筑群，石雕工艺精湛绝伦。', image: imgQingdongling, videoUrl: videoQingdongling }
    ],
    mapImage: 'https://images.unsplash.com/photo-1524661135-423995f22d0b?auto=format&fit=crop&q=80&w=800',
    routeName: '皇家文化探秘之旅',
    routeDesc: '这是一条穿越明清两代的皇家路线，体验帝王的夏日行宫与安息之所。',
    route: [
      { name: '承德避暑山庄', desc: '皇家避暑胜地，体验园林之美', x: 70, y: 20, id: '1' },
      { name: '清东陵', desc: '气势恢宏的皇家陵寝群', x: 60, y: 50, id: '2' },
      { name: '山海关', desc: '万里长城入海处', x: 85, y: 40, id: '3' }
    ]
  },
  '2': {
    id: '2',
    name: '自然生态',
    color: '#2E8B57',
    title: '回归大自然，呼吸纯净空气',
    subtitle: '坝上草原的辽阔，太行山的险峻，渤海湾的蔚蓝',
    heroImage: 'https://images.unsplash.com/photo-1469474968028-56623f02e42e?auto=format&fit=crop&q=80&w=1920',
    stats: { spots: '150+', history: '天然氧吧' },
    intro: '河北地貌丰富，集高山、草原、湖泊、海滨于一体。塞罕坝的林海雪原，野三坡的奇山秀水，白洋淀的飞鸟游鱼，构成了华北大地上一幅绚丽的生态画卷。',
    audioSrc: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3',
    timelineTitle: '生态演变',
    timeline: [
      { year: '距今约20亿年', title: '太行山脉形成', desc: '经历了漫长的地质演化，形成了壁立千仞、奇峰林立的太行山貌。', image: 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&q=80&w=400' },
      { year: '1962年', title: '塞罕坝机械林场建立', desc: '一代代林场人艰苦奋斗，将荒原变成了世界上面积最大的高寒人工林。', image: 'https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&q=80&w=400' },
      { year: '2017年', title: '塞罕坝获“地球卫士奖”', desc: '联合国环境规划署将环保最高荣誉授予塞罕坝建设者。', image: 'https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&q=80&w=400' }
    ],
    highlightsTitle: '生态奇观',
    highlights: [
      { title: '塞罕坝国家森林公园', tag: '森林草原', desc: '从茫茫荒原到绿水青山，塞罕坝是人类创造的生态奇迹，被誉为“华北绿宝石”。', image: 'https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&q=80&w=600', videoUrl: videoSaihanba },
      { title: '白洋淀', tag: '湿地水乡', desc: '华北平原最大的淡水湖泊，芦苇荡漾，荷花映日，是候鸟迁徙的重要驿站。', image: 'https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&q=80&w=600', videoUrl: videoBaiyangdian }
    ],
    mapImage: 'https://images.unsplash.com/photo-1475924156734-496f6cac6ec1?auto=format&fit=crop&q=80&w=800',
    routeName: '太行山水画廊自驾线',
    routeDesc: '穿梭于巍巍太行之中，看壁立千仞，赏幽谷清泉。',
    route: [
      { name: '野三坡', desc: '世外桃源，国家5A级景区', x: 30, y: 40, id: '4' },
      { name: '白石山', desc: '奇峰林立，玻璃栈道惊险刺激', x: 25, y: 60, id: '5' },
      { name: '苍岩山', desc: '太行群峰中的绿色明珠', x: 20, y: 80, id: '6' }
    ]
  },
  '3': {
    id: '3',
    name: '红色旅游',
    color: '#D32F2F',
    title: '追忆峥嵘岁月，传承红色基因',
    subtitle: '西柏坡的灯光，狼牙山的壮歌，地道战的神奇',
    heroImage: 'https://images.unsplash.com/photo-1555992336-fb0d29498b13?auto=format&fit=crop&q=80&w=1920',
    stats: { spots: '80+', history: '革命圣地' },
    intro: '新中国从这里走来。西柏坡的电报声指挥了三大战役，冉庄的地道战展现了人民的智慧，狼牙山五壮士谱写了英雄的赞歌。这片红色的土地，孕育了伟大的革命精神。',
    audioSrc: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3',
    timelineTitle: '烽火岁月',
    timeline: [
      { year: '1938年', title: '冉庄地道战', desc: '冀中平原人民抗击日本侵略者的伟大创举，形成了户户相通、村村相连的地下长城。', image: imgRanzhuang },
      { year: '1941年', title: '狼牙山五壮士', desc: '马宝玉等五名八路军战士为掩护主力部队和群众安全转移，英勇跳崖。', image: imgLangyashan },
      { year: '1948年', title: '中共中央移驻西柏坡', desc: '在这里指挥了震惊中外的辽沈、淮海、平津三大战役。', image: imgXibaipo }
    ],
    highlightsTitle: '英雄足迹',
    highlights: [
      { title: '西柏坡纪念馆', tag: '革命圣地', desc: '解放战争后期的中国共产党中央指挥中心，“两个务必”精神的发源地。', image: imgXibaipo, videoUrl: videoXibaipo },
      { title: '冉庄地道战遗址', tag: '抗战奇迹', desc: '中国人民抗击日本侵略者的伟大创举，地下长城蜿蜒曲折。', image: imgRanzhuang, videoUrl: videoRanzhuang }
    ],
    mapImage: 'https://images.unsplash.com/photo-1524661135-423995f22d0b?auto=format&fit=crop&q=80&w=800',
    routeName: '寻访新中国摇篮路线',
    routeDesc: '沿着革命先辈的足迹，重温那段波澜壮阔的历史。',
    route: [
      { name: '冉庄', desc: '体验神奇的地道战', x: 40, y: 50, id: '7' },
      { name: '白洋淀', desc: '雁翎队打鬼子的地方', x: 50, y: 60, id: '8' },
      { name: '西柏坡', desc: '新中国从这里走来', x: 30, y: 70, id: '9' }
    ]
  },
  '4': {
    id: '4',
    name: '民俗风情',
    color: '#E65100',
    title: '体验地道民俗，感受独特魅力',
    subtitle: '蔚县剪纸的精美，吴桥打树花的震撼，武强杂技的神奇',
    heroImage: imgDashuhua,
    stats: { spots: '100+', history: '非遗传承' },
    intro: '河北民俗文化多姿多彩。过年时，蔚县的打树花如星雨洒落；庙会上，武强的杂技令人惊叹；窗棂上，精美的剪纸诉说着人们对美好生活的向往。',
    audioSrc: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3',
    timelineTitle: '传承文脉',
    timeline: [
      { year: '汉代', title: '吴桥杂技起源', desc: '吴桥杂技历史悠久，汉代墓葬壁画中已有杂技表演的描绘。', image: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&q=80&w=400' },
      { year: '明代', title: '蔚县剪纸发展', desc: '明代蔚州（今蔚县）刺绣、剪纸手工业繁荣，逐渐形成独特的艺术风格。', image: imgJianzhi },
      { year: '清末', title: '打树花绝技', desc: '蔚县暖泉镇铁匠发明了打树花，用熔化的铁水泼洒在古城墙上，形成璀璨火花。', image: imgDashuhua }
    ],
    highlightsTitle: '非遗绝活',
    highlights: [
      { title: '吴桥杂技', tag: '世界非遗', desc: '中国杂技之乡，“上至九十九，下至刚会走，吴桥耍杂技，人人有一手”。', image: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&q=80&w=600', videoUrl: videoWuqiao },
      { title: '蔚县打树花', tag: '民俗奇观', desc: '将熔化的铁水泼洒到古城墙上，迸溅出万朵火花，是勇敢与艺术的结合。', image: imgDashuhua, videoUrl: videoDashuhua }
    ],
    mapImage: 'https://images.unsplash.com/photo-1475924156734-496f6cac6ec1?auto=format&fit=crop&q=80&w=800',
    routeName: '燕赵非遗体验之旅',
    routeDesc: '深入民间，亲手体验那些流传百年的手工艺与绝活。',
    route: [
      { name: '蔚县古城', desc: '赏剪纸，看打树花', x: 20, y: 30, id: '10' },
      { name: '武强年画博物馆', desc: '体验传统木版年画印制', x: 60, y: 60, id: '11' },
      { name: '吴桥杂技大世界', desc: '感受震撼的杂技表演', x: 70, y: 80, id: '12' }
    ]
  }
}

// 计算路线 SVG 连线
const svgPoints = computed(() => {
  if (!themeData.value || !themeData.value.route) return ''
  return themeData.value.route.map((n: any) => `${n.x}%,${n.y}%`).join(' ')
})

const fetchThemeData = () => {
  loading.value = true
  // 模拟 API 请求延迟
  setTimeout(() => {
    const data = mockThemeData[themeId.value]
    if (data) {
      themeData.value = data
    } else {
      ElMessage.error('主题不存在')
      router.push('/')
    }
    loading.value = false
  }, 500)
}

const openVideo = (highlight: any) => {
  currentVideoUrl.value = highlight.videoUrl
  currentVideoTitle.value = highlight.title
  videoDialogVisible.value = true
}

const showNodeInfo = (node: any) => {
  ElMessage.success(`您点击了节点：${node.name}`)
}

onMounted(() => {
  fetchThemeData()
  // 滚动到顶部
  window.scrollTo(0, 0)
})

</script>

<style scoped>
/* 终极防右侧抽屉拦截方案：将整个页面脱离普通文档流，盖在所有元素之上 */
.common-layout {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100vw;
  height: 100vh;
  z-index: 2147483647; /* 使用最大可能 z-index */
  background-color: #f5f7fa;
  overflow-y: auto;
  overflow-x: hidden;
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.page-container {
  width: 100%;
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.main-content {
  padding: 0;
  position: relative;
  flex: 1;
}

/* 返回主页按钮 */
.back-btn-container {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10000; /* 提高层级防止被遮挡 */
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(0, 0, 0, 0.4);
  padding: 6px 16px 6px 6px;
  border-radius: 30px;
  backdrop-filter: blur(4px);
  cursor: pointer;
  transition: all 0.3s ease;
}

.back-btn-container:hover {
  background: rgba(0, 0, 0, 0.6);
  transform: translateX(-2px);
}

.back-home-btn {
  background: transparent !important;
  border: none !important;
  color: white !important;
  font-size: 18px !important;
  width: 32px !important;
  height: 32px !important;
}

.back-text {
  color: white;
  font-size: 14px;
  font-weight: 500;
}

/* Hero Section */
.theme-hero {
  position: relative;
  height: 60vh;
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.video-background, .image-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.image-background {
  background-size: cover;
  background-position: center;
  background-attachment: fixed; /* 视差效果 */
}

.video-background video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom, rgba(0,0,0,0.3), rgba(0,0,0,0.7));
  z-index: 1;
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  color: white;
  padding: 0 20px;
  max-width: 800px;
}

.theme-tag {
  font-size: 16px;
  padding: 8px 24px;
  border: none;
  margin-bottom: 20px;
  letter-spacing: 2px;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 16px;
  text-shadow: 0 4px 12px rgba(0,0,0,0.5);
  letter-spacing: 2px;
}

.hero-subtitle {
  font-size: 22px;
  opacity: 0.9;
  margin-bottom: 40px;
  font-weight: 300;
}

.hero-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 30px;
  background: rgba(255,255,255,0.1);
  backdrop-filter: blur(10px);
  padding: 15px 40px;
  border-radius: 30px;
  border: 1px solid rgba(255,255,255,0.2);
}

.stat-item {
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-size: 24px;
  font-weight: bold;
}

.stat-label {
  font-size: 12px;
  opacity: 0.8;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: rgba(255,255,255,0.3);
}

/* Content Container */
.theme-container {
  max-width: 1000px;
  margin: -50px auto 0;
  position: relative;
  z-index: 10;
  background: white;
  border-radius: 16px 16px 0 0;
  padding: 50px 40px;
  box-shadow: 0 -10px 30px rgba(0,0,0,0.1);
}

.section {
  margin-bottom: 80px;
}

.section-header {
  margin-bottom: 40px;
  text-align: center;
}

.section-header h2 {
  font-size: 32px;
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 10px;
}

.section-desc {
  color: #666;
  font-size: 16px;
}

/* Intro */
.culture-intro {
  position: relative;
  padding: 40px;
  background: #f9f9f9;
  border-radius: 12px;
  margin-bottom: 60px;
  text-align: center;
}

.intro-text {
  font-size: 18px;
  line-height: 1.8;
  color: #444;
  font-style: italic;
  position: relative;
  z-index: 2;
}

.quote-icon {
  position: absolute;
  font-size: 40px;
  color: #ebebeb;
  z-index: 1;
}

.quote-icon.left {
  top: 20px;
  left: 20px;
}

.quote-icon.right {
  bottom: 20px;
  right: 20px;
  transform: rotate(180deg);
}

/* Timeline */
.timeline-card {
  border: none;
  background: #fdfdfd;
}

.timeline-content {
  display: flex;
  gap: 20px;
}

.timeline-text {
  flex: 1;
}

.timeline-text h4 {
  font-size: 20px;
  margin-bottom: 10px;
  color: #333;
}

.timeline-text p {
  color: #666;
  line-height: 1.6;
}

/* 修复图片预览在 full-screen 模式下层级被遮挡的问题 */
:deep(.el-image-viewer__wrapper) {
  z-index: 2147483647 !important;
}

.timeline-image {
  width: 150px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.timeline-image .el-image {
  width: 100%;
  height: 100%;
}

/* Heritage Cards */
.heritage-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 5px 20px rgba(0,0,0,0.05);
  margin-bottom: 30px;
  transition: transform 0.3s;
}

.heritage-card:hover {
  transform: translateY(-5px);
}

.heritage-media {
  position: relative;
  height: 200px;
}

.heritage-media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.play-btn {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 48px;
  color: white;
  opacity: 0.8;
  cursor: pointer;
  transition: all 0.3s;
  background: rgba(0,0,0,0.3);
  border-radius: 50%;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.play-btn:hover {
  opacity: 1;
  transform: translate(-50%, -50%) scale(1.1);
  background: rgba(0,0,0,0.5);
}

.heritage-info {
  padding: 20px;
}

.heritage-info h3 {
  font-size: 20px;
  margin-bottom: 10px;
}

.custom-tag {
  margin-bottom: 15px;
}

.heritage-info .desc {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Route Section */
.route-card {
  display: flex;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 5px 30px rgba(0,0,0,0.08);
}

.route-map-mock {
  flex: 1;
  position: relative;
  min-height: 400px;
}

.map-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  filter: sepia(0.3) brightness(0.9); /* 制造复古地图感 */
}

.route-svg {
  position: absolute;
  top: 0;
  left: 0;
  pointer-events: none;
}

.route-node {
  position: absolute;
  transform: translate(-50%, -50%);
  cursor: pointer;
  z-index: 2;
  text-align: center;
}

.node-marker {
  width: 20px;
  height: 20px;
  background: white;
  border: 4px solid #f56c6c;
  border-radius: 50%;
  box-shadow: 0 0 10px rgba(0,0,0,0.3);
  margin: 0 auto 5px;
  transition: transform 0.2s;
}

.route-node:hover .node-marker {
  transform: scale(1.3);
}

.node-label {
  background: rgba(0,0,0,0.7);
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
}

.route-details {
  width: 350px;
  padding: 30px;
  background: #fafafa;
  border-left: 1px solid #eee;
}

.route-details h3 {
  font-size: 22px;
  margin-bottom: 10px;
  color: #333;
}

.route-intro {
  color: #666;
  font-size: 14px;
  margin-bottom: 30px;
  line-height: 1.6;
}

.route-steps {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.step-item {
  display: flex;
  gap: 15px;
}

.step-num {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
  flex-shrink: 0;
}

.step-content h4 {
  font-size: 16px;
  margin-bottom: 5px;
}

.step-content p {
  font-size: 13px;
  color: #888;
  margin-bottom: 8px;
}

/* Video Dialog */
.dark-dialog {
  background: #141414;
}
.video-container-dialog {
  width: 100%;
  background: black;
}
.dialog-video {
  width: 100%;
  max-height: 70vh;
  outline: none;
}

@media (max-width: 768px) {
  .hero-title { font-size: 32px; }
  .theme-container { padding: 30px 20px; margin-top: -30px; }
  .route-card { flex-direction: column; }
  .route-details { width: auto; border-left: none; border-top: 1px solid #eee; }
  .timeline-content { flex-direction: column; }
  .timeline-image { width: 100%; height: 150px; }
}
</style>
