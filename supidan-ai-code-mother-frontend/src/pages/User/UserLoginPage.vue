<template>
  <div class="user-login-wrapper">
    <div id="userLoginPage">
      <h2 class="title">鱼皮 AI 应用生成</h2>
      <div class="desc">不写一行代码，生成完整应用</div>
      <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit">
        <a-form-item name="userAccount" :rules="[{ required: true, message: '请输入账号' }]">
          <a-input v-model:value="formState.userAccount" placeholder="请输入账号" />
        </a-form-item>
        <a-form-item
          name="userPassword"
          :rules="[
            { required: true, message: '请输入密码' },
            { min: 8, message: '密码不能小于 8 位' },
          ]"
        >
          <a-input-password v-model:value="formState.userPassword" placeholder="请输入密码" />
        </a-form-item>
        <div class="tips">
          没有账号？
          <RouterLink to="/user/register">去注册</RouterLink>
        </div>
        <a-form-item>
          <a-button type="primary" html-type="submit" style="width: 100%">登录</a-button>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>
<script setup lang="ts">
import { useRouter } from 'vue-router'
import { userLogin } from '@/api/yonghuguanli'
import { message } from 'ant-design-vue'
import { reactive } from 'vue'
import { userLoginUserStore } from '@/stores/loginUser'

const router = useRouter()
const loginUserStore = userLoginUserStore()

const formState = reactive<API.UserLoginRequest>({
  userAccount: '',
  userPassword: '',
})

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: API.UserLoginRequest) => {
  const res = await userLogin(values)
  console.log('登录响应:', res.data)
  if (res.data.code === 0 && res.data.data) {
    console.log('登录成功，用户信息:', res.data.data)
    loginUserStore.setUserloginUser(res.data.data)
    console.log('store 更新后:', loginUserStore.loginUser)
    router.push({
      path: '/',
      replace: true,
    })
  } else {
    message.error('登录失败，' + res.data.message)
  }
}
</script>

<style scoped>
.user-login-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 112px);
  padding: 24px 0;
}

#userLoginPage {
  max-width: 360px;
  width: 100%;
  padding: 40px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.title {
  text-align: center;
  margin-bottom: 16px;
  color: #333;
  font-size: 24px;
}

.desc {
  text-align: center;
  color: #999;
  margin-bottom: 32px;
  font-size: 14px;
}

.tips {
  margin-bottom: 16px;
  color: #999;
  font-size: 13px;
  text-align: right;
}
</style>
