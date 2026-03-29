<template>
  <div class="ai-assistant-container" :class="{ open: isOpen }">
      <!-- 删除 transition 和 v-if 控制外层 DOM，因为这里可能引起渲染层级冲突 -->
      <div class="chat-window" v-if="isOpen">
        <div class="chat-header">
          <div class="header-info">
            <el-avatar :size="32" :src="aiAvatar" class="header-avatar" />
            <span class="header-title">河北旅游AI助手</span>
          </div>
          <div class="header-controls">
            <div class="control-btn-wrapper" @click="toggleChat" title="收起助手">
              <el-icon class="control-btn"><Minus /></el-icon>
            </div>
          </div>
        </div>
        
        <div class="chat-body" ref="chatBody">
          <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
            <div class="avatar" v-if="msg.role === 'ai'">
              <el-avatar :size="32" :src="aiAvatar" />
            </div>
            <div class="content-wrapper">
              <div class="content">
                <div v-if="msg.type === 'text'" v-html="formatText(msg.content)"></div>
                <div v-else-if="msg.type === 'image'">
                  <img :src="msg.content" class="msg-image" />
                </div>
              </div>
              <span class="timestamp" v-if="msg.time">{{ msg.time }}</span>
            </div>
            <div class="avatar" v-if="msg.role === 'user'">
              <el-avatar :size="32" :src="userAvatar" />
            </div>
          </div>
          <div v-if="loading" class="message ai">
             <div class="avatar"><el-avatar :size="32" :src="aiAvatar" /></div>
             <div class="content typing-indicator">
               <span></span><span></span><span></span>
             </div>
          </div>
        </div>

        <div class="chat-footer">
          <!-- 图片预览区域 -->
          <div v-if="pendingImage" class="pending-image-preview">
            <img :src="pendingImageUrl" class="preview-img" />
            <el-icon class="remove-img-btn" @click="removePendingImage"><Close /></el-icon>
          </div>

          <div class="tools-bar">
            <el-upload
              class="tool-item"
              action="#"
              :show-file-list="false"
              :auto-upload="false"
              :on-change="handleImageSelect"
              accept="image/*"
            >
              <el-icon title="上传图片"><Picture /></el-icon>
            </el-upload>
            <div class="tool-item" :class="{ active: isListening }" @click="toggleSpeech">
              <el-icon title="语音输入"><Microphone /></el-icon>
            </div>
          </div>
          <div class="input-area">
            <textarea
              v-model="inputMessage"
              placeholder="输入您的问题..."
              @keydown.enter.prevent="sendMessage"
              class="custom-textarea"
            ></textarea>
            <button class="send-btn" @click="sendMessage" :disabled="loading || (!inputMessage.trim() && !pendingImage)">
              <el-icon><Position /></el-icon>
            </button>
          </div>
        </div>
      </div>

    <!-- Floating Button (Mascot) -->
    <div class="ai-float-btn" @click="toggleChat" :class="{ 'is-hidden': isOpen || isHidden }">
      <div class="mascot-wrapper">
        <div class="mascot-avatar">
          <img src="https://cdn-icons-png.flaticon.com/512/4712/4712109.png" alt="AI Mascot" class="mascot-img" />
        </div>
        <!-- 简单的表情变化，通过 CSS 实现 -->
        <div class="expression"></div>
        <div class="pulse-ring"></div>
      </div>
      <div class="tooltip">嗨！我是小游，有问题找我！</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted, computed, watch, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { Close, Picture, Microphone, Position, Minus } from '@element-plus/icons-vue'
import { chat, imageRecognition } from '@/api/ai'
import { ElMessage } from 'element-plus'
import defaultAvatar from '@/assets/images/login.jpg'

const route = useRoute()
const isOpen = ref(false)

// 使用 computed 属性来控制是否隐藏悬浮按钮，在 theme-detail 页面自动隐藏它
const isHidden = computed(() => {
  return route.path.startsWith('/theme/')
})

// 监听路由变化，如果在隐藏页面，则自动关闭窗口，并彻底重置 body 样式
watch(() => route.path, (newPath) => {
  if (newPath.startsWith('/theme/')) {
    isOpen.value = false
    document.body.style.overflow = ''
    document.body.classList.remove('el-popup-parent--hidden')
  }
})

// 组件销毁时清理可能残留的样式
onUnmounted(() => {
  document.body.style.overflow = ''
  document.body.classList.remove('el-popup-parent--hidden')
})
const messages = ref<any[]>([
  { 
    role: 'ai', 
    type: 'text', 
    content: '您好！我是您的河北旅游AI助手，有什么可以帮您？我可以为您推荐景点、酒店，或者帮您识别图片中的风景。',
    time: getCurrentTime()
  }
])
const inputMessage = ref('')
const loading = ref(false)
const chatBody = ref<HTMLElement | null>(null)
const userAvatar = defaultAvatar
const aiAvatar = 'https://cdn-icons-png.flaticon.com/512/4712/4712035.png'
const isListening = ref(false)

