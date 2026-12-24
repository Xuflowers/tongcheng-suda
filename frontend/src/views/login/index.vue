<template>
  <div class="auth">
    <section class="auth-visual">
      <div class="auth-brand">
        <span class="brand-mark">
          <el-icon :size="24"><Lightning /></el-icon>
        </span>
        <div>
          <b>同城速送</b>
          <span>INSTANT DELIVERY</span>
        </div>
      </div>

      <div class="auth-hero">
        <h1>同城即送<br /><em>30 分钟</em>送达全城</h1>
        <p>下单、支付、抢单、取件、签收，一条链路跑通同城即时配送的全部环节。</p>
        <div class="auth-points">
          <div class="auth-point"><i>01</i>地址簿一键带入，下单只要半分钟</div>
          <div class="auth-point"><i>02</i>骑手抢单接单，订单状态全程可追踪</div>
          <div class="auth-point"><i>03</i>4 位签收码当面核销，交付有凭据</div>
        </div>
      </div>

      <div class="auth-foot">
        <span>福州 · 同城即时配送</span>
        <span>Java EE 企业级应用开发</span>
      </div>
    </section>

    <section class="auth-panel">
      <div class="auth-form">
        <h2 class="auth-form-title">欢迎回来</h2>
        <p class="auth-form-sub">登录后进入你的寄件 / 骑手 / 管理空间</p>

        <el-form
          :model="form"
          :rules="rules"
          ref="formRef"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Iphone" maxlength="11" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="auth-submit" :loading="loading" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="auth-links">
          <span>还没有账号？</span>
          <a @click="router.push('/register')">注册寄件人</a>
          <span>·</span>
          <a @click="goRiderRegister">注册骑手</a>
        </div>

        <div class="auth-demo">
          <b>演示账号</b><br />
          寄件人 13900000001 · 骑手 13900000002 · 管理员 13900000000<br />
          统一密码 <b>123456</b>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Iphone, Lightning, Lock } from '@element-plus/icons-vue'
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

function goRiderRegister() {
  router.push({ path: '/register', query: { role: 'rider' } })
}
</script>
