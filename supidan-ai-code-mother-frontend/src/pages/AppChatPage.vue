<template>
  <div class="app-chat-page">
    <!-- 顶部栏 -->
    <header class="chat-header">
      <div class="chat-header__left">
        <RouterLink to="/" class="back-btn">
          <LeftOutlined />
          <span>Exit</span>
        </RouterLink>
        <div class="app-info">
          <span class="app-name">{{ appInfo?.appName || 'Loading...' }}</span>
          <span class="app-status" :class="{ active: !aiTyping }">
            <span class="status-dot"></span>
            {{ aiTyping ? 'Generating' : 'Ready' }}
          </span>
        </div>
      </div>
      <div class="chat-header__right">
        <a-button class="detail-btn" @click="showAppDetailModal = true">
          <template #icon>
            <InfoCircleOutlined />
          </template>
          应用详情
        </a-button>
        <a-button class="deploy-btn" @click="doDeploy" :loading="deploying">
          <template #icon>
            <CloudUploadOutlined />
          </template>
          Deploy
        </a-button>
      </div>
    </header>

    <!-- 核心内容区域 -->
    <div class="chat-content">
      <!-- 左侧对话区域 -->
      <div class="chat-left">
        <div class="messages-container">
          <div class="messages-wrapper" ref="messageListRef">
            <!-- 消息列表 -->
            <div
              v-for="(msg, index) in messages"
              :key="index"
              :class="['message', msg.role]"
            >
              <div class="message-avatar">
                <UserOutlined v-if="msg.role === 'user'" />
                <RobotOutlined v-else />
              </div>
              <div class="message-bubble">
                <div class="message-content" :class="{ 'ai-message': msg.role === 'ai' }">
                  <div v-if="msg.role === 'ai'" class="markdown-content" v-html="renderMarkdown(msg.content)"></div>
                  <pre v-else class="message-text">{{ msg.content }}</pre>
                </div>
                <span class="message-time">{{ msg.time }}</span>
              </div>
            </div>

          </div>
        </div>

        <!-- 输入区域 -->
        <div class="input-container">
          <a-tooltip :title="!isOwner ? '无法在别人的作品下对话哦~' : ''">
            <div class="input-wrapper" :class="{ 'not-owner': !isOwner }">
              <a-textarea
                v-model:value="userInput"
                placeholder="请描述你想生成的网站，越详细效果越好哦"
                :auto-size="{ minRows: 1, maxRows: 4 }"
                :disabled="aiTyping || !isOwner"
                @pressEnter="handleEnter"
                class="chat-input"
              />
              <a-button
                type="primary"
                class="send-btn"
                @click="sendMessage"
                :disabled="aiTyping || !userInput.trim() || !isOwner"
              >
                <template #icon>
                  <SendOutlined />
                </template>
              </a-button>
            </div>
          </a-tooltip>
          <p class="input-hint">{{ isOwner ? 'Enter 发送，Shift+Enter 换行' : '无法在别人的作品下对话' }}</p>
        </div>
      </div>

      <!-- 右侧预览区域 -->
      <div class="chat-right">
        <div class="preview-header">
          <div class="preview-title">
            <MonitorOutlined />
            <span>Live Preview</span>
          </div>
          <div class="preview-actions">
            <a-button size="small" @click="refreshPreview" :disabled="!showPreview">
              <ReloadOutlined />
            </a-button>
            <a-button size="small" :href="previewUrl" target="_blank" v-if="showPreview">
              <FullscreenOutlined />
            </a-button>
          </div>
        </div>
        <div class="preview-content">
          <div v-if="showPreview" class="preview-frame-wrapper">
            <iframe
              :src="previewUrl"
              frameborder="0"
              class="preview-iframe"
            ></iframe>
          </div>
          <div v-else class="preview-placeholder">
            <div class="placeholder-icon">
              <InboxOutlined />
            </div>
            <h3>Preview Area</h3>
            <p>Your generated website will appear here after AI completes the code generation.</p>
            <div class="placeholder-animation">
              <div class="code-line"></div>
              <div class="code-line"></div>
              <div class="code-line code-line--short"></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 部署结果弹窗 -->
    <a-modal
      v-model:open="deployModalVisible"
      title="Deployment"
      :footer="null"
      centered
      class="deploy-modal"
    >
      <div class="deploy-content">
        <div v-if="deploying" class="deploy-loading">
          <LoadingOutlined class="deploy-spinner" />
          <p>Deploying your application...</p>
        </div>
        <div v-else-if="deployUrl" class="deploy-success">
          <CheckCircleOutlined class="success-icon" />
          <p>Deployment Successful!</p>
          <a :href="deployUrl" target="_blank" class="deploy-url">
            <LinkOutlined /> {{ deployUrl }}
          </a>
        </div>
        <div v-else-if="deployError" class="deploy-error">
          <CloseCircleOutlined class="error-icon" />
          <p>{{ deployError }}</p>
        </div>
      </div>
    </a-modal>

    <!-- 应用详情弹窗 -->
    <AppDetailModal
      :app="appInfo"
      :can-operate="canOperate"
      v-model:open="showAppDetailModal"
      @deleted="onAppDeleted"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { message } from 'ant-design-vue'
