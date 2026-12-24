<template>
  <div class="page-container">
    <el-page-header content="取件与送达" @back="router.push('/rider')">
      <template #title>返回骑手工作台</template>
    </el-page-header>

    <el-card class="delivery-card">
      <div class="toolbar">
        <el-alert
          type="info"
          :closable="false"
          title="取件后订单进入配送中；送达时请向收件人索取 4 位签收码"
        />
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>

      <el-table v-loading="loading" :data="orders" empty-text="当前没有待处理的配送订单">
        <el-table-column prop="orderNo" label="订单号" width="140" />
        <el-table-column prop="pickupAddress" label="取件地址" min-width="170" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="送达地址" min-width="170" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'DELIVERING' ? 'warning' : 'primary'">
              {{ row.status === 'DELIVERING' ? '配送中' : '已接单' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalFee" label="配送费(元)" width="110" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
            <template v-if="row.status === 'ACCEPTED'">
              <el-button type="primary" size="small" @click="pickUp(row)">确认取件</el-button>
              <el-button type="danger" size="small" plain @click="abandon(row)">放弃接单</el-button>
            </template>
            <el-button v-else type="success" size="small" @click="openSign(row)">确认送达</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="signVisible" title="确认送达" width="360px">
      <el-form label-width="80px">
        <el-form-item label="签收码">
          <el-input v-model="signCode" maxlength="4" placeholder="请输入收件人提供的 4 位签收码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="signVisible = false">取消</el-button>
        <el-button type="primary" :loading="signing" @click="submitSign">确认送达</el-button>
      </template>
    </el-dialog>

    <rider-order-detail-drawer v-model="detailVisible" :detail="detail" :loading="detailLoading" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { abandonOrder, fetchMyOrders, fetchRiderOrderDetail, pickUpOrder, signOrder } from '@/api/riderOrder'
import RiderOrderDetailDrawer from '@/components/RiderOrderDetailDrawer.vue'

const router = useRouter()
const orders = ref([])
const loading = ref(false)
const signVisible = ref(false)
const signing = ref(false)
const signCode = ref('')
const signingOrder = ref(null)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

async function openDetail(id) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = (await fetchRiderOrderDetail(id)).data
  } finally {
    detailLoading.value = false
  }
}

async function load() {
  loading.value = true
  try {
    const res = await fetchMyOrders()
    orders.value = res.data.list
  } finally {
    loading.value = false
  }
}

async function pickUp(order) {
  try {
    await pickUpOrder(order.id)
    ElMessage.success('已确认取件，订单进入配送中')
  } catch (e) {
    // 失败提示已由请求拦截器统一展示
  } finally {
    load()
  }
}

async function abandon(order) {
  try {
    await ElMessageBox.confirm('放弃后订单将退回抢单池，并计一次违约，确定放弃？', '放弃接单', {
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await abandonOrder(order.id)
    ElMessage.success('已放弃接单，订单退回抢单池')
  } catch (e) {
    // 失败提示已由请求拦截器统一展示
  } finally {
    load()
  }
}

function openSign(order) {
  signingOrder.value = order
  signCode.value = ''
  signVisible.value = true
}

async function submitSign() {
  if (!/^\d{4}$/.test(signCode.value)) {
    ElMessage.warning('签收码为 4 位数字')
    return
  }
  signing.value = true
  try {
    await signOrder(signingOrder.value.id, signCode.value)
    ElMessage.success('签收完成')
    signVisible.value = false
    load()
  } finally {
    signing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.delivery-card { margin-top: 20px; }
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.toolbar .el-alert { flex: 1; margin-right: 16px; }
</style>
