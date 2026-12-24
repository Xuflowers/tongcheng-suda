<template>
  <AppLayout title="立即下单" subtitle="填写取件、送达与物品信息，先试算再提交">
    <div class="page-stack">
      <el-alert
        v-if="pricingUnavailable"
        type="warning"
        show-icon
        :closable="false"
        title="计价服务尚未就绪"
        description="下单与试算依赖 #12 的计价服务，当前调用会返回 503。页面结构已就绪，服务合并后即可直接使用。"
      />

      <div class="form-split">
        <section class="panel">
          <div class="panel-head">
            <div>
              <p class="panel-title">配送信息</p>
              <p class="panel-sub">标 * 为必填；从地址簿选择可自动带入联系人、电话与经纬度</p>
            </div>
            <span class="chip">同城即时配送</span>
          </div>

          <div class="panel-body">
            <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
              <div class="form-section">
                <p class="section-title">
                  <span class="step">1</span>取件信息
                  <small>物品从哪里取</small>
                </p>

                <el-form-item label="从地址簿选择">
                  <el-select
                    v-model="pickupAddressId"
                    placeholder="选择常用地址（可选）"
                    clearable
                    style="width: 100%"
                    @change="(id) => fillFromAddress(id, 'pickup')"
                  >
                    <el-option
                      v-for="a in addresses"
                      :key="a.id"
                      :label="`${a.contactName}｜${a.detailAddress}`"
                      :value="a.id"
                    />
                  </el-select>
                </el-form-item>

                <div class="field-grid">
                  <el-form-item label="联系人" prop="pickupContactName">
                    <el-input v-model="form.pickupContactName" maxlength="50" placeholder="寄件联系人" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="pickupContactPhone">
                    <el-input v-model="form.pickupContactPhone" maxlength="11" placeholder="11 位手机号" />
                  </el-form-item>
                </div>

                <el-form-item label="详细地址" prop="pickupAddress">
                  <el-input v-model="form.pickupAddress" maxlength="200" placeholder="填写门牌号与楼层" />
                </el-form-item>

                <div class="field-grid">
                  <el-form-item label="经度" prop="pickupLongitude">
                    <el-input-number
                      v-model="form.pickupLongitude"
                      :precision="6"
                      :step="0.0001"
                      :min="-180"
                      :max="180"
                      :controls="false"
                      style="width: 100%"
                    />
                  </el-form-item>
                  <el-form-item label="纬度" prop="pickupLatitude">
                    <el-input-number
                      v-model="form.pickupLatitude"
                      :precision="6"
                      :step="0.0001"
                      :min="-90"
                      :max="90"
                      :controls="false"
                      style="width: 100%"
                    />
                  </el-form-item>
                </div>
              </div>

              <div class="form-section">
                <p class="section-title">
                  <span class="step">2</span>送达信息
                  <small>物品送到哪里</small>
                </p>

                <el-form-item label="从地址簿选择">
                  <el-select
                    v-model="deliveryAddressId"
                    placeholder="选择常用地址（可选）"
                    clearable
                    style="width: 100%"
                    @change="(id) => fillFromAddress(id, 'delivery')"
                  >
                    <el-option
                      v-for="a in addresses"
                      :key="a.id"
                      :label="`${a.contactName}｜${a.detailAddress}`"
                      :value="a.id"
                    />
                  </el-select>
                </el-form-item>

                <div class="field-grid">
                  <el-form-item label="联系人" prop="deliveryContactName">
                    <el-input v-model="form.deliveryContactName" maxlength="50" placeholder="收件联系人" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="deliveryContactPhone">
                    <el-input v-model="form.deliveryContactPhone" maxlength="11" placeholder="11 位手机号" />
                  </el-form-item>
                </div>

                <el-form-item label="详细地址" prop="deliveryAddress">
                  <el-input v-model="form.deliveryAddress" maxlength="200" placeholder="填写门牌号与楼层" />
                </el-form-item>

                <div class="field-grid">
                  <el-form-item label="经度" prop="deliveryLongitude">
                    <el-input-number
                      v-model="form.deliveryLongitude"
                      :precision="6"
                      :step="0.0001"
                      :min="-180"
                      :max="180"
                      :controls="false"
                      style="width: 100%"
                    />
                  </el-form-item>
                  <el-form-item label="纬度" prop="deliveryLatitude">
                    <el-input-number
                      v-model="form.deliveryLatitude"
                      :precision="6"
                      :step="0.0001"
                      :min="-90"
                      :max="90"
                      :controls="false"
                      style="width: 100%"
                    />
                  </el-form-item>
                </div>
              </div>

              <div class="form-section">
                <p class="section-title">
                  <span class="step">3</span>物品信息
                  <small>重量影响超重费</small>
                </p>

                <div class="field-grid">
                  <el-form-item label="物品类型" prop="itemType">
                    <el-select v-model="form.itemType" placeholder="请选择" style="width: 100%">
                      <el-option v-for="t in ITEM_TYPES" :key="t" :label="t" :value="t" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="重量（kg）" prop="itemWeight">
                    <el-input-number
                      v-model="form.itemWeight"
                      :precision="1"
                      :step="0.5"
                      :min="0.1"
                      :max="100"
                      :controls="false"
                      style="width: 100%"
                    />
                  </el-form-item>
                </div>

                <el-form-item label="备注">
                  <el-input
                    v-model="form.itemRemark"
                    type="textarea"
                    :rows="2"
                    maxlength="500"
                    show-word-limit
                    placeholder="易碎、怕压、需要冷藏等说明"
                  />
                </el-form-item>
              </div>
            </el-form>
          </div>
        </section>

        <aside class="sticky-side side-stack">
          <div class="panel">
            <div class="panel-head">
              <p class="panel-title">费用预估</p>
              <span class="chip brand">按下单时计价</span>
            </div>
            <div class="panel-body">
              <template v-if="quote">
                <div class="kv-row"><span>估算里程</span><span>{{ quote.distance }} km</span></div>
                <div class="kv-row"><span>起步价</span><span>{{ money(quote.baseFee) }}</span></div>
                <div class="kv-row"><span>里程费</span><span>{{ money(quote.distanceFee) }}</span></div>
                <div class="kv-row"><span>超重费</span><span>{{ money(quote.weightFee) }}</span></div>
                <div class="kv-row"><span>夜间加价</span><span>{{ money(quote.nightFee) }}</span></div>
                <div class="summary-total">
                  <span class="muted text-sm">合计</span>
                  <b>{{ money(quote.totalFee) }}</b>
                </div>
              </template>

              <div v-else class="quote-empty">
                <span class="empty-icon"><el-icon><Money /></el-icon></span>
                <b>尚未试算</b>
                <p>填好取送件地址后点击「试算费用」，价格以提交时为准</p>
              </div>

              <div class="side-actions">
                <el-button :loading="quoting" @click="handleQuote">试算费用</el-button>
                <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
                  提交订单
                </el-button>
              </div>
            </div>
          </div>

          <div class="panel">
            <div class="panel-body">
              <p class="section-title">下单须知</p>
              <ul class="notice-list">
                <li>下单成功后生成 4 位签收码，请告知收件人，骑手送达时核对。</li>
                <li>地址与物品信息按下单时快照保存，之后修改地址簿不影响历史订单。</li>
                <li>待接单超过 30 分钟仍无骑手接单，订单由系统自动关闭。</li>
                <li>只有已支付且处于待接单的订单才会进入骑手抢单池。</li>
              </ul>
            </div>
          </div>
        </aside>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { Money } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import { listAddresses } from '@/api/address'