import { userLoginUserStore } from '@/stores/loginUser'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github-dark.css'
import {
  LeftOutlined,
  UserOutlined,
  RobotOutlined,
  SendOutlined,
  ReloadOutlined,
  FullscreenOutlined,
  MonitorOutlined,
  InboxOutlined,
  CloudUploadOutlined,
  LoadingOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  LinkOutlined,
  InfoCircleOutlined,
} from '@ant-design/icons-vue'
import { getAppVoById, deployApp } from '@/api/yingyongguanli'
import AppDetailModal from '@/components/AppDetailModal.vue'

// 配置 marked 选项
marked.setOptions({
  breaks: true,
  gfm: true,
})

// 自定义渲染器支持代码高亮
const renderer = new marked.Renderer()
renderer.code = ({ text, lang }: { text: string; lang?: string }) => {
  const language = lang && hljs.getLanguage(lang) ? lang : 'plaintext'
  const highlighted = hljs.highlight(text, { language }).value
  return `<pre><code class="hljs language-${language}">${highlighted}</code></pre>`
}
marked.use({ renderer })

// 渲染 Markdown
const renderMarkdown = (content: string): string => {
  try {
    return marked.parse(content) as string
  } catch {
    return content
  }
}

interface Message {
  role: 'user' | 'ai'
  content: string
  time: string
}

const route = useRoute()
const router = useRouter()
const appId = computed(() => route.params.appId as string)

// 是否只查看模式（不自动发送消息）
const isViewMode = computed(() => route.query.view === '1')

// 应用信息
const appInfo = ref<API.AppVO | null>(null)

// 当前登录用户
const loginUserStore = userLoginUserStore()
const loginUser = computed(() => loginUserStore.loginUser)

// 是否是应用所有者
const isOwner = computed(() => {
  if (!appInfo.value || !loginUser.value?.id) return false
  return appInfo.value.userId === loginUser.value.id
})

// 是否可以操作（所有者或管理员）
const canOperate = computed(() => isOwner.value || loginUser.value?.userRole === 'admin')

// 消息列表
const messages = ref<Message[]>([])
const userInput = ref('')
const aiTyping = ref(false)
const messageListRef = ref<HTMLElement | null>(null)

// 预览相关
const showPreview = ref(false)
const previewUrl = computed(() => {
  if (!appInfo.value) return ''
  const { codeGenType, id } = appInfo.value
  const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8123/api'
  // 从 API URL 派生静态资源 URL
  const baseUrl = apiBaseUrl.replace('/api', '')
  return `${baseUrl}/static/${codeGenType}_${id}/`
})

