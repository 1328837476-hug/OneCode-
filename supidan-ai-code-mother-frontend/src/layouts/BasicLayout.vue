<script setup lang="ts">
import type { MenuProps } from 'ant-design-vue'
import { computed } from 'vue'
import { userLoginUserStore } from '@/stores/loginUser'

import GlobalFooter from '@/components/GlobalFooter.vue'
import GlobalHeader from '@/components/GlobalHeader.vue'

const loginUserStore = userLoginUserStore()
const loginUser = computed(() => loginUserStore.loginUser)

// 根据登录状态和角色动态生成菜单
const menuItems = computed(() => {
  const items: NonNullable<MenuProps['items']> = [
    { key: '/', label: '首页' },
  ]

  // 只有已登录且是管理员才显示管理菜单
  if (loginUser.value && loginUser.value.id && loginUser.value.userRole === 'admin') {
    items.push({ key: '/admin/UserManage', label: '用户管理' })
    items.push({ key: '/admin/AppManage', label: '应用管理' })
  }

  return items
})
</script>

<template>
  <a-layout class="basic-layout">
    <GlobalHeader :menu-items="menuItems" />

    <a-layout-content class="basic-layout__content">
      <RouterView />
    </a-layout-content>

    <GlobalFooter />
  </a-layout>
</template>

<style scoped>
.basic-layout {
  min-height: 100vh;
  background: transparent;
  display: flex;
  flex-direction: column;
}

.basic-layout__content {
  flex: 1 1 auto;
  padding: 0;
  display: flex;
  flex-direction: column;
}
</style>