import { createOrder, quoteOrder } from '@/api/order'

const ITEM_TYPES = ['文件票据', '食品生鲜', '鲜花蛋糕', '数码产品', '衣物鞋包', '其他']

const router = useRouter()
const formRef = ref()
const addresses = ref([])
const quote = ref(null)
const quoting = ref(false)
const submitting = ref(false)
const pricingUnavailable = ref(false)
const pickupAddressId = ref(null)
const deliveryAddressId = ref(null)

const form = reactive({
  pickupContactName: '',
  pickupContactPhone: '',
  pickupAddress: '',
  pickupLongitude: null,
  pickupLatitude: null,
  deliveryContactName: '',
  deliveryContactPhone: '',
  deliveryAddress: '',
  deliveryLongitude: null,
  deliveryLatitude: null,
  itemType: '',
  itemWeight: 1,
  itemRemark: ''
})

const rules = {
  pickupContactName: [{ required: true, message: '请填写取件联系人', trigger: 'blur' }],
  pickupContactPhone: [
    { required: true, message: '请填写取件联系电话', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '联系电话格式不正确', trigger: 'blur' }
  ],
  pickupAddress: [{ required: true, message: '请填写取件地址', trigger: 'blur' }],
  pickupLongitude: [{ required: true, message: '请填写取件经度', trigger: 'change' }],
  pickupLatitude: [{ required: true, message: '请填写取件纬度', trigger: 'change' }],
  deliveryContactName: [{ required: true, message: '请填写收件联系人', trigger: 'blur' }],
  deliveryContactPhone: [
    { required: true, message: '请填写收件联系电话', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '联系电话格式不正确', trigger: 'blur' }
  ],
  deliveryAddress: [{ required: true, message: '请填写送达地址', trigger: 'blur' }],
  deliveryLongitude: [{ required: true, message: '请填写送达经度', trigger: 'change' }],
  deliveryLatitude: [{ required: true, message: '请填写送达纬度', trigger: 'change' }],
  itemType: [{ required: true, message: '请选择物品类型', trigger: 'change' }],
  itemWeight: [{ required: true, message: '请填写物品重量', trigger: 'change' }]
}