// 部署相关
const deploying = ref(false)
const deployModalVisible = ref(false)
const deployUrl = ref('')
const deployError = ref('')

// 应用详情弹窗
const showAppDetailModal = ref(false)

// 应用删除后的回调
const onAppDeleted = () => {
  router.push('/')
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

// 格式化时间
const formatTime = () => dayjs().format('HH:mm')

// 加载应用信息
const loadAppInfo = async () => {
  console.log('loadAppInfo called, appId:', appId.value, 'route.params:', route.params)
  if (!appId.value) {
    message.error('无效的应用ID')
    router.push('/')
    return
  }
  try {
    // 使用字符串传给后端，避免 JavaScript 数字精度丢失
    const res = await getAppVoById({ id: appId.value as any })
    console.log('getAppVoById response:', res.data)
    if (res.data.code === 0 && res.data.data) {
      appInfo.value = res.data.data
    } else {
      message.error(res.data.message || 'Failed to load app')
      router.push('/')
    }
  } catch (e) {
    console.error('loadAppInfo error:', e)
    // 错误消息已由 request.ts 拦截器展示
    router.push('/')
  }
}

// 发送消息
const sendMessage = async () => {
  const text = userInput.value.trim()
  if (!text || aiTyping.value) return

  // 添加用户消息
  messages.value.push({ role: 'user', content: text, time: formatTime() })
  userInput.value = ''
  scrollToBottom()

  // 创建空的 AI 消息用于流式显示
  const aiMessageIndex = messages.value.length
  messages.value.push({ role: 'ai', content: '', time: formatTime() })

  // 开始 AI 回复
  aiTyping.value = true
  let streamCompleted = false

  try {
    const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8123'
    const response = await fetch(
      `${baseUrl}/app/chat/get/code?appId=${encodeURIComponent(appId.value)}&message=${encodeURIComponent(text)}`,
      {
        method: 'GET',
        headers: { 'Accept': 'text/event-stream' },
        credentials: 'include',
      }
    )

    console.log('Response status:', response.status)

    // 如果响应状态不是 200，检查错误信息
    if (!response.ok) {
      let errorMsg = '生成失败'
      try {
        const errorData = await response.json()
        errorMsg = errorData.message || errorMsg
      } catch {}
      message.error(errorMsg)
      aiTyping.value = false
      return
    }

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()

    if (reader) {
      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        const chunk = decoder.decode(value)
        console.log('Received chunk:', chunk)

        const lines = chunk.split('\n')
        for (const line of lines) {
          const trimmedLine = line.trim()
          if (!trimmedLine) continue

          // 处理 event: 类型行
          if (trimmedLine.startsWith('event:')) {
            const eventType = trimmedLine.slice(6).trim()
            console.log('Event type:', eventType)
            if (eventType === 'done') {
              streamCompleted = true
              // 延迟更新预览，确保后端已完成处理
              setTimeout(() => {
                showPreview.value = true
                loadAppInfo()
              }, 1000)
            }
            continue
          }

          // 处理 data: 行 - 提取 JSON 内容
          if (trimmedLine.startsWith('data:')) {
            let jsonStr = trimmedLine.slice(5).trim()
            console.log('Data JSON:', jsonStr)
            try {
              const parsed = JSON.parse(jsonStr)
              console.log('Parsed:', parsed)
              if (parsed.d) {
                // 替换数组中的元素以触发 Vue 响应式更新
                messages.value[aiMessageIndex] = {
                  ...messages.value[aiMessageIndex],
                  content: messages.value[aiMessageIndex].content + parsed.d
                }
                console.log('aiMessage.content now:', messages.value[aiMessageIndex].content.length, 'chars')
                scrollToBottom()
              }
            } catch (e) {
              console.error('JSON parse error:', e)
            }
            continue
          }

          // 处理没有 data: 前缀的 JSON 行
          if (trimmedLine.startsWith('{')) {
            console.log('Raw JSON:', trimmedLine)
            try {
              const parsed = JSON.parse(trimmedLine)
              if (parsed.d) {
                // 替换数组中的元素以触发 Vue 响应式更新
                messages.value[aiMessageIndex] = {
                  ...messages.value[aiMessageIndex],
                  content: messages.value[aiMessageIndex].content + parsed.d
                }
                scrollToBottom()
              }
            } catch (e) {
              console.error('Raw JSON parse error:', e)
            }
          }
        }
      }

      console.log('Stream finished, streamCompleted:', streamCompleted)
      // 如果没有收到 done 事件，流结束时也更新预览
      if (!streamCompleted) {
        setTimeout(() => {
          showPreview.value = true
          loadAppInfo()
        }, 1000)
      }
    }
  } catch (error) {
    message.error('Failed to send message')
    console.error(error)
  } finally {
    aiTyping.value = false
    scrollToBottom()
  }
}

