<template>
  <div class="page-container">
    <el-page-header content="计价规则维护" @back="router.push('/admin')">
      <template #title>返回管理后台</template>
    </el-page-header>

    <el-card v-loading="loading" class="rule-card">
      <el-alert
        type="warning"
        :closable="false"
        title="规则修改只影响此后创建的订单，已创建订单的配送费保持不变"
      />

      <el-form ref="formRef" :model="form" :rules="rules" label-width="140px" class="rule-form">
        <el-divider content-position="left">起步与里程</el-divider>
        <el-form-item label="起步价（元）" prop="baseFee">
          <el-input-number v-model="form.baseFee" :min="0" :precision="2" :step="0.5" />
        </el-form-item>
        <el-form-item label="起步里程（公里）" prop="baseDistance">
          <el-input-number v-model="form.baseDistance" :min="0.01" :precision="2" :step="0.5" />
        </el-form-item>
        <el-form-item label="每公里单价（元）" prop="perKmFee">
          <el-input-number v-model="form.perKmFee" :min="0" :precision="2" :step="0.5" />
        </el-form-item>

        <el-divider content-position="left">重量</el-divider>
        <el-form-item label="免费重量（公斤）" prop="freeWeight">
          <el-input-number v-model="form.freeWeight" :min="0" :precision="2" :step="0.5" />
        </el-form-item>
        <el-form-item label="超重单价（元/公斤）" prop="perKgFee">
          <el-input-number v-model="form.perKgFee" :min="0" :precision="2" :step="0.5" />
        </el-form-item>

        <el-divider content-position="left">夜间加价</el-divider>
        <el-form-item label="夜间时段" prop="nightStart">
          <el-time-picker
            v-model="form.nightStart"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="开始时间"
            class="time-picker"
          />
          <span class="time-separator">至</span>
          <el-time-picker
            v-model="form.nightEnd"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="结束时间"
            class="time-picker"
          />
        </el-form-item>
        <el-form-item label="夜间加价（元）" prop="nightFee">
          <el-input-number v-model="form.nightFee" :min="0" :precision="2" :step="0.5" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="submit">保存规则</el-button>
          <el-button :disabled="saving" @click="load">还原</el-button>
        </el-form-item>
      </el-form>

      <p v-if="updateTime" class="update-time">最近更新：{{ updateTime }}</p>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPricingRule, updatePricingRule } from '@/api/pricing'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const saving = ref(false)
const updateTime = ref('')

const form = reactive({
  baseFee: 0,
  baseDistance: 0,
  perKmFee: 0,
  freeWeight: 0,
  perKgFee: 0,
  nightStart: '22:00',
  nightEnd: '06:00',
  nightFee: 0
})

const rules = {
  baseFee: [{ required: true, message: '请填写起步价', trigger: 'blur' }],
  baseDistance: [{ required: true, message: '请填写起步里程', trigger: 'blur' }],
  perKmFee: [{ required: true, message: '请填写每公里单价', trigger: 'blur' }],
  freeWeight: [{ required: true, message: '请填写免费重量', trigger: 'blur' }],
  perKgFee: [{ required: true, message: '请填写超重单价', trigger: 'blur' }],
  nightStart: [{ required: true, message: '请选择夜间时段开始时间', trigger: 'change' }],
  nightEnd: [{ required: true, message: '请选择夜间时段结束时间', trigger: 'change' }],
  nightFee: [{ required: true, message: '请填写夜间加价', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await getPricingRule()
    Object.assign(form, res.data)
    updateTime.value = res.data.updateTime || ''
  } finally {
    loading.value = false
  }
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const res = await updatePricingRule({ ...form })
    Object.assign(form, res.data)
    updateTime.value = res.data.updateTime || ''
    ElMessage.success('计价规则已保存，仅对此后创建的订单生效')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.rule-card { margin-top: 20px; max-width: 760px; }
.rule-form { margin-top: 20px; }
.time-picker { width: 150px; }
.time-separator { margin: 0 10px; color: #909399; }
.update-time { margin-top: 10px; color: #909399; font-size: 13px; }
</style>
