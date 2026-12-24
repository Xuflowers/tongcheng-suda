<template>
  <div class="register-page">
    <el-card class="register-card">
      <div class="brand">
        <h1>同城速送</h1>
        <p>注册账号</p>
      </div>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="寄件人注册" name="sender">
          <el-form ref="senderRef" :model="senderForm" :rules="senderRules" label-width="80px">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="senderForm.phone" maxlength="11" placeholder="请输入 11 位手机号" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="senderForm.password" type="password" show-password placeholder="6~20 位" />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="senderForm.nickname" maxlength="20" placeholder="选填，默认取手机号后四位" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="submitSender">注 册</el-button>
              <el-button @click="toLogin">已有账号，去登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="骑手注册" name="rider">
          <el-form ref="riderRef" :model="riderForm" :rules="riderRules" label-width="80px">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="riderForm.phone" maxlength="11" placeholder="请输入 11 位手机号" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="riderForm.password" type="password" show-password placeholder="6~20 位" />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="riderForm.realName" maxlength="20" placeholder="与身份证一致" />
            </el-form-item>
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="riderForm.idCard" maxlength="18" placeholder="18 位身份证号" />
            </el-form-item>
            <el-form-item label="健康证号" prop="healthCertNo">
              <el-input v-model="riderForm.healthCertNo" maxlength="50" placeholder="选填" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="submitRider">提交审核</el-button>
              <el-button @click="toLogin">已有账号，去登录</el-button>
            </el-form-item>
            <el-alert
              type="info"
              :closable="false"
              title="骑手注册后需平台审核通过，并开启接单开关后才能抢单"
            />
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerRider, registerSender } from '@/api/auth'

const router = useRouter()
const activeTab = ref('sender')
const loading = ref(false)
const senderRef = ref()
const riderRef = ref()

const senderForm = reactive({ phone: '', password: '', nickname: '' })
const riderForm = reactive({ phone: '', password: '', realName: '', idCard: '', healthCertNo: '' })

const phoneRule = [
  { required: true, message: '请输入手机号', trigger: 'blur' },
  { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
]
const passwordRule = [
  { required: true, message: '请输入密码', trigger: 'blur' },
  { min: 6, max: 20, message: '密码长度需为 6~20 位', trigger: 'blur' }
]

const senderRules = { phone: phoneRule, password: passwordRule }
const riderRules = {
  phone: phoneRule,
  password: passwordRule,
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur' }
  ]
}

async function submitSender() {
  await senderRef.value.validate()
  loading.value = true
  try {
    await registerSender(senderForm)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}

async function submitRider() {
  await riderRef.value.validate()
  loading.value = true
  try {
    await registerRider(riderForm)
    ElMessage.success('提交成功，请等待平台审核')
    router.push('/login')
  } finally {
    loading.value = false
  }
}

function toLogin() {
  router.push('/login')
}
</script>

<style scoped>
.register-page {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f6feb 0%, #4aa3ff 100%);
  padding: 40px 0;
}

.register-card {
  width: 480px;
  border-radius: 12px;
  padding: 12px 20px 20px;
}

.brand {
  text-align: center;
  margin-bottom: 12px;
}

.brand h1 {
  font-size: 26px;
  color: #1f6feb;
  letter-spacing: 4px;
}

.brand p {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}
</style>