// 处理 Enter 键
const handleEnter = (e: KeyboardEvent) => {
  if (!e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

// 部署应用
const doDeploy = async () => {
  deploying.value = true
  deployModalVisible.value = true
  deployUrl.value = ''
  deployError.value = ''

  try {
    const res = await deployApp({ appId: appId.value as any })
    if (res.data.code === 0) {
      deployUrl.value = res.data.data || ''
      if (!deployUrl.value) {
        deployError.value = 'Empty deployment URL returned'
      }
    } else {
      deployError.value = res.data.message || 'Deployment failed'
    }
  } catch {
    deployError.value = 'Request failed'
  } finally {
    deploying.value = false
  }
}

// 刷新预览
const refreshPreview = () => {
  showPreview.value = false
  setTimeout(() => { showPreview.value = true }, 100)
}

// 自动发送初始消息
const sendInitialMessage = async () => {
  if (appInfo.value?.initPrompt) {
    userInput.value = appInfo.value.initPrompt
    await sendMessage()
  }
}

onMounted(async () => {
  await loadAppInfo()
  // 只有非查看模式且有初始提示词时才自动发送
  if (!isViewMode.value && appInfo.value?.initPrompt) {
    userInput.value = appInfo.value.initPrompt
    await sendMessage()
  }
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap');

.app-chat-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: linear-gradient(135deg, #0f0f14 0%, #1a1a24 50%, #0f0f14 100%);
  --font-sans: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
  --font-mono: 'JetBrains Mono', monospace;
  --color-bg: #0f0f14;
  --color-surface: rgba(255, 255, 255, 0.04);
  --color-surface-hover: rgba(255, 255, 255, 0.08);
  --color-border: rgba(255, 255, 255, 0.08);
  --color-border-hover: rgba(255, 255, 255, 0.15);
  --color-text: #f0f0f5;
  --color-text-secondary: #a0a0b0;
  --color-text-muted: #606070;
  --color-accent: #22c55e;
  --color-accent-hover: #16a34a;
  --color-accent-glow: rgba(34, 197, 94, 0.25);
  --color-ai: #8b5cf6;
  --color-ai-glow: rgba(139, 92, 246, 0.2);
  --color-user: #3b82f6;
  --color-user-glow: rgba(59, 130, 246, 0.2);
  position: relative;
  overflow: hidden;
}

/* 顶部栏 */
.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: rgba(15, 15, 20, 0.85);
  border-bottom: 1px solid var(--color-border);
  backdrop-filter: blur(20px);
  z-index: 100;
  flex-shrink: 0;
}

.chat-header__left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.chat-header__right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  color: var(--color-text-secondary);
  font-family: var(--font-sans);
  font-size: 13px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.25s ease;
}

.back-btn:hover {
  background: var(--color-surface-hover);
  border-color: var(--color-border-hover);
  color: var(--color-text);
  transform: translateX(-2px);
}

.app-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.app-name {
  font-family: var(--font-sans);
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text);
  letter-spacing: -0.02em;
}

.app-status {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 20px;
  font-size: 11px;
  font-weight: 500;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: var(--color-text-muted);
  border-radius: 50%;
  transition: all 0.3s ease;
}

.app-status.active .status-dot {
  background: var(--color-accent);
  box-shadow: 0 0 12px var(--color-accent-glow);
}

.detail-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px !important;
  background: var(--color-surface) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 12px !important;
  color: var(--color-text-secondary) !important;
  font-family: var(--font-sans) !important;
  font-size: 13px !important;
  font-weight: 500 !important;
  transition: all 0.25s ease !important;
}

