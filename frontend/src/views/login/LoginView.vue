<template>
  <div class="login-shell">
    <div class="login-panel">
      <div class="panel-left">
        <div class="eyebrow">Spring Boot + Vue</div>
        <h1>商品后台管理系统</h1>
        <p>覆盖商品、订单、用户、系统设置和经营数据看板的后台项目模板。</p>
      </div>
      <div class="panel-right">
        <el-form :model="form" @submit.prevent="handleLogin">
          <h2>欢迎登录</h2>
          <el-form-item>
            <el-input v-model="form.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-button type="primary" class="login-btn" @click="handleLogin">登录</el-button>
          <div class="login-tip">默认账号：`admin` / 密码：`admin123`</div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { loginApi } from '../../api/auth'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  username: 'admin',
  password: 'admin123'
})

const handleLogin = async () => {
  const data = await loginApi(form)
  userStore.setLogin(data)
  ElMessage.success('登录成功')
  router.push('/dashboard')
}
</script>

<style scoped lang="scss">
.login-shell {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-panel {
  width: min(1080px, 100%);
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(14px);
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.12);
}

.panel-left {
  padding: 56px;
  color: #fff;
  background: linear-gradient(135deg, #134e4a 0%, #0f766e 50%, #14b8a6 100%);
}

.panel-left h1 {
  font-size: 42px;
  margin: 18px 0;
}

.panel-left p {
  line-height: 1.7;
  opacity: 0.92;
}

.eyebrow {
  display: inline-block;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.15);
}

.panel-right {
  padding: 56px;
  display: flex;
  align-items: center;
}

.panel-right :deep(.el-form) {
  width: 100%;
}

.panel-right h2 {
  margin: 0 0 24px;
}

.login-btn {
  width: 100%;
  height: 44px;
}

.login-tip {
  margin-top: 16px;
  color: var(--text-sub);
}

@media (max-width: 900px) {
  .login-panel {
    grid-template-columns: 1fr;
  }
}
</style>
