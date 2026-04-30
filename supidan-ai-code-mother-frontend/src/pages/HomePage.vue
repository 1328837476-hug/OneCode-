<template>
  <div class="home-page">
    <!-- 背景 -->
    <div class="home-bg">
      <div class="bg-gradient"></div>
      <div class="bg-grid"></div>
      <div class="bg-glow glow-1"></div>
      <div class="bg-glow glow-2"></div>
    </div>

    <!-- 导航 -->
    <GlobalHeader :menu-items="menuItems" />

    <!-- 主内容 -->
    <main class="home-container">
      <!-- ==================== Hero 生成区 ==================== -->
      <section class="hero-section">
        <h1 class="hero-title">一句话创造你的应用</h1>
        <p class="hero-subtitle">输入需求，AI 帮你生成完整的网站应用代码</p>

        <!-- 输入区 -->
        <div class="input-area" :class="{ 'is-focused': isInputFocused }">
          <div class="input-box">
            <a-textarea
              v-model:value="createInput"
              placeholder="描述你想要的应用，比如：帮我创建一个个人博客网站"
              :disabled="creating"
              :auto-size="{ minRows: 2, maxRows: 5 }"
              class="prompt-input"
              @pressEnter="handlePressEnter"
              @focus="isInputFocused = true"
              @blur="isInputFocused = false"
            />
          </div>
          <a-button
            type="primary"
            class="cta-btn"
            @click="doCreate"
            :loading="creating"
          >
            <RocketOutlined v-if="!creating" />
            <span>{{ creating ? '生成中...' : '立即生成' }}</span>
          </a-button>
        </div>
      </section>

      <!-- ==================== 模板区 ==================== -->
      <section class="templates-section">
        <h2 class="section-title">
          <ThunderboltOutlined class="title-icon" />
          快速开始
        </h2>
        <div class="templates-grid">
          <article
            v-for="tpl in templates"
            :key="tpl.id"
            class="template-card"
            @click="useTemplate(tpl)"
          >
            <div class="tpl-icon" :style="{ background: tpl.gradient }">
              <component :is="tpl.icon" />
            </div>
            <div class="tpl-content">
              <h3 class="tpl-name">{{ tpl.name }}</h3>
              <p class="tpl-desc">{{ tpl.desc }}</p>
            </div>
            <div class="tpl-arrow">
              <RightOutlined />
            </div>
          </article>
        </div>
      </section>

      <!-- ==================== 最近项目 ==================== -->
      <section class="projects-section" v-if="isLoggedIn">
        <div class="section-header">
          <h2 class="section-title">
            <AppstoreOutlined class="title-icon" />
            我的作品
          </h2>
          <span class="more-link" v-if="myAppsData.length > 4">查看全部 →</span>
        </div>
        <div class="projects-grid" v-if="myAppsData.length">
          <AppCard
            v-for="app in myAppsData.slice(0, 4)"
            :key="app.id"
            :app="app"
            :show-user="false"
          />
        </div>
        <div class="empty-mini" v-else>
          <InboxOutlined />
          <span>暂无作品，尝试生成第一个吧</span>
        </div>
      </section>

      <!-- ==================== 精选案例 ==================== -->
      <section class="featured-section">
        <div class="section-header">
          <h2 class="section-title">
            <StarOutlined class="title-icon" />
            精选案例
          </h2>
        </div>
        <div class="projects-grid" v-if="featuredAppsData.length">
          <AppCard
            v-for="app in featuredAppsData.slice(0, 4)"
            :key="app.id"
            :app="app"
            :show-user="false"
          />
        </div>
        <div class="empty-mini" v-else>
          <InboxOutlined />
          <span>暂无精选案例</span>
        </div>
      </section>

      <!-- ==================== 信任区 ==================== -->
      <section class="trust-section">
        <div class="trust-grid">
          <div class="trust-stat">
            <span class="stat-num">50K+</span>
            <span class="stat-lbl">已生成应用</span>
          </div>
          <div class="trust-divider"></div>
          <div class="trust-stat">
            <span class="stat-num">99.5%</span>
            <span class="stat-lbl">服务可用性</span>
          </div>
          <div class="trust-divider"></div>
          <div class="trust-stat">
            <span class="stat-num">5s</span>
            <span class="stat-lbl">平均生成</span>
          </div>
        </div>
        <div class="tech-tags">
          <span class="tech-tag" v-for="tech in techs" :key="tech">{{ tech }}</span>
        </div>
      </section>
    </main>

    <!-- 页脚 -->
    <footer class="page-footer">
      <span>AI 应用生成平台</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import type { MenuProps } from 'ant-design-vue'