.detail-btn:hover {
  background: var(--color-surface-hover) !important;
  border-color: var(--color-border-hover) !important;
  color: var(--color-text) !important;
}

.deploy-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 24px !important;
  background: linear-gradient(135deg, var(--color-accent) 0%, var(--color-accent-hover) 100%) !important;
  border: none !important;
  border-radius: 12px !important;
  color: #fff !important;
  font-family: var(--font-sans) !important;
  font-size: 14px !important;
  font-weight: 600 !important;
  letter-spacing: 0.01em;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
  box-shadow: 0 4px 16px var(--color-accent-glow) !important;
}

.deploy-btn:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 32px var(--color-accent-glow) !important;
}

.deploy-btn:active {
  transform: translateY(0) scale(0.98);
}

/* 核心内容区域 */
.chat-content {
  flex: 1;
  display: flex;
  overflow: hidden;
  min-height: 0;
}

/* 左侧对话 */
.chat-left {
  flex: 2;
  display: flex;
  flex-direction: column;
  border-right: 1px solid var(--color-border);
  min-width: 0;
  background: rgba(0, 0, 0, 0.2);
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  scroll-behavior: smooth;
}

.messages-container::-webkit-scrollbar {
  width: 6px;
}

.messages-container::-webkit-scrollbar-track {
  background: transparent;
}

.messages-container::-webkit-scrollbar-thumb {
  background: var(--color-border);
  border-radius: 3px;
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: var(--color-border-hover);
}

