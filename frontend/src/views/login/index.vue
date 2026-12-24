<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="brand">
        <h1>同城速送</h1>
        <p>即时 · 安全 · 便捷</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" size="large" @keyup.enter="handleLogin">
        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" :prefix-icon="Iphone" maxlength="11" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="footer-links">
        <el-link type="primary" :underline="false" @click="router.push('/register')">注册寄件账号</el-link>
        <el-divider direction="vertical" />
        <el-link type="primary" :underline="false" @click="router.push('/register')">注册成为骑手</el-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Iphone, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ phone: '', password: '' })

const rules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const homeOf = { USER: '/sender', RIDER: '/rider', ADMIN: '/admin' }

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await login(form)
    userStore.setLogin(res.data)
    ElMessage.success('登录成功')
    router.push(homeOf[res.data.role] || '/sender')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f6feb 0%, #4aa3ff 100%);
}

.login-card {
  width: 400px;
  border-radius: 12px;
  padding: 12px 20px 20px;
}

.brand {
  text-align: center;
  margin-bottom: 24px;
}

.brand h1 {
  font-size: 28px;
  color: #1f6feb;
  letter-spacing: 4px;
}

.brand p {
  margin-top: 8px;
  color: #909399;
  font-size: 13px;
  letter-spacing: 2px;
}

.login-btn {
  width: 100%;
  letter-spacing: 8px;
}

.footer-links {
  text-align: center;
}
</style>