import {
  RocketOutlined,
  RightOutlined,
  ThunderboltOutlined,
  AppstoreOutlined,
  StarOutlined,
  InboxOutlined,
  GlobalOutlined,
  ShoppingOutlined,
  DashboardOutlined,
} from '@ant-design/icons-vue'
import { addApp, getAppVoPage, getGoodAppVoPage } from '@/api/yingyongguanli'
import { userLoginUserStore } from '@/stores/loginUser'
import AppCard from '@/components/AppCard.vue'
import GlobalHeader from '@/components/GlobalHeader.vue'

const router = useRouter()
const loginUserStore = userLoginUserStore()
const isInputFocused = ref(false)

// 登录状态
const isLoggedIn = computed(() => !!loginUserStore.loginUser?.id)
const loginUser = computed(() => loginUserStore.loginUser)

// 菜单
const menuItems = computed(() => {
  const items: NonNullable<MenuProps['items']> = [{ key: '/', label: '首页' }]
  if (loginUser.value?.id && loginUser.value.userRole === 'admin') {
    items.push({ key: '/admin/UserManage', label: '用户管理' })
    items.push({ key: '/admin/AppManage', label: '应用管理' })
  }
  return items
})

// 输入
const createInput = ref('')
const creating = ref(false)

// 模板
const templates = [
  {
    id: 1,
    name: 'AI 博客系统',
    desc: '现代化博客，支持 Markdown，多主题切换',
    icon: GlobalOutlined,
    gradient: 'linear-gradient(135deg, #0ea5e9, #06b6d4)',
    prompt: '创建一个现代风格的个人博客系统，包含文章列表、文章详情、评论功能',
  },
  {
    id: 2,
    name: '电商首页',
    desc: '商品展示、购物车、促销模块完整',
    icon: ShoppingOutlined,
    gradient: 'linear-gradient(135deg, #3b82f6, #0ea5e9)',
    prompt: '设计一个时尚电商网站首页，包含轮播图、商品分类、购物车',
  },
  {
    id: 3,
    name: '管理后台',
    desc: '数据看板、用户管理、权限控制',
    icon: DashboardOutlined,
    gradient: 'linear-gradient(135deg, #22d3ee, #06b6d4)',
    prompt: '创建一个数据管理后台，包含仪表盘、用户列表、数据统计图表',
  },
]

// 技术栈
const techs = ['Vue 3', 'React', 'HTML/CSS', 'TypeScript', 'Tailwind', 'Ant Design']

// 应用数据
const myAppsData = ref<API.AppVO[]>([])
const featuredAppsData = ref<API.AppVO[]>([])
const myParams = reactive({ pageNum: 1, pageSize: 8 })
const featuredParams = reactive({ pageNum: 1, pageSize: 8 })

// 动作
const useTemplate = (tpl: typeof templates[0]) => {
  if (!isLoggedIn.value) {
    message.warning('请先登录')
    router.push('/user/login')
    return
  }
  createInput.value = tpl.prompt
  message.success(`已选择「${tpl.name}」`)
}

const handlePressEnter = () => {
  if (!creating.value && createInput.value.trim()) doCreate()
}

const doCreate = async () => {
  const prompt = createInput.value.trim()
  if (!prompt) {
    message.warning('请描述您的应用需求')
    return
  }
  if (!isLoggedIn.value) {
    message.warning('请先登录')
    router.push('/user/login')
    return
  }
  creating.value = true
  try {
    const res = await addApp({ initPrompt: prompt })
    if (res.data.code === 0 && res.data.data) {
      message.success('生成中...')
      router.push(`/app/chat/${res.data.data}`)
    } else {
      message.error(res.data.message || '创建失败')
    }
  } catch {
    message.error('网络错误')
  } finally {
    creating.value = false
  }
}