.messages-wrapper {
  max-width: 680px;
  margin: 0 auto;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  animation: message-in 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes message-in {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  transition: transform 0.2s ease;
}

.message:hover .message-avatar {
  transform: scale(1.05);
}

.message.ai .message-avatar {
  background: linear-gradient(135deg, var(--color-ai) 0%, #7c3aed 100%);
  box-shadow: 0 4px 16px var(--color-ai-glow);
  color: #fff;
}

.message.user .message-avatar {
  background: linear-gradient(135deg, var(--color-user) 0%, #2563eb 100%);
  box-shadow: 0 4px 16px var(--color-user-glow);
  color: #fff;
}

.message-bubble {
  max-width: 75%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.message.user .message-bubble {
  align-items: flex-end;
}

.message-content {
  padding: 18px 22px;
  border-radius: 18px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  backdrop-filter: blur(10px);
  transition: all 0.2s ease;
}

.message:hover .message-content {
  border-color: var(--color-border-hover);
  transform: translateY(-1px);
}

.message.user .message-content {
  background: linear-gradient(135deg, var(--color-user) 0%, #2563eb 100%);
  border-color: transparent;
  box-shadow: 0 4px 20px var(--color-user-glow);
}

.message-text {
  font-family: var(--font-sans);
  font-size: 14px;
  line-height: 1.7;
  color: var(--color-text);
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.message.user .message-text {
  color: #fff;
}

.message-time {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-muted);
  padding: 0 4px;
}

/* Markdown 内容样式 */
.markdown-content {
  font-family: var(--font-sans);
  font-size: 14px;
  line-height: 1.7;
  color: var(--color-text);
}

.markdown-content h1,
.markdown-content h2,
.markdown-content h3,
.markdown-content h4,
.markdown-content h5,
.markdown-content h6 {
  margin: 0 0 12px;
  font-weight: 600;
  color: var(--color-text);
}

.markdown-content h1 { font-size: 1.5em; }
.markdown-content h2 { font-size: 1.3em; }
.markdown-content h3 { font-size: 1.1em; }

.markdown-content p {
  margin: 0 0 12px;
}

.markdown-content ul,
.markdown-content ol {
  margin: 0 0 12px;
  padding-left: 24px;
}

.markdown-content li {
  margin-bottom: 4px;
}

.markdown-content code {
  font-family: var(--font-mono);
  font-size: 0.9em;
  background: rgba(255, 255, 255, 0.08);
  padding: 2px 6px;
  border-radius: 4px;
}

.markdown-content pre {
  margin: 12px 0;
  padding: 16px;
  background: #1e1e1e;
  border-radius: 10px;
  overflow-x: auto;
}

.markdown-content pre code {
  background: transparent;
  padding: 0;
  font-size: 13px;
  line-height: 1.5;
}

.markdown-content blockquote {
  margin: 12px 0;
  padding: 10px 16px;
  border-left: 4px solid var(--color-accent);
  background: rgba(255, 255, 255, 0.03);
  color: var(--color-text-secondary);
}

.markdown-content a {
  color: var(--color-accent);
  text-decoration: none;
}

.markdown-content a:hover {
  text-decoration: underline;
}

.markdown-content table {
  width: 100%;
  border-collapse: collapse;
  margin: 12px 0;
}

.markdown-content th,
.markdown-content td {
  padding: 8px 12px;
  border: 1px solid var(--color-border);
}

.markdown-content th {
  background: rgba(255, 255, 255, 0.05);
}

.markdown-content img {
  max-width: 100%;
  border-radius: 8px;
}

/* 输入区域 */
.input-container {
  padding: 16px 20px 20px;
  background: rgba(15, 15, 20, 0.9);
  border-top: 1px solid var(--color-border);
  flex-shrink: 0;
}

.input-wrapper {
  display: flex;
  gap: 14px;
  max-width: 680px;
  margin: 0 auto;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  background: var(--color-surface) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 16px !important;
  padding: 16px 20px !important;
  font-family: var(--font-sans) !important;
  font-size: 15px !important;
  color: var(--color-text) !important;
  resize: none !important;
  transition: all 0.25s ease !important;
  min-height: 52px !important;
}

.chat-input::placeholder {
  color: var(--color-text-muted) !important;
}

.chat-input:focus {
  border-color: var(--color-accent) !important;
  box-shadow: 0 0 0 3px var(--color-accent-glow), 0 4px 20px rgba(0, 0, 0, 0.3) !important;
  background: var(--color-surface-hover) !important;
}

.send-btn {
  width: 52px !important;
  height: 52px !important;
  background: linear-gradient(135deg, var(--color-accent) 0%, var(--color-accent-hover) 100%) !important;
  border: none !important;
  border-radius: 14px !important;
  color: #fff !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1) !important;
  box-shadow: 0 4px 14px var(--color-accent-glow) !important;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.08);
  box-shadow: 0 6px 24px var(--color-accent-glow) !important;
}

.send-btn:active:not(:disabled) {
  transform: scale(0.95);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.input-hint {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-muted);
  text-align: center;
  margin: 10px 0 0;
  opacity: 0.7;
}

.input-wrapper.not-owner {
  opacity: 0.6;
  cursor: not-allowed;
}

.input-wrapper.not-owner .chat-input {
  cursor: not-allowed;
}

/* Typing 动画 */
.typing-indicator {
  display: flex;
  gap: 5px;
  padding: 8px 0;
}

.typing-indicator span {
  width: 10px;
  height: 10px;
  background: var(--color-ai);
  border-radius: 50%;
  animation: typing 1.2s ease-in-out infinite;
  box-shadow: 0 0 8px var(--color-ai-glow);
}

.typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
.typing-indicator span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0) scale(1); opacity: 0.6; }
  30% { transform: translateY(-6px) scale(1.1); opacity: 1; }
}

/* 右侧预览 */
.chat-right {
  flex: 3;
  display: flex;
  flex-direction: column;
  background: #0a0a0f;
  min-width: 0;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  background: rgba(10, 10, 15, 0.9);
  border-bottom: 1px solid var(--color-border);
  backdrop-filter: blur(20px);
}

.preview-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-family: var(--font-sans);
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.preview-title :deep(.anticon) {
  font-size: 16px;
  color: var(--color-accent);
}

.preview-actions {
  display: flex;
  gap: 10px;
}

.preview-actions .ant-btn {
  background: var(--color-surface) !important;
  border: 1px solid var(--color-border) !important;
  color: var(--color-text-secondary) !important;
  border-radius: 10px !important;
  transition: all 0.2s ease !important;
}

.preview-actions .ant-btn:hover {
  background: var(--color-surface-hover) !important;
  border-color: var(--color-border-hover) !important;
  color: var(--color-text) !important;
}

.preview-content {
  flex: 1;
  overflow: hidden;
  position: relative;
}

.preview-frame-wrapper {
  width: 100%;
  height: 100%;
}

.preview-iframe {
  width: 100%;
  height: 100%;
  border: none;
  background: #fff;
}

.preview-placeholder {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px;
  text-align: center;
  background: radial-gradient(ellipse at center, rgba(139, 92, 246, 0.05) 0%, transparent 70%);
}

.placeholder-icon {
  width: 90px;
  height: 90px;
  border-radius: 24px;
  background: var(--color-surface);
  border: 1px dashed var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: var(--color-text-muted);
  margin-bottom: 28px;
}

.preview-placeholder h3 {
  font-family: var(--font-sans);
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text);
  margin: 0 0 12px;
}