function money(value) {
  return Number(value || 0).toFixed(2)
}

function fillFromAddress(id, target) {
  if (!id) {
    return
  }
  const address = addresses.value.find((a) => a.id === id)
  if (!address) {
    return
  }
  form[`${target}ContactName`] = address.contactName
  form[`${target}ContactPhone`] = address.contactPhone
  form[`${target}Address`] = address.detailAddress
  form[`${target}Longitude`] = Number(address.longitude)
  form[`${target}Latitude`] = Number(address.latitude)
}

function quotePayload() {
  return {
    pickupLongitude: form.pickupLongitude,
    pickupLatitude: form.pickupLatitude,
    deliveryLongitude: form.deliveryLongitude,
    deliveryLatitude: form.deliveryLatitude,
    itemWeight: form.itemWeight
  }
}

async function handleQuote() {
  quoting.value = true
  try {
    const res = await quoteOrder(quotePayload())
    quote.value = res.data
  } catch (e) {
    // 计价服务未就绪时后端返回 503，提示已由 axios 拦截器统一弹出
    pricingUnavailable.value = true
  } finally {
    quoting.value = false
  }
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const res = await createOrder({ ...form })
    await ElMessageBox.alert(
      `订单号：${res.data.orderNo}<br/>签收码：<b style="font-size:20px;color:#ff6a00">${res.data.signCode}</b><br/>请把签收码告知收件人，骑手送达时凭码核销。`,
      '下单成功',
      { dangerouslyUseHTMLString: true, confirmButtonText: '去支付' }
    )
    router.push('/sender/orders')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  const res = await listAddresses()
  addresses.value = res.data || []
})
</script>

<style scoped>
.field-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.side-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.quote-empty {
  padding: 26px 12px 20px;
  text-align: center;
  color: var(--text-3);
}

.quote-empty .empty-icon {
  width: 48px;
  height: 48px;
  margin: 0 auto 12px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-size: 22px;
  color: var(--brand-500);
  background: var(--brand-50);
}

.quote-empty b {
  display: block;
  font-size: 13.5px;
  color: var(--text-2);
}

.quote-empty p {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.6;
}

.side-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 18px;
}

.side-actions .el-button {
  width: 100%;
  height: 42px;
  margin-left: 0;
}

@media (max-width: 640px) {
  .field-grid {
    grid-template-columns: 1fr;
  }
}
</style>