// 加载
const loadMyApps = async () => {
  if (!isLoggedIn.value) return
  try {
    const res = await getAppVoPage(myParams)
    if (res.data.code === 0) myAppsData.value = res.data.data?.records ?? []
  } catch {}
}

const loadFeatured = async () => {
  try {
    const res = await getGoodAppVoPage(featuredParams)
    if (res.data.code === 0) featuredAppsData.value = res.data.data?.records ?? []
  } catch {}
}

onMounted(() => { loadMyApps(); loadFeatured() })
</script>

<style scoped>
/* ==================== 页面基础 ==================== */
.home-page {
  position: relative;
  min-height: 100vh;
  background: #0a0a1a;
}

/* ==================== 背景 ==================== */
.home-bg {
  position: fixed;
  inset: 0;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #030712 0%, #0f172a 40%, #0c1929 70%, #0f172a 100%);
  background-size: 400% 400%;
  animation: gradientShift 20s ease infinite;
}

@keyframes gradientShift {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(6, 182, 212, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(6, 182, 212, 0.04) 1px, transparent 1px);
  background-size: 60px 60px;
  mask-image: radial-gradient(ellipse 80% 60% at 50% 0%, black 0%, transparent 100%);
}

.bg-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  pointer-events: none;
}
.glow-1 {
  width: 700px; height: 700px;
  background: radial-gradient(circle, rgba(6, 182, 212, 0.15) 0%, rgba(14, 165, 233, 0.08) 40%, transparent 70%);
  top: -250px; left: -200px;
  animation: float1 25s ease-in-out infinite;
}
.glow-2 {
  width: 600px; height: 600px;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.12) 0%, rgba(6, 182, 212, 0.05) 40%, transparent 70%);
  bottom: -100px; right: -150px;
  animation: float2 30s ease-in-out infinite;
}
.glow-3 {
  width: 400px; height: 400px;
  background: radial-gradient(circle, rgba(34, 211, 238, 0.1) 0%, transparent 70%);
  top: 40%; left: 60%;
  animation: float3 20s ease-in-out infinite;
}

@keyframes float3 {
  0%, 100% { transform: translate(0, 0); opacity: 0.6; }
  50% { transform: translate(-50px, 30px); opacity: 0.8; }
}

@keyframes float1 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(40px, 30px); }
}
@keyframes float2 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-30px, -20px); }
}

/* ==================== 主容器 ==================== */
.home-container {
  position: relative;
  z-index: 1;
  max-width: 1000px;
  margin: 0 auto;
  padding: 100px 24px 80px;
}

/* ==================== Hero ==================== */
.hero-section {
  text-align: center;
  margin-bottom: 60px;
}

