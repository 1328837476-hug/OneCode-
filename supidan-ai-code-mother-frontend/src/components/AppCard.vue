<template>
  <div class="app-card">
    <div class="app-card__cover">
      <img
        v-if="app.cover"
        :src="app.cover"
        :alt="app.appName"
        @error="onCoverError"
      />
      <img
        v-else
        :src="`https://picsum.photos/320/180?random=${app.id}`"
        :alt="app.appName"
      />
    </div>
    <div class="app-card__info">
      <div v-if="showUser" class="app-card__user-row">
        <div class="app-card__avatar">
          <img v-if="app.user?.userAvatar" :src="app.user.userAvatar" :alt="app.user.userName" />
          <UserOutlined v-else />
        </div>
        <div class="app-card__user-details">
          <h3 class="app-card__name">{{ app.appName }}</h3>
          <span class="app-card__author">{{ app.user?.userName || '无名' }}</span>
        </div>
      </div>
      <div v-else class="app-card__header">
        <h3 class="app-card__name">{{ app.appName }}</h3>
        <a-tag v-if="app.priority" class="app-tag">{{ getTagName(app.priority) }}</a-tag>
        <span class="app-card__author">by {{ app.user?.userName || '无名' }}</span>
      </div>
      <div class="app-card__actions">
        <a-button type="primary" size="small" @click="goToChat(app.id!)">
          查看对话
        </a-button>
        <a-button v-if="app.deployKey" size="small" @click="openDeployedApp(app.deployKey!)">
          查看作品
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { UserOutlined } from '@ant-design/icons-vue'

interface Props {
  app: API.AppVO
  showUser?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showUser: true,
})

const router = useRouter()

const getTagName = (priority: number) => {
  const tagMap: Record<number, string> = {
    1: '用户应用',
    2: '网站',
    3: '工具',
  }
  return tagMap[priority] || '应用'
}

const onCoverError = (e: Event) => {
  const target = e.target as HTMLImageElement
  target.src = `https://picsum.photos/320/180?random=${props.app.id}`
}

const goToChat = (id: number) => {
  router.push(`/app/chat/${id}?view=1`)
}

const openDeployedApp = (deployKey: string) => {
  const baseUrl = import.meta.env.VITE_DEPLOY_DOMAIN || 'http://localhost'
  window.open(`${baseUrl}/${deployKey}`, '_blank')
}
</script>

<style scoped>
.app-card {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.app-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.35), 0 0 30px rgba(6, 182, 212, 0.1);
  border-color: rgba(6, 182, 212, 0.3);
  background: rgba(255, 255, 255, 0.08);
}

.app-card__cover {
  aspect-ratio: 16/10;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.app-card__cover::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 50%, rgba(0,0,0,0.3) 100%);
}

.app-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.app-card:hover .app-card__cover img {
  transform: scale(1.05);
}

.app-card__info {
  padding: 16px;
}

.app-card__user-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.app-card__avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.app-card__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.app-card__avatar .anticon {
  font-size: 16px;
  color: #fff;
}

.app-card__user-details {
  min-width: 0;
}

.app-card__header {
  margin-bottom: 8px;
}

.app-card__name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.app-card__author {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.45);
  display: block;
}

.app-card__actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.app-tag {
  font-size: 10px !important;
  padding: 2px 8px !important;
  border-radius: 4px !important;
  background: rgba(6, 182, 212, 0.2) !important;
  color: #67e8f9 !important;
  border: none !important;
  margin-left: 8px;
}
</style>
