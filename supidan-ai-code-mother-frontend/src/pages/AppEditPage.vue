<template>
  <div class="app-edit-page">
    <div class="edit-container">
      <div class="page-header">
        <RouterLink to="/" class="back-link">
          <LeftOutlined /> 返回
        </RouterLink>
        <h1 class="page-title">编辑应用</h1>
        <p class="page-desc">修改应用的基本信息</p>
      </div>

      <a-card class="edit-card" :bordered="false">
        <a-form
          :model="form"
          :rules="rules"
          layout="vertical"
          @finish="doSubmit"
          class="edit-form"
        >
          <a-form-item label="应用名称" name="appName">
            <a-input
              v-model:value="form.appName"
              placeholder="请输入应用名称"
              size="large"
              class="form-input"
            />
          </a-form-item>

          <a-form-item label="封面图片地址" name="cover">
            <a-input
              v-model:value="form.cover"
              placeholder="https://example.com/image.jpg"
              size="large"
              class="form-input"
            />
            <div v-if="form.cover && !coverImageError" class="cover-preview">
              <img :src="form.cover" alt="封面预览" @error="onCoverError" />
            </div>
          </a-form-item>

          <a-form-item v-if="isAdmin" label="优先级" name="priority">
            <div class="priority-control">
              <a-slider
                v-model:value="form.priority"
                :min="0"
                :max="99"
                :marks="{ 0: '0', 50: '50', 99: '99 (精选)' }"
                class="priority-slider"
              />
              <div class="priority-hints">
                <span class="hint" v-if="form.priority === 99">
                  <StarFilled class="star-icon" /> 此应用将出现在精选案例中
                </span>
                <span class="hint" v-else>
                  设置为 99 可标记为精选
                </span>
              </div>
            </div>
          </a-form-item>

          <a-form-item class="form-actions">
            <a-button @click="goBack" class="cancel-btn">
              取消
            </a-button>
            <a-button type="primary" html-type="submit" :loading="submitting" class="submit-btn">
              <template #icon>
                <SaveOutlined />
              </template>
              {{ submitting ? '保存中...' : '保存修改' }}
            </a-button>
          </a-form-item>
        </a-form>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { message } from 'ant-design-vue'
import { LeftOutlined, SaveOutlined, StarFilled } from '@ant-design/icons-vue'
import { getAppVoById, update, updateAppByAdmin } from '@/api/yingyongguanli'
import { userLoginUserStore } from '@/stores/loginUser'

const route = useRoute()
const router = useRouter()
const loginUserStore = userLoginUserStore()

const appId = computed(() => route.params.appId as string)
const isAdmin = computed(() => loginUserStore.loginUser?.userRole === 'admin')

const form = ref({
  appName: '',
  cover: '',
  priority: 0,
})

const submitting = ref(false)
const coverImageError = ref(false)

const rules = {
  appName: [{ required: true, message: 'Please enter an app name', trigger: 'blur' }],
}

const onCoverError = () => {
  coverImageError.value = true
}

const loadAppInfo = async () => {
  try {
    const res = await getAppVoById({ id: appId.value as any })
    if (res.data.code === 0 && res.data.data) {
      const app = res.data.data
      // 权限校验：只有创建者或管理员可以编辑
      const loginUser = loginUserStore.loginUser
      if (loginUser.id !== app.userId && loginUser.userRole !== 'admin') {
        message.error('无权限编辑此应用')
        router.push('/')
        return
      }
      form.value.appName = app.appName || ''
      form.value.cover = app.cover || ''
      form.value.priority = app.priority || 0
    } else {
      message.error('Failed to load app')
      router.push('/')
    }
  } catch {
    message.error('Failed to load app')
    router.push('/')
  }
}

const doSubmit = async () => {
  submitting.value = true
  try {
    let res
    if (isAdmin.value) {
      res = await updateAppByAdmin({
        id: appId.value as any,
        appName: form.value.appName,
        cover: form.value.cover,
        priority: form.value.priority,
      })
    } else {
      res = await update({
        id: appId.value as any,
        appName: form.value.appName,
      })
    }

    if (res.data.code === 0) {
      message.success('保存成功')
      router.push('/')
    } else {
      message.error('保存失败: ' + res.data.message)
    }
  } catch {
    message.error('保存失败')
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadAppInfo()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;500;600&family=Space+Grotesk:wght@400;500;600;700&display=swap');

.app-edit-page {
  min-height: 100%;
  padding: 48px 24px;
  background: #09090b;
  --font-mono: 'JetBrains Mono', monospace;
  --font-display: 'Space Grotesk', sans-serif;
  --color-bg: #09090b;
  --color-surface: rgba(255, 255, 255, 0.03);
  --color-border: rgba(255, 255, 255, 0.08);
  --color-text: #e4e4e7;
  --color-text-muted: #71717a;
  --color-accent: #f59e0b;
}

.edit-container {
  max-width: 640px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 40px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-muted);
  text-decoration: none;
  margin-bottom: 24px;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: var(--color-text);
}

.page-title {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text);
  margin: 0 0 8px;
}

.page-desc {
  font-family: var(--font-display);
  font-size: 14px;
  color: var(--color-text-muted);
  margin: 0;
}

.edit-card {
  background: var(--color-surface) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 20px !important;
  backdrop-filter: blur(20px);
}

:deep(.ant-card-body) {
  padding: 40px !important;
}

:deep(.ant-form-item-label > label) {
  font-family: var(--font-display) !important;
  font-weight: 600 !important;
  color: var(--color-text) !important;
}

:deep(.ant-form-item-label > label::after) {
  display: none !important;
}

.form-input {
  background: rgba(255,255,255,0.02) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 12px !important;
  padding: 14px 18px !important;
  font-family: var(--font-display) !important;
  font-size: 15px !important;
  color: var(--color-text) !important;
  transition: all 0.2s ease !important;
}

.form-input::placeholder {
  color: var(--color-text-muted) !important;
}

.form-input:focus,
.form-input:hover {
  border-color: var(--color-accent) !important;
  box-shadow: 0 0 0 3px rgba(245, 158, 11, 0.1) !important;
}

.cover-preview {
  margin-top: 16px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.cover-preview img {
  width: 100%;
  max-height: 200px;
  object-fit: cover;
}

.priority-control {
  padding: 0 8px;
}

.priority-slider {
  --ant-primary-color: var(--color-accent) !important;
}

:deep(.ant-slider-mark-text) {
  font-family: var(--font-mono) !important;
  font-size: 10px !important;
  color: var(--color-text-muted) !important;
}

.priority-hints {
  margin-top: 12px;
}

.hint {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-muted);
}

.star-icon {
  color: var(--color-accent);
}

.form-actions {
  margin-top: 40px !important;
  margin-bottom: 0 !important;
}

.cancel-btn {
  background: var(--color-surface) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 12px !important;
  font-family: var(--font-display) !important;
  font-weight: 600 !important;
  color: var(--color-text) !important;
  margin-right: 12px;
  height: 44px !important;
  padding: 0 24px !important;
}

.submit-btn {
  background: linear-gradient(135deg, var(--color-accent) 0%, #d97706 100%) !important;
  border: none !important;
  border-radius: 12px !important;
  font-family: var(--font-display) !important;
  font-weight: 600 !important;
  color: #000 !important;
  height: 44px !important;
  padding: 0 28px !important;
  transition: all 0.3s ease !important;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(245, 158, 11, 0.3) !important;
}
</style>