.hero-title {
  font-size: 56px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 20px 0;
  letter-spacing: -0.03em;
  background: linear-gradient(135deg, #67e8f9 0%, #22d3ee 25%, #06b6d4 50%, #0ea5e9 75%, #3b82f6 100%);
  background-size: 300% 300%;
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: titleFlow 8s ease infinite;
  line-height: 1.1;
  filter: drop-shadow(0 0 40px rgba(6, 182, 212, 0.25));
}

@keyframes titleFlow {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

@keyframes textGlow {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.hero-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 44px 0;
  font-weight: 400;
}

/* 输入区 */
.input-area {
  display: flex;
  gap: 14px;
  max-width: 860px;
  margin: 0 auto;
  align-items: center;
}

.input-box {
  flex: 1;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 18px;
  padding: 0;
  backdrop-filter: blur(24px);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
}

.input-area.is-focused .input-box {
  border-color: #06b6d4;
  box-shadow:
    0 0 0 2px rgba(6, 182, 212, 0.25),
    0 0 60px rgba(6, 182, 212, 0.12),
    0 16px 48px rgba(0, 0, 0, 0.4);
  background: rgba(255, 255, 255, 0.08);
}

.prompt-input {
  flex: 1;
  border: none !important;
  background: transparent !important;
  font-size: 16px !important;
  color: #fff !important;
  resize: none !important;
  padding: 14px 20px !important;
  line-height: 1.6 !important;
}
.prompt-input::placeholder { color: rgba(255, 255, 255, 0.4) !important; }
.prompt-input:focus { box-shadow: none !important; }

.cta-btn {
  height: 60px;
  padding: 0 36px;
  border-radius: 18px !important;
  background: linear-gradient(135deg, #0ea5e9, #06b6d4) !important;
  background-size: 200% 200%;
  border: none !important;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 8px 32px rgba(6, 182, 212, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.25);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  animation: btnGlow 3s ease infinite;
}

@keyframes btnGlow {
  0%, 100% { box-shadow: 0 8px 32px rgba(6, 182, 212, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.25); }
  50% { box-shadow: 0 12px 48px rgba(14, 165, 233, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.3); }
}

.cta-btn:hover {
  transform: translateY(-4px) scale(1.03);
  box-shadow: 0 16px 56px rgba(6, 182, 212, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.35), 0 0 30px rgba(6, 182, 212, 0.4);
}
.cta-btn:active { transform: translateY(-1px) scale(0.98); }

/* ==================== 通用标题 ==================== */
.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 24px 0;
}
.title-icon { color: #06b6d4; font-size: 22px; }

/* ==================== 模板区 ==================== */
.templates-section {
  margin-bottom: 48px;
}

.templates-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.template-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 18px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
.template-card:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(6, 182, 212, 0.3);
  transform: translateY(-6px);
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.35), 0 0 40px rgba(6, 182, 212, 0.1);
}

.tpl-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  transition: transform 0.4s ease;
}
.template-card:hover .tpl-icon {
  transform: scale(1.08);
}

.tpl-content { flex: 1; min-width: 0; }
.tpl-name {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 5px 0;
}
.tpl-desc {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tpl-arrow {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.3);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
.template-card:hover .tpl-arrow {
  color: #06b6d4;
  transform: translateX(6px);
}

/* ==================== 项目/案例区 ==================== */
.projects-section,
.featured-section {
  margin-bottom: 52px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.more-link {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: color 0.3s;
}
.more-link:hover { color: #06b6d4; }

.projects-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.empty-mini {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 40px 24px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px dashed rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.35);
}

/* ==================== 信任区 ==================== */
.trust-section {
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 24px;
  text-align: center;
  backdrop-filter: blur(20px);
}

.trust-grid {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 64px;
  margin-bottom: 32px;
}

.trust-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.stat-num {
  font-size: 40px;
  font-weight: 800;
  background: linear-gradient(135deg, #67e8f9 0%, #22d3ee 50%, #06b6d4 100%);
  background-size: 200% 200%;
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: statFlow 4s ease infinite;
}

@keyframes statFlow {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.stat-lbl {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
  font-weight: 500;
}

.trust-divider {
  width: 1px;
  height: 56px;
  background: linear-gradient(180deg, transparent, rgba(6, 182, 212, 0.25), transparent);
}

.tech-tags {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
}

.tech-tag {
  padding: 6px 16px;
  background: rgba(6, 182, 212, 0.12);
  border: 1px solid rgba(6, 182, 212, 0.25);
  border-radius: 16px;
  font-size: 13px;
  color: #67e8f9;
  font-weight: 500;
}

/* ==================== 页脚 ==================== */
.page-footer {
  position: fixed;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 11px;
  color: rgba(255, 255, 255, 0.2);
  z-index: 10;
  pointer-events: none;
}

/* ==================== 响应式 ==================== */
@media (max-width: 900px) {
  .projects-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 768px) {
  .home-container { padding: 80px 16px 80px; }
  .hero-title { font-size: 34px; }
  .hero-subtitle { font-size: 15px; }
  .input-area { flex-direction: column; }
  .cta-btn { width: 100%; justify-content: center; }
  .templates-grid { grid-template-columns: 1fr; }
  .trust-grid { flex-direction: column; gap: 28px; }
  .trust-divider { width: 60px; height: 1px; }
  .stat-num { font-size: 32px; }
}
</style>
