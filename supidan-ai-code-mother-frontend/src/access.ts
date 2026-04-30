import { userLoginUserStore } from '@/stores/loginUser'
import router from '@/router'

// 是否为首次获取登录用户
let firstFetchLoginUser = true

/**
 * 全局权限校验
 */
router.beforeEach(async (to, from, next) => {
  console.log('路由守卫触发:', { from: from.path, to: to.path })

  const loginUserStore = userLoginUserStore()

  // 确保页面刷新，首次加载时，能够等后端返回用户信息后再校验权限
  if (firstFetchLoginUser) {
    try {
      console.log('首次加载，获取用户信息...')
      await loginUserStore.fetchLoginUser()
      console.log('获取用户信息完成:', loginUserStore.loginUser)
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
    firstFetchLoginUser = false
  }

  // 直接从 store 获取最新的 loginUser，而不是用局部变量缓存
  const loginUser = loginUserStore.loginUser
  console.log('当前登录用户:', loginUser)

  const toUrl = to.fullPath

  // 白名单路径（不需要登录即可访问）
  const whiteList = ['/user/login', '/user/register']

  // 如果在白名单中，直接放行
  if (whiteList.some((path) => toUrl.startsWith(path))) {
    console.log('白名单路径，直接放行:', toUrl)
    next()
    return
  }

  // 检查是否已登录
  if (!loginUser || !loginUser.id) {
    console.log('未登录，跳转到登录页')
    next(`/user/login?redirect=${to.fullPath}`)
    return
  }

  // 管理员路径校验
  if (toUrl.startsWith('/admin')) {
    if (loginUser.userRole !== 'admin') {
      console.log('非管理员访问管理页面，拦截')
      next(`/user/login?redirect=${to.fullPath}`)
      return
    }
  }

  console.log('校验通过，继续导航')
  next()
})
