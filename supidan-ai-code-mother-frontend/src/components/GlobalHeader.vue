<template>
  <a-layout-header class="header">
    <a-row :wrap="false" class="header-row">
      <a-col flex="200px">
        <RouterLink to="/">
          <div class="header-left">
            <img class="logo" :src="logoSrc" alt="Logo" />
            <h1 class="site-title">码上生成</h1>
          </div>
        </RouterLink>
      </a-col>
      <a-col flex="auto" class="nav-col">
        <a-menu
          v-model:selectedKeys="selectedKeys"
          mode="horizontal"
          :items="menuItems"
          @click="handleMenuClick"
          class="nav-menu"
        />
      </a-col>
      <a-col class="user-col">
        <div class="user-login-status">
          <template v-if="loginUser?.id">
            <a-dropdown :trigger="['click']" placement="bottomRight">
              <div class="user-avatar-wrapper">
                <a-avatar class="user-avatar" :src="loginUser.userAvatar">
                  {{ loginUser.userName?.charAt(0) }}
                </a-avatar>
                <span class="user-name">{{ loginUser.userName }}</span>
                <DownOutlined class="dropdown-icon" />
              </div>
              <template #overlay>
                <a-menu @click="handleUserMenuClick" class="user-dropdown-menu">
                  <a-menu-item key="profile" class="dropdown-item">
                    <UserOutlined class="menu-icon" />
                    <span>个人中心</span>
                  </a-menu-item>
                  <a-menu-item key="myapps" class="dropdown-item">
                    <AppstoreOutlined class="menu-icon" />
                    <span>我的应用</span>
                  </a-menu-item>
                  <a-menu-divider class="dropdown-divider" />
                  <a-menu-item key="logout" class="dropdown-item dropdown-item-danger">
                    <LogoutOutlined class="menu-icon" />
                    <span>退出登录</span>
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </template>
          <template v-else>
            <RouterLink to="/user/login" class="auth-link">
              <a-button type="primary" class="login-btn">登录</a-button>
            </RouterLink>
            <RouterLink to="/user/register" class="auth-link">
              <a-button class="register-btn">注册</a-button>
            </RouterLink>
          </template>
        </div>
      </a-col>
    </a-row>
  </a-layout-header>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { userLoginUserStore } from '@/stores/loginUser'
import type { MenuProps } from 'ant-design-vue'
import {
  UserOutlined,
  AppstoreOutlined,
  LogoutOutlined,
  DownOutlined,
} from '@ant-design/icons-vue'

import defaultLogoUrl from '@/assets/logo.jpg'

type Props = {
  menuItems?: MenuProps['items']
  title?: string
  logoSrc?: string
}

const props = withDefaults(defineProps<Props>(), {
  logoSrc: defaultLogoUrl,
})

const router = useRouter()
const route = useRoute()
const loginUserStore = userLoginUserStore()
const loginUser = computed(() => loginUserStore.loginUser)

const selectedKeys = ref<string[]>([route.path])

watch(
  () => route.path,
  (path) => {
    selectedKeys.value = [path]
  },
  { immediate: true },
)

const menuItems = computed<NonNullable<MenuProps['items']>>(
  () => props.menuItems ?? [{ key: '/', label: '首页' }],
)

const handleMenuClick: MenuProps['onClick'] = (e) => {
  const key = e.key as string
  if (!key.startsWith('/')) return
  if (key === route.path) return
  router.push(key)
}

const handleUserMenuClick: MenuProps['onClick'] = async ({ key }) => {
  if (key === 'logout') {
    try {
      await loginUserStore.logout()
      window.location.href = '/user/login'
    } catch {
      window.location.href = '/user/login'
    }
  } else if (key === 'myapps') {
    if (route.path !== '/') {
      router.push('/')
    }
    setTimeout(() => {
      document.getElementById('my-works')?.scrollIntoView({ behavior: 'smooth' })
    }, 100)
  } else if (key === 'profile') {
    router.push('/user/profile')
  }
}
</script>

<style scoped>
.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(10, 10, 26, 0.75);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  padding: 0 32px;
  height: 72px;
  line-height: 72px;
}

.header-row {
  height: 100%;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 100%;
}

.logo {
  height: 40px;
  width: 40px;
  border-radius: 12px;
  object-fit: cover;
}

