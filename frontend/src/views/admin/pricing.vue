<template>
  <AppLayout title="计价规则" subtitle="维护起步价、里程、超重与夜间加价参数">
    <div class="page-stack">
      <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="规则修改只影响此后创建的订单，已创建订单的配送费保持不变"
        description="订单在创建时按当时的计价规则定格金额，修改规则不会回溯历史订单。"
      />

      <div class="form-split">
        <section class="panel">
          <div class="panel-head">
            <div>
              <p class="panel-title">规则参数</p>
              <p class="panel-sub">四段计价：起步、里程、超重、夜间</p>
            </div>
            <span class="chip">单位：元 / 公里 / 公斤</span>
          </div>

          <div class="panel-body">
            <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
              <div class="form-section">
                <p class="section-title">
                  <span class="step">1</span>起步与里程
                  <small>距离按直线距离 × 1.3 估算</small>
                </p>
                <div class="field-grid three">
                  <el-form-item label="起步价（元）" prop="baseFee">
                    <el-input-number v-model="form.baseFee" :min="0" :precision="2" :step="0.5" :controls="false" class="full" />
                  </el-form-item>
                  <el-form-item label="起步里程（公里）" prop="baseDistance">
                    <el-input-number v-model="form.baseDistance" :min="0.01" :precision="2" :step="0.5" :controls="false" class="full" />
                  </el-form-item>
                  <el-form-item label="每公里单价（元）" prop="perKmFee">
                    <el-input-number v-model="form.perKmFee" :min="0" :precision="2" :step="0.5" :controls="false" class="full" />
                  </el-form-item>
                </div>
              </div>

              <div class="form-section">
                <p class="section-title">
                  <span class="step">2</span>重量
                  <small>超出免费重量的部分按公斤计费</small>
                </p>
                <div class="field-grid">
                  <el-form-item label="免费重量（公斤）" prop="freeWeight">
                    <el-input-number v-model="form.freeWeight" :min="0" :precision="2" :step="0.5" :controls="false" class="full" />
                  </el-form-item>
                  <el-form-item label="超重单价（元/公斤）" prop="perKgFee">
                    <el-input-number v-model="form.perKgFee" :min="0" :precision="2" :step="0.5" :controls="false" class="full" />
                  </el-form-item>
                </div>
              </div>

              <div class="form-section">
                <p class="section-title">
                  <span class="step">3</span>夜间加价
                  <small>跨越夜间时段的订单加收固定金额</small>
                </p>
                <div class="field-grid three">
                  <el-form-item label="夜间时段开始" prop="nightStart">
                    <el-time-picker
                      v-model="form.nightStart"
                      format="HH:mm"
                      value-format="HH:mm"
                      placeholder="开始时间"
                      class="full"
                    />
                  </el-form-item>
                  <el-form-item label="夜间时段结束" prop="nightEnd">
                    <el-time-picker
                      v-model="form.nightEnd"
                      format="HH:mm"
                      value-format="HH:mm"
                      placeholder="结束时间"
                      class="full"
                    />
                  </el-form-item>
                  <el-form-item label="夜间加价（元）" prop="nightFee">
                    <el-input-number v-model="form.nightFee" :min="0" :precision="2" :step="0.5" :controls="false" class="full" />
                  </el-form-item>
                </div>
              </div>
            </el-form>
          </div>
        </section>

        <aside class="sticky-side side-stack">
          <section class="panel">
            <div class="panel-head">
              <p class="panel-title">当前规则速览</p>
              <span class="chip brand">实时预览</span>
            </div>
            <div class="panel-body">
              <div class="kv-row">
                <span>起步价</span>
                <span>{{ money(form.baseFee) }} 元 / 含 {{ form.baseDistance }} km</span>
              </div>
              <div class="kv-row">
                <span>超出里程</span>
                <span>{{ money(form.perKmFee) }} 元 / km</span>
              </div>
              <div class="kv-row">
                <span>免费重量</span>
                <span>{{ form.freeWeight }} kg</span>
              </div>
              <div class="kv-row">
                <span>超重单价</span>
                <span>{{ money(form.perKgFee) }} 元 / kg</span>
              </div>
              <div class="kv-row">
                <span>夜间时段</span>
                <span>{{ form.nightStart }} - {{ form.nightEnd }}</span>
              </div>
              <div class="kv-row">
                <span>夜间加价</span>
                <span>{{ money(form.nightFee) }} 元</span>
              </div>
              <p v-if="updateTime" class="update-time">最近更新：{{ updateTime }}</p>
            </div>
          </section>

          <section class="panel">
            <div class="panel-body">
              <div class="side-actions">
                <el-button type="primary" size="large" :loading="saving" @click="submit">保存规则</el-button>
                <el-button :disabled="saving" @click="load">还原为已保存值</el-button>
              </div>
              <ul class="notice-list saved-notice">
                <li>保存后新订单立即按新规则计价。</li>
                <li>试算与下单落库共用同一套计价服务，不会出现两套价格。</li>
                <li>参数需为正数，夜间时段支持跨零点。</li>
              </ul>
            </div>
          </section>
        </aside>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import AppLayout from '@/components/AppLayout.vue'
import { getPricingRule, updatePricingRule } from '@/api/pricing'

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

function money(value) {
  return Number(value || 0).toFixed(2)
}

async function load() {
  loading.value = true
  try {
    applyRule((await getPricingRule()).data)
  } finally {
    loading.value = false
  }
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    applyRule((await updatePricingRule({ ...form })).data)
    ElMessage.success('计价规则已保存，仅对此后创建的订单生效')
  } finally {
    saving.value = false
  }
}

function applyRule(rule) {
  Object.assign(form, rule)
  updateTime.value = rule.updateTime || ''
}

onMounted(load)
</script>

<style scoped>
.field-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.field-grid.three {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.full {
  width: 100%;
}

.side-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.update-time {
  margin-top: 12px;
  font-size: 12px;
  color: var(--text-3);
}

.side-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.side-actions .el-button {
  width: 100%;
  height: 42px;
  margin-left: 0;
}

.saved-notice {
  margin-top: 18px;
}

@media (max-width: 640px) {
  .field-grid,
  .field-grid.three {
    grid-template-columns: 1fr;
  }
}
</style>
