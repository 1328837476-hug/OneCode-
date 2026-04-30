import { createRouter, createWebHistory } from 'vue-router'
import UserLoginPage from '@/pages/User/UserLoginPage.vue'
import UserRegisterPage from '@/pages/User/UserRegisterPage.vue'
import UserManagePage from '@/pages/admin/UserManagePage.vue'
import AppManagePage from '@/pages/admin/AppManagePage.vue'
import HomePage from '@/pages/HomePage.vue'
import AppChatPage from '@/pages/AppChatPage.vue'
import AppEditPage from '@/pages/AppEditPage.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: '首页',
      component: HomePage,
    },
    {
      path: '/user/login',
      name: '用户登录',
      component: UserLoginPage,
    },
    {
      path: '/user/register',
      name: '用户注册',
      component: UserRegisterPage,
    },
    {
      path: '/admin/UserManage',
      name: '用户管理',
      component: UserManagePage,
    },
    {
      path: '/admin/AppManage',
      name: '应用管理',
      component: AppManagePage,
    },
    {
      path: '/app/chat/:appId',
      name: '应用对话',
      component: AppChatPage,
    },
    {
      path: '/app/edit/:appId',
      name: '编辑应用',
      component: AppEditPage,
    },
  ],
})

export default router
