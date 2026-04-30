import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getLoginUser, userLogout } from '@/api/yonghuguanli.ts'

export const userLoginUserStore = defineStore('loginUser', () => {
  //默认值
  const loginUser = ref<API.LoginUserVO>({
    userName: '未登录',
  })

  // 获取登录用户信息
  async function fetchLoginUser() {
    const res = await getLoginUser()
    if (res.data.code === 0 && res.data.data) {
      loginUser.value = res.data.data
    }
  }

  //更新登录用户信息
  function setUserloginUser(newLoginUser: any) {
    console.log('setUserloginUser 被调用, newLoginUser:', newLoginUser)
    loginUser.value = newLoginUser
    console.log('loginUser 更新后:', loginUser.value)
  }

  // 退出登录
  async function logout() {
    await userLogout()
    loginUser.value = { userName: '未登录' }
  }

  return { loginUser, setUserloginUser, fetchLoginUser, logout }
})