// 新增：用于存储待发送的图片
const pendingImage = ref<File | null>(null)
const pendingImageUrl = ref('')

const generateId = () => {
  return 'xxxx-xxxx-xxxx'.replace(/[x]/g, (c) => {
    const r = Math.random() * 16 | 0
    return r.toString(16)
  })
}
const conversationId = ref(generateId())

// Speech Recognition setup
let recognition: any = null

onMounted(() => {
  if ('webkitSpeechRecognition' in window) {
    // @ts-ignore
    recognition = new window.webkitSpeechRecognition()
    recognition.continuous = false
    recognition.lang = 'zh-CN'
    recognition.onresult = (event: any) => {
      const transcript = event.results[0][0].transcript
      inputMessage.value += transcript
      isListening.value = false
    }
    recognition.onerror = () => {
      isListening.value = false
      ElMessage.error('语音识别失败')
    }
    recognition.onend = () => {
      isListening.value = false
    }
  }
})

function getCurrentTime() {
  const now = new Date();
  return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`;
}

const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    messages.value = [
      { 
        role: 'ai', 
        type: 'text', 
        content: '您好！我是您的河北旅游AI助手，有什么可以帮您？我可以为您推荐景点、酒店，或者帮您识别图片中的风景。',
        time: getCurrentTime()
      }
    ]
    inputMessage.value = ''
    removePendingImage()
    
    scrollToBottom()
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatBody.value) {
      chatBody.value.scrollTop = chatBody.value.scrollHeight
    }
  })
}

const sendMessage = async () => {
  if ((!inputMessage.value.trim() && !pendingImage.value) || loading.value) return
  
  const msg = inputMessage.value
  const imageToSend = pendingImage.value
  const imageUrlToSend = pendingImageUrl.value

  // 渲染用户消息
  if (imageToSend) {
    messages.value.push({ role: 'user', type: 'image', content: imageUrlToSend, time: getCurrentTime() })
    if (msg.trim()) {
      messages.value.push({ role: 'user', type: 'text', content: msg, time: getCurrentTime() })
    }
  } else {
    messages.value.push({ role: 'user', type: 'text', content: msg, time: getCurrentTime() })
  }

  // 清空输入状态
  inputMessage.value = ''
  removePendingImage()
  
  loading.value = true
  scrollToBottom()

  try {
    let res;
    if (imageToSend) {
      // 发送多模态请求 (图片 + 文本)
      res = await imageRecognition(imageToSend, msg)
    } else {
      // 发送普通文本请求 (保留原来的 AI对话接口)
      res = await chat(msg, conversationId.value)
    }

    if (res.code === 200) {
      messages.value.push({ role: 'ai', type: 'text', content: res.data, time: getCurrentTime() })
    } else {
      messages.value.push({ role: 'ai', type: 'text', content: '抱歉，我遇到了一些问题。', time: getCurrentTime() })
    }
  } catch (e) {
    messages.value.push({ role: 'ai', type: 'text', content: '网络连接失败，请稍后再试。', time: getCurrentTime() })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const handleImageSelect = (file: any) => {
  const rawFile = file.raw
  if (!rawFile) return

  const reader = new FileReader()
  reader.onload = (e) => {
    pendingImage.value = rawFile
    pendingImageUrl.value = e.target?.result as string
    // 不再直接发送，等待用户点击发送按钮
  }
  reader.readAsDataURL(rawFile)
}

const removePendingImage = () => {
  pendingImage.value = null
  pendingImageUrl.value = ''
}

const toggleSpeech = () => {
  if (!recognition) {
    ElMessage.warning('您的浏览器不支持语音识别')
    return
  }
  if (isListening.value) {
    recognition.stop()
    isListening.value = false
  } else {
    isListening.value = true
    recognition.start()
  }
}

const formatText = (text: string) => {
  if (!text) return ''
  // 简单的 Markdown 格式化，支持加粗和换行
  let formatted = text.replace(/\n/g, '<br>')
  formatted = formatted.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
  return formatted
}
</script>

<style scoped>
.ai-assistant-container {
  position: fixed;
  bottom: 60px;
  right: 20px;
  z-index: 9999;
}

/* Floating Button Styles */
.ai-float-btn {
  position: relative;
  cursor: pointer;
  z-index: 10000;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.ai-float-btn.is-hidden {
  display: none !important;
}

.ai-float-btn:hover {
  transform: scale(1.1) rotate(-5deg);
}

.mascot-wrapper {
  width: 70px;
  height: 70px;
  position: relative;
}

.mascot-avatar {
  width: 100%;
  height: 100%;
  position: relative;
  background: #fff;
  border-radius: 50%;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.4);
  border: 3px solid #fff;
  overflow: hidden;
}

.mascot-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.ai-float-btn:hover .mascot-img {
  transform: scale(1.1);
}

.expression {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  pointer-events: none;
  background: rgba(255, 255, 255, 0);
  transition: all 0.3s;
}

.ai-float-btn:hover .expression {
  box-shadow: inset 0 0 20px rgba(64, 158, 255, 0.3); /* 简单的光晕效果增加互动感 */
}

.pulse-ring {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 2px solid #409EFF;
  animation: pulse-ring 2s infinite;
  box-sizing: border-box;
}

.tooltip {
  position: absolute;
  right: 75px;
  top: 50%;
  transform: translateY(-50%);
  background: #333;
  color: #fff;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s;
}

.tooltip::after {
  content: '';
  position: absolute;
  right: -4px;
  top: 50%;
  transform: translateY(-50%);
  border-left: 4px solid #333;
  border-top: 4px solid transparent;
  border-bottom: 4px solid transparent;
}

.ai-float-btn:hover .tooltip {
  opacity: 1;
  visibility: visible;
  right: 80px;
}

/* Chat Window Styles */
.chat-window {
  width: 380px;
  height: 600px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: absolute;
  bottom: 80px;
  right: 0;
  transform-origin: bottom right;
}

.chat-header {
  height: 64px;
  background: linear-gradient(135deg, #409EFF, #66b1ff);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-title {
  font-weight: 600;
  font-size: 16px;
}

.header-controls {
  display: flex;
  align-items: center;
}

.control-btn-wrapper {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.control-btn-wrapper:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: rotate(90deg) scale(1.1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.control-btn-wrapper:active {
  transform: rotate(90deg) scale(0.95);
}

.control-btn {
  font-size: 16px;
  color: white;
  font-weight: bold;
}

.chat-body {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  max-width: 85%;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.avatar {
  flex-shrink: 0;
  margin-top: 2px;
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.content {
  background: #fff;
  padding: 12px 16px;
  border-radius: 12px;
  border-top-left-radius: 2px;
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  word-wrap: break-word;
}

.message.user .content {
  background: #409EFF;
  color: #fff;
  border-radius: 12px;
  border-top-right-radius: 2px;
}

.timestamp {
  font-size: 11px;
  color: #999;
  align-self: flex-start;
}

.message.user .timestamp {
  align-self: flex-end;
}

.msg-image {
  max-width: 200px;
  border-radius: 8px;
  cursor: pointer;
}

/* Typing Indicator */
.typing-indicator {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 12px 16px !important;
  width: fit-content;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  background: #ccc;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.typing-indicator span:nth-child(1) { animation-delay: -0.32s; }
.typing-indicator span:nth-child(2) { animation-delay: -0.16s; }

/* Footer */
.chat-footer {
  padding: 16px;
  background: #fff;
  border-top: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
}

.pending-image-preview {
  position: relative;
  width: 80px;
  height: 80px;
  margin-bottom: 12px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  border: 1px solid #ebeef5;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-img-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  border-radius: 50%;
  padding: 2px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.remove-img-btn:hover {
  background: rgba(245, 108, 108, 0.8);
}

.tools-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  padding: 0 4px;
}

.tool-item {
  color: #909399;
  cursor: pointer;
  font-size: 20px;
  transition: color 0.2s;
  display: flex;
  align-items: center;
}

.tool-item:hover, .tool-item.active {
  color: #409EFF;
}

.input-area {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  background: #f5f7fa;
  padding: 10px;
  border-radius: 24px;
  border: 1px solid transparent;
  transition: border-color 0.2s;
}

.input-area:focus-within {
  border-color: #409EFF;
  background: #fff;
}

.custom-textarea {
  flex: 1;
  background: transparent;
  border: none;
  resize: none;
  height: 24px;
  max-height: 100px;
  padding: 2px 4px;
  font-size: 14px;
  outline: none;
  font-family: inherit;
  color: #333;
}

.send-btn {
  background: #409EFF;
  color: white;
  border: none;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  background: #66b1ff;
}

.send-btn:disabled {
  background: #c0c4cc;
  cursor: not-allowed;
}

/* Animations */
@keyframes pulse-ring {
  0% { transform: scale(0.8); opacity: 0.5; }
  100% { transform: scale(1.3); opacity: 0; }
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}
</style>
