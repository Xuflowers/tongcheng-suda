<template>
  <AppLayout title="我的配送" subtitle="确认取件、放弃接单与送达签收">
    <div class="page-stack">
      <div class="stat-grid">
        <StatCard
          label="待取件"
          :value="counts.accepted"
          unit="单"
          hint="已接单，请尽快到达取件地址"
          tone="amber"
          :icon="Clock"
        />
        <StatCard
          label="配送中"
          :value="counts.delivering"
          unit="单"
          hint="已取件，正在送往收件人"
          tone="orange"
          :icon="Van"
        />
        <StatCard
          label="在途合计"
          :value="orders.length"
          unit="单"
          hint="当前账号名下未完成的配送"
          tone="blue"
          :icon="Box"
        />
      </div>

      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">
              配送任务
              <small>{{ orders.length }} 单</small>
            </p>
            <p class="panel-sub">送达时请向收件人索取 4 位签收码，核对无误后再确认</p>
          </div>
          <el-button :loading="loading" @click="load">刷新</el-button>
        </div>

        <div class="panel-body" v-loading="loading">
          <div v-if="orders.length" class="order-grid">
            <article v-for="order in orders" :key="order.id" class="order-card">
              <div class="order-card-top">
                <div class="stack-6">
                  <span class="mono">{{ order.orderNo }}</span>
                  <span class="text-xs muted">下单 {{ formatTime(order.createTime) }}</span>
                </div>
                <StatusTag :status="order.status" />
              </div>

              <OrderRoute :pickup="order.pickupAddress" :delivery="order.deliveryAddress" />

              <div class="order-card-meta">
                <span class="chip">{{ order.itemType }}</span>
                <span class="chip">{{ order.itemWeight }} kg</span>
                <span class="chip brand">配送费 {{ money(order.totalFee) }} 元</span>
              </div>

              <div class="order-card-foot">
                <el-button link type="primary" @click="openDetail(order.id)">配送详情</el-button>
                <div class="foot-actions">
                  <template v-if="order.status === 'ACCEPTED'">
                    <el-button plain @click="abandon(order)">放弃接单</el-button>
                    <el-button type="primary" @click="pickUp(order)">确认取件</el-button>
                  </template>
                  <el-button v-else type="primary" @click="openSign(order)">确认送达</el-button>
                </div>
              </div>
            </article>
          </div>

          <div v-else-if="!loading" class="empty-box">
            <span class="empty-icon"><el-icon><Van /></el-icon></span>
            <b>当前没有待处理的配送</b>
            <p>去抢单大厅接一单，接单后会出现在这里</p>
          </div>
        </div>
      </section>
    </div>

    <el-dialog v-model="signVisible" title="确认送达" width="400px" append-to-body>
      <div class="sign-modal-top">
        <span class="sign-modal-icon"><el-icon><Key /></el-icon></span>
        <div>
          <b>向收件人索取签收码</b>
          <p>签收码为 4 位数字，核对一致后才能完成签收</p>
        </div>
      </div>
      <el-input
        v-model="signCode"
        maxlength="4"
        placeholder="输入 4 位签收码"
        class="sign-input"
        @keyup.enter="submitSign"
      />
      <template #footer>
        <el-button @click="signVisible = false">取消</el-button>
        <el-button type="primary" :loading="signing" @click="submitSign">确认送达</el-button>
      </template>
    </el-dialog>

    <rider-order-detail-drawer v-model="detailVisible" :detail="detail" :loading="detailLoading" />
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Box, Clock, Key, Van } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatCard from '@/components/StatCard.vue'
import StatusTag from '@/components/StatusTag.vue'
import OrderRoute from '@/components/OrderRoute.vue'
import RiderOrderDetailDrawer from '@/components/RiderOrderDetailDrawer.vue'
import {
  abandonOrder,
  fetchMyOrders,
  fetchRiderOrderDetail,
  pickUpOrder,
  signOrder
} from '@/api/riderOrder'

const orders = ref([])
const loading = ref(false)
const signVisible = ref(false)
const signing = ref(false)
const signCode = ref('')
const signingOrder = ref(null)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const counts = computed(() => ({
  accepted: orders.value.filter((o) => o.status === 'ACCEPTED').length,
  delivering: orders.value.filter((o) => o.status === 'DELIVERING').length
}))

function money(value) {
  return Number(value || 0).toFixed(2)
}

function formatTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 16)
}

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
    orders.value = res.data.list || []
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
.foot-actions {
  display: flex;
  gap: 8px;
}

.foot-actions .el-button + .el-button {
  margin-left: 0;
}

.sign-modal-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.sign-modal-icon {
  width: 42px;
  height: 42px;
  flex: none;
  border-radius: 12px;
  display: grid;
  place-items: center;
  font-size: 20px;
  color: var(--brand-600);
  background: var(--brand-50);
}

.sign-modal-top b {
  display: block;
  font-size: 14px;
}

.sign-modal-top p {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-3);
}

.sign-input :deep(.el-input__wrapper) {
  height: 58px;
  background: #fafbfd;
  border: 1px dashed var(--brand-200);
}

.sign-input :deep(.el-input__inner) {
  height: 50px;
  text-align: center;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 26px;
  letter-spacing: 12px;
  font-weight: 700;
  color: var(--brand-600);
}
</style>