.preview-placeholder p {
  font-family: var(--font-sans);
  font-size: 14px;
  color: var(--color-text-muted);
  margin: 0 0 36px;
  max-width: 320px;
  line-height: 1.6;
}

.placeholder-animation {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 220px;
}

.code-line {
  height: 12px;
  background: linear-gradient(90deg, var(--color-surface) 0%, transparent 100%);
  border-radius: 6px;
  animation: code-pulse 2.5s ease-in-out infinite;
}

.code-line:nth-child(1) { width: 100%; animation-delay: 0s; }
.code-line:nth-child(2) { width: 85%; animation-delay: 0.15s; }
.code-line:nth-child(3) { width: 70%; animation-delay: 0.3s; }

@keyframes code-pulse {
  0%, 100% { opacity: 0.3; transform: translateX(0); }
  50% { opacity: 0.6; transform: translateX(4px); }
}

/* 部署弹窗 */
.deploy-modal :deep(.ant-modal-content) {
  background: linear-gradient(135deg, #1a1a24 0%, #0f0f14 100%) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 20px !important;
  backdrop-filter: blur(20px);
}

.deploy-modal :deep(.ant-modal-header) {
  background: transparent !important;
  border-bottom: 1px solid var(--color-border) !important;
}

.deploy-modal :deep(.ant-modal-title) {
  color: var(--color-text) !important;
  font-family: var(--font-sans) !important;
  font-weight: 600 !important;
}

.deploy-content {
  text-align: center;
  padding: 32px;
}

.deploy-loading,
.deploy-success,
.deploy-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.deploy-spinner {
  font-size: 56px;
  color: var(--color-accent);
  animation: spin 1.2s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.success-icon {
  font-size: 56px;
  color: var(--color-accent);
  animation: success-pop 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes success-pop {
  0% { transform: scale(0); opacity: 0; }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

.error-icon {
  font-size: 56px;
  color: #ef4444;
}

.deploy-url {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 14px 24px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  color: var(--color-accent);
  font-family: var(--font-mono);
  font-size: 13px;
  text-decoration: none;
  word-break: break-all;
  transition: all 0.2s ease;
}

.deploy-url:hover {
  background: var(--color-surface-hover);
  border-color: var(--color-accent);
  transform: translateY(-2px);
}
</style>
