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
        <h1>加入同城速送<br /><em>开始接单</em>或寄件</h1>
        <p>寄件人注册后即可下单；骑手注册后需通过平台审核，并开启接单开关，才会进入抢单池。</p>
        <div class="auth-points">
          <div class="auth-point"><i>01</i>手机号即账号，注册后立刻可以下单</div>
          <div class="auth-point"><i>02</i>骑手填写实名信息与健康证号，等待审核</div>
          <div class="auth-point"><i>03</i>审核通过与接单开关同时满足，才能抢单</div>
        </div>
      </div>

      <div class="auth-foot">
        <span>福州 · 同城即时配送</span>
        <span>Java EE 企业级应用开发</span>
      </div>
    </section>

    <section class="auth-panel">
      <div class="auth-form wide">
        <h2 class="auth-form-title">创建账号</h2>
        <p class="auth-form-sub">选择身份后填写对应信息，几分钟即可完成</p>

        <el-tabs v-model="activeTab" class="auth-tabs">
          <el-tab-pane label="寄件人注册" name="sender">
            <el-form ref="senderRef" :model="senderForm" :rules="senderRules" label-position="top">
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="senderForm.phone" maxlength="11" placeholder="请输入 11 位手机号" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="senderForm.password" type="password" show-password placeholder="6~20 位" />
              </el-form-item>
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="senderForm.nickname" maxlength="20" placeholder="选填，默认取手机号后四位" />
              </el-form-item>
              <el-button type="primary" class="auth-submit" :loading="loading" @click="submitSender">
                注 册
              </el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="骑手注册" name="rider">
            <el-form ref="riderRef" :model="riderForm" :rules="riderRules" label-position="top">
              <div class="form-pair">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="riderForm.phone" maxlength="11" placeholder="请输入 11 位手机号" />
                </el-form-item>
                <el-form-item label="密码" prop="password">
                  <el-input v-model="riderForm.password" type="password" show-password placeholder="6~20 位" />
                </el-form-item>
              </div>
              <div class="form-pair">
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="riderForm.realName" maxlength="20" placeholder="与身份证一致" />
                </el-form-item>
                <el-form-item label="身份证号" prop="idCard">
                  <el-input v-model="riderForm.idCard" maxlength="18" placeholder="18 位身份证号" />
                </el-form-item>
              </div>
              <el-form-item label="健康证号" prop="healthCertNo">
                <el-input v-model="riderForm.healthCertNo" maxlength="50" placeholder="选填" />
              </el-form-item>
              <el-alert
                type="info"
                :closable="false"
                show-icon
                title="骑手注册后需平台审核通过，并开启接单开关后才能抢单"
                class="rider-tip"
              />
              <el-button type="primary" class="auth-submit" :loading="loading" @click="submitRider">
                提交审核
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>

        <div class="auth-links">
          <span>已有账号？</span>
          <a @click="toLogin">直接登录</a>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lightning } from '@element-plus/icons-vue'
import { registerRider, registerSender } from '@/api/auth'

const router = useRouter()
const route = useRoute()
const activeTab = ref(route.query.role === 'rider' ? 'rider' : 'sender')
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
.form-pair {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 14px;
}

.rider-tip {
  margin-bottom: 18px;
}

@media (max-width: 560px) {
  .form-pair {
    grid-template-columns: 1fr;
  }
}
</style>