.site-title {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.02em;
}

.nav-col {
  display: flex;
  align-items: center;
}

.nav-menu {
  background: transparent !important;
  border-bottom: none !important;
  line-height: 70px !important;
}

.nav-menu :deep(.ant-menu-item) {
  color: rgba(255, 255, 255, 0.7) !important;
  font-weight: 500;
  padding: 0 16px !important;
  margin: 0 8px !important;
  transition: all 0.3s ease;
}

.nav-menu :deep(.ant-menu-item:hover) {
  color: #fff !important;
  background: transparent !important;
}

.nav-menu :deep(.ant-menu-item-selected) {
  color: #fff !important;
  font-weight: 600;
}

.nav-menu :deep(.ant-menu-item-selected::after) {
  border-bottom-color: #06b6d4 !important;
  border-bottom-width: 2px !important;
  box-shadow: 0 0 12px rgba(6, 182, 212, 0.4);
}

.user-col {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.user-login-status {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 14px 6px 6px;
  border-radius: 14px;
  transition: all 0.35s ease;
  border: 1px solid transparent;
}

.user-avatar-wrapper:hover {
  background: rgba(6, 182, 212, 0.12);
  border-color: rgba(6, 182, 212, 0.25);
}

.user-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #0ea5e9, #06b6d4) !important;
  font-size: 14px !important;
  font-weight: 600 !important;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none !important;
  box-shadow: 0 2px 8px rgba(6, 182, 212, 0.4);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.5);
  transition: transform 0.3s ease;
}

.user-avatar-wrapper:hover .dropdown-icon {
  transform: rotate(180deg);
}

/* 下拉菜单样式 */
.user-dropdown-menu {
  background: rgba(15, 15, 25, 0.95) !important;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
  border-radius: 12px !important;
  padding: 8px !important;
  min-width: 180px;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.4) !important;
}

.user-dropdown-menu :deep(.ant-dropdown-menu-item) {
  padding: 10px 14px !important;
  border-radius: 8px !important;
  color: rgba(255, 255, 255, 0.85) !important;
  font-size: 14px !important;
  transition: all 0.2s ease;
}

.user-dropdown-menu :deep(.ant-dropdown-menu-item:hover) {
  background: rgba(6, 182, 212, 0.15) !important;
  color: #fff !important;
}

.user-dropdown-menu :deep(.ant-dropdown-menu-item-danger) {
  color: #ef4444 !important;
}

.user-dropdown-menu :deep(.ant-dropdown-menu-item-danger:hover) {
  background: rgba(239, 68, 68, 0.15) !important;
}

.user-dropdown-menu :deep(.ant-dropdown-menu-divider) {
  background: rgba(255, 255, 255, 0.08) !important;
  margin: 8px 0 !important;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.menu-icon {
  font-size: 16px;
  opacity: 0.7;
}

/* 登录注册按钮 */
.auth-link {
  text-decoration: none;
}

.login-btn,
.register-btn {
  height: 36px;
  padding: 0 20px;
  border-radius: 10px !important;
  font-weight: 500;
  transition: all 0.3s ease;
}

.login-btn {
  background: linear-gradient(135deg, #0ea5e9, #06b6d4) !important;
  border: none !important;
  box-shadow: 0 4px 16px rgba(6, 182, 212, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.2);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(6, 182, 212, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.25), 0 0 20px rgba(6, 182, 212, 0.4) !important;
}

.register-btn {
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(255, 255, 255, 0.15) !important;
  color: rgba(255, 255, 255, 0.9) !important;
}

.register-btn:hover {
  background: rgba(6, 182, 212, 0.15) !important;
  border-color: rgba(6, 182, 212, 0.35) !important;
  color: #fff !important;
}

/* 响应式 */
@media (max-width: 768px) {
  .header {
    padding: 0 16px;
    height: 60px;
  }

  .site-title {
    font-size: 16px;
  }

  .user-name {
    display: none;
  }

  .nav-menu :deep(.ant-menu-item) {
    padding: 0 10px !important;
    font-size: 13px;
  }

  .login-btn,
  .register-btn {
    height: 32px !important;
    padding: 0 14px !important;
    font-size: 13px !important;
  }
}
</style>
