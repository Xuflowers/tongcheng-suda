<template>
  <AppLayout title="我的订单" subtitle="按状态筛选订单，查看费用明细、支付或取消">
    <div class="page-stack">
      <section class="panel">
        <div class="panel-head order-toolbar">
          <div class="chip-tabs">
            <button
              v-for="tab in TABS"
              :key="tab.value || 'all'"
              class="chip-tab"
              :class="{ 'is-active': query.status === tab.value }"
              @click="selectStatus(tab.value)"
            >
              {{ tab.label }}
            </button>
          </div>
          <div class="order-toolbar-right">
            <span class="muted text-sm">共 {{ total }} 单</span>
            <el-button :loading="loading" @click="loadData">刷新</el-button>
          </div>
        </div>

        <el-table :data="rows" v-loading="loading" class="order-table">
          <el-table-column label="订单" width="200">
            <template #default="{ row }">
              <div class="stack-6">
                <span class="mono">{{ row.orderNo }}</span>
                <span class="text-xs muted">{{ row.createTime }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="路线" min-width="320">
            <template #default="{ row }">
              <OrderRoute :pickup="row.pickupAddress" :delivery="row.deliveryAddress" />
            </template>
          </el-table-column>

          <el-table-column label="物品" width="118">
            <template #default="{ row }">
              <div class="stack-6">
                <span>{{ row.itemType }}</span>
                <span class="text-xs muted">{{ row.itemWeight }} kg</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="配送费" width="108" align="right">
            <template #default="{ row }">
              <span class="money">{{ money(row.totalFee) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="支付" width="104" align="center">
            <template #default="{ row }">
              <StatusTag kind="pay" :status="row.payStatus" />
            </template>
          </el-table-column>

          <el-table-column label="状态" width="110" align="center">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>

          <el-table-column label="操作" width="176" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button v-if="row.payStatus === 'UNPAID'" link type="success" @click="handlePay(row)">
                支付
              </el-button>
              <el-button
                v-if="row.status === 'WAITING_ACCEPT'"
                link
                type="danger"
                @click="handleCancel(row)"
              >
                取消
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-box">
              <span class="empty-icon"><el-icon><Tickets /></el-icon></span>
              <b>这个状态下还没有订单</b>
              <p>切换筛选条件，或去下单页创建一笔配送</p>
            </div>
          </template>
        </el-table>

        <div class="panel-foot table-foot">
          <span class="muted text-sm">仅展示当前账号的寄件订单</span>
          <el-pagination
            layout="total, prev, pager, next"
            :total="total"
            :page-size="query.size"
            :current-page="query.page"
            @current-change="handlePageChange"
          />
        </div>
      </section>
    </div>

    <el-drawer v-model="drawerVisible" size="560px" append-to-body>
      <template #header>
        <div class="drawer-title">
          订单详情
          <StatusTag v-if="detail" :status="detail.status" />
        </div>
      </template>

      <div v-if="detail" class="detail">
        <div class="detail-hero">
          <OrderRoute :pickup="detail.pickupAddress" :delivery="detail.deliveryAddress" />
          <div class="detail-amount">
            <span class="text-xs muted">配送费</span>
            <b class="money">{{ money(detail.totalFee) }}</b>
          </div>
        </div>

        <div class="detail-section">
          <p class="detail-section-title">寄送信息</p>
          <div class="info-grid">
            <div class="info-cell">
              <span>寄件人</span>
              <b>{{ detail.pickupContactName }} · {{ detail.pickupContactPhone }}</b>
            </div>
            <div class="info-cell">
              <span>收件人</span>
              <b>{{ detail.deliveryContactName }} · {{ detail.deliveryContactPhone }}</b>
            </div>
            <div class="info-cell full">
              <span>物品</span>
              <b>
                {{ detail.itemType }} / {{ detail.itemWeight }} kg
                <template v-if="detail.itemRemark">（{{ detail.itemRemark }}）</template>
              </b>
            </div>
            <div class="info-cell">
              <span>骑手</span>
              <b>{{ detail.riderName ? `${detail.riderName} ${detail.riderPhone || ''}` : '等待骑手接单' }}</b>
            </div>
            <div class="info-cell">
              <span>下单时间</span>
              <b>{{ detail.createTime }}</b>
            </div>
          </div>
        </div>

        <div v-if="detail.signCode" class="detail-section">
          <div class="sign-box">
            <div>
              <span class="sign-label">签收码 · 请告知收件人，骑手送达时核对</span>
              <span class="sign-code">{{ detail.signCode }}</span>
            </div>
            <el-icon :size="26" color="#ff9a3d"><Key /></el-icon>
          </div>
        </div>

        <div class="detail-section">
          <p class="detail-section-title">费用明细</p>
          <div class="fee-table">
            <div class="kv-row"><span>估算里程</span><span>{{ detail.distance }} km</span></div>
            <div class="kv-row"><span>起步价</span><span>{{ money(detail.baseFee) }}</span></div>
            <div class="kv-row"><span>里程费</span><span>{{ money(detail.distanceFee) }}</span></div>
            <div class="kv-row"><span>超重费</span><span>{{ money(detail.weightFee) }}</span></div>
            <div class="kv-row"><span>夜间加价</span><span>{{ money(detail.nightFee) }}</span></div>
            <div class="kv-row total"><span>合计</span><span class="money">{{ money(detail.totalFee) }}</span></div>
          </div>
        </div>

        <div class="drawer-actions">
          <el-button
            v-if="detail.payStatus === 'UNPAID'"
            type="primary"
            size="large"
            @click="handlePay(detail)"
          >
            立即支付
          </el-button>
          <el-button
            v-if="detail.status === 'WAITING_ACCEPT'"
            size="large"
            @click="handleCancel(detail)"
          >
            取消订单
          </el-button>
        </div>
      </div>
    </el-drawer>
  </AppLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Key, Tickets } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatusTag from '@/components/StatusTag.vue'
import OrderRoute from '@/components/OrderRoute.vue'
import { cancelOrder, getOrderDetail, listMyOrders, payOrder } from '@/api/order'

const TABS = [
  { label: '全部', value: '' },
  { label: '待接单', value: 'WAITING_ACCEPT' },
  { label: '已接单', value: 'ACCEPTED' },
  { label: '配送中', value: 'DELIVERING' },
  { label: '已签收', value: 'SIGNED' },
  { label: '已取消', value: 'CANCELLED' },
  { label: '已关闭', value: 'CLOSED' }
]

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const drawerVisible = ref(false)
const detail = ref(null)

const query = reactive({ status: '', page: 1, size: 10 })

function money(value) {
  return Number(value || 0).toFixed(2)
}

async function loadData() {
  loading.value = true
  try {
    const res = await listMyOrders({ ...query, status: query.status || undefined })
    rows.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function selectStatus(value) {
  query.status = value
  query.page = 1
  loadData()
}

function handlePageChange(page) {
  query.page = page
  loadData()
}

async function openDetail(row) {
  detail.value = await getOrderDetail(row.id).then((res) => res.data)
  drawerVisible.value = true
}

async function handlePay(row) {
  await ElMessageBox.confirm(`确认支付 ￥${money(row.totalFee)}？`, '模拟支付', { type: 'warning' })
  await payOrder(row.id)
  ElMessage.success('支付成功，订单已进入抢单池')
  await loadData()
  if (drawerVisible.value && detail.value) {
    detail.value = (await getOrderDetail(row.id)).data
  }
}

async function handleCancel(row) {
  const { value } = await ElMessageBox.prompt('请填写取消原因（选填）', '取消订单', {
    confirmButtonText: '确认取消',
    inputPlaceholder: '例如：临时不需要了'
  })
  await cancelOrder(row.id, value)
  ElMessage.success('订单已取消')
  drawerVisible.value = false
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.order-toolbar {
  align-items: flex-start;
}

.order-toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: none;
}

.order-table {
  margin-top: 4px;
}

.table-foot {
  border-top: 1px solid var(--line-soft);
}

.detail-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 16px 18px;
  border-radius: 14px;
  background: #fafbfd;
  border: 1px solid var(--line);
}

.detail-hero .route-stack {
  flex: 1;
}

.detail-amount {
  flex: none;
  text-align: right;
}

.detail-amount b {
  display: block;
  margin-top: 4px;
  font-size: 22px;
}

.drawer-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.drawer-actions .el-button {
  flex: 1;
}

@media (max-width: 760px) {
  .order-toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .order-toolbar-right {
    justify-content: space-between;
  }
}
</style>
