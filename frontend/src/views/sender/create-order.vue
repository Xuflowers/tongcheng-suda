<template>
  <div class="page-container">
    <el-page-header content="立即下单" @back="$router.push('/sender')" />

    <el-card class="main-card">
      <el-alert
        v-if="pricingUnavailable"
        type="warning"
        show-icon
        :closable="false"
        title="计价服务尚未就绪"
        description="下单与试算依赖 #12 的计价服务，当前调用会返回 503。页面结构已就绪，服务合并后即可直接使用。"
        class="tip"
      />

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-divider content-position="left">取件信息</el-divider>
        <el-form-item label="取件地址">
          <el-select
            v-model="pickupAddressId"
            placeholder="从地址簿选择（可选）"
            clearable
            style="width: 320px"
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
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系人" prop="pickupContactName">
              <el-input v-model="form.pickupContactName" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="pickupContactPhone">
              <el-input v-model="form.pickupContactPhone" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="pickupAddress">
          <el-input v-model="form.pickupAddress" maxlength="200" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="经度" prop="pickupLongitude">
              <el-input-number v-model="form.pickupLongitude" :precision="6" :step="0.0001" :min="-180" :max="180" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="pickupLatitude">
              <el-input-number v-model="form.pickupLatitude" :precision="6" :step="0.0001" :min="-90" :max="90" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">送达信息</el-divider>
        <el-form-item label="送达地址">
          <el-select
            v-model="deliveryAddressId"
            placeholder="从地址簿选择（可选）"
            clearable
            style="width: 320px"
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
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系人" prop="deliveryContactName">
              <el-input v-model="form.deliveryContactName" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="deliveryContactPhone">
              <el-input v-model="form.deliveryContactPhone" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="deliveryAddress">
          <el-input v-model="form.deliveryAddress" maxlength="200" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="经度" prop="deliveryLongitude">
              <el-input-number v-model="form.deliveryLongitude" :precision="6" :step="0.0001" :min="-180" :max="180" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="deliveryLatitude">
              <el-input-number v-model="form.deliveryLatitude" :precision="6" :step="0.0001" :min="-90" :max="90" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">物品信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="物品类型" prop="itemType">
              <el-select v-model="form.itemType" placeholder="请选择" style="width: 100%">
                <el-option v-for="t in ITEM_TYPES" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="重量(kg)" prop="itemWeight">
              <el-input-number v-model="form.itemWeight" :precision="1" :step="0.5" :min="0.1" :max="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.itemRemark" type="textarea" :rows="2" maxlength="500" show-word-limit />
        </el-form-item>

        <el-form-item>
          <el-button :loading="quoting" @click="handleQuote">试算费用</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交订单</el-button>
        </el-form-item>
      </el-form>

      <el-card v-if="quote" class="quote-card" shadow="never">
        <div class="quote-row"><span>估算里程</span><strong>{{ quote.distance }} km</strong></div>
        <div class="quote-row"><span>起步价</span><span>￥{{ quote.baseFee }}</span></div>
        <div class="quote-row"><span>里程费</span><span>￥{{ quote.distanceFee }}</span></div>
        <div class="quote-row"><span>超重费</span><span>￥{{ quote.weightFee }}</span></div>
        <div class="quote-row"><span>夜间费</span><span>￥{{ quote.nightFee }}</span></div>
        <el-divider />
        <div class="quote-row total"><span>合计</span><strong>￥{{ quote.totalFee }}</strong></div>
      </el-card>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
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
      `订单号：${res.data.orderNo}<br/>签收码：<b style="font-size:20px;color:#e6a23c">${res.data.signCode}</b><br/>请把签收码告知收件人，骑手送达时凭码核销。`,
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
.main-card {
  margin-top: 16px;
}

.tip {
  margin-bottom: 16px;
}

.quote-card {
  max-width: 420px;
  background: #fafafa;
}

.quote-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  color: #606266;
}

.quote-row.total {
  font-size: 16px;
  color: #303133;
}
</style>
