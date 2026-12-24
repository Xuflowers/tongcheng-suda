<template>
  <AppLayout title="订单监控" subtitle="按状态、寄件人、骑手与时间范围检索全量订单">
    <div class="page-stack">
      <section class="panel">
        <div class="panel-body">
          <el-form :model="filters" inline class="filter-bar" @submit.prevent>
            <el-form-item label="订单状态">
              <el-select v-model="filters.status" clearable placeholder="全部" class="w-150">
                <el-option v-for="(label, value) in STATUS_LABELS" :key="value" :label="label" :value="value" />
              </el-select>
            </el-form-item>
            <el-form-item label="寄件人手机号">
              <el-input v-model="filters.senderPhone" clearable placeholder="精确匹配" class="w-170" />
            </el-form-item>
            <el-form-item label="骑手 ID">
              <el-input v-model="filters.riderId" clearable placeholder="骑手账号 ID" class="w-150" />
            </el-form-item>
            <el-form-item label="下单日期">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                value-format="YYYY-MM-DD"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                class="w-260"
              />
            </el-form-item>
            <el-form-item class="filter-actions">
              <el-button type="primary" :loading="loading" @click="search">查询</el-button>
              <el-button :disabled="loading" @click="reset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </section>

      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">
              订单列表
              <small>{{ total }} 单</small>
            </p>
            <p class="panel-sub">状态流转由接单、取件与签收动作驱动</p>
          </div>
          <el-button :loading="loading" @click="load">刷新</el-button>
        </div>

        <el-table :data="rows" v-loading="loading">
          <el-table-column label="订单" width="190">
            <template #default="{ row }">
              <div class="stack-6">
                <span class="mono">{{ row.orderNo }}</span>
                <span class="text-xs muted">{{ formatTime(row.createTime) }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="senderPhone" label="寄件人" width="132" />

          <el-table-column label="骑手" width="150">
            <template #default="{ row }">
              <div v-if="row.riderName" class="rider-cell">
                <span class="avatar mini">{{ row.riderName.slice(0, 1) }}</span>
                <span>{{ row.riderName }}</span>
              </div>
              <span v-else-if="row.riderId" class="chip">骑手 {{ row.riderId }}</span>
              <span v-else class="muted text-sm">待接单</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="110" align="center">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>

          <el-table-column label="支付" width="102" align="center">
            <template #default="{ row }">
              <StatusTag kind="pay" :status="row.payStatus" />
            </template>
          </el-table-column>

          <el-table-column label="配送费" width="104" align="right">
            <template #default="{ row }">
              <span class="money">{{ money(row.totalFee) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="路线" min-width="300">
            <template #default="{ row }">
              <OrderRoute :pickup="row.pickupAddress" :delivery="row.deliveryAddress" />
            </template>
          </el-table-column>

          <el-table-column label="操作" width="90" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-box">
              <span class="empty-icon"><el-icon><Monitor /></el-icon></span>
              <b>没有符合条件的订单</b>
              <p>调整筛选条件后重新查询</p>
            </div>
          </template>
        </el-table>

        <div class="panel-foot">
          <span class="muted text-sm">当前第 {{ page }} 页，每页 {{ size }} 条</span>
          <el-pagination
            layout="total, prev, pager, next, sizes"
            :total="total"
            :current-page="page"
            :page-size="size"
            :page-sizes="[10, 20, 50]"
            @current-change="changePage"
            @size-change="changeSize"
          />
        </div>
      </section>
    </div>

    <el-drawer v-model="detailVisible" size="580px" append-to-body>
      <template #header>
        <div class="drawer-title">
          订单详情
          <StatusTag v-if="detail" :status="detail.status" />
        </div>
      </template>

      <div v-loading="detailLoading">
        <template v-if="detail">
          <div class="detail-hero">
            <div class="stack-6">
              <span class="mono">{{ detail.orderNo }}</span>
              <span class="text-xs muted">
                {{ payLabel(detail.payStatus) }} · {{ formatTime(detail.payTime) }}
              </span>
            </div>
            <b class="money detail-fee">{{ money(detail.totalFee) }}</b>
          </div>

          <section class="detail-section">
            <p class="detail-section-title">状态轨迹</p>
            <el-timeline>
              <el-timeline-item :timestamp="formatTime(detail.createTime)" color="#ffb480">
                寄件人下单
              </el-timeline-item>
              <el-timeline-item
                v-if="detail.acceptTime"
                :timestamp="formatTime(detail.acceptTime)"
                color="#ff6a00"
              >
                {{ detail.riderName || '骑手' }} 接单
              </el-timeline-item>
              <el-timeline-item
                v-if="detail.pickupTime"
                :timestamp="formatTime(detail.pickupTime)"
                color="#f79009"
              >
                确认取件，开始配送
              </el-timeline-item>
              <el-timeline-item
                v-if="detail.signTime"
                :timestamp="formatTime(detail.signTime)"
                color="#12b76a"
              >
                收件人签收，订单完成
              </el-timeline-item>
              <el-timeline-item
                v-if="detail.finishTime && (detail.status === 'CANCELLED' || detail.status === 'CLOSED')"
                :timestamp="formatTime(detail.finishTime)"
                color="#98a2b3"
              >
                {{ detail.status === 'CANCELLED' ? '寄件人取消订单' : '超时未接单，系统关闭' }}
              </el-timeline-item>
            </el-timeline>
          </section>

          <section class="detail-section">
            <p class="detail-section-title">寄送双方</p>
            <div class="info-grid">
              <div class="info-cell">
                <span>寄件人手机号</span>
                <b>{{ detail.senderPhone }}</b>
              </div>
              <div class="info-cell">
                <span>骑手</span>
                <b>{{ detail.riderName || '待接单' }}</b>
              </div>
              <div class="info-cell">
                <span>寄件联系人</span>
                <b>{{ detail.pickupContactName }} · {{ detail.pickupContactPhone }}</b>
              </div>
              <div class="info-cell">
                <span>收件联系人</span>
                <b>{{ detail.deliveryContactName }} · {{ detail.deliveryContactPhone }}</b>
              </div>
            </div>
          </section>

          <section class="detail-section">
            <p class="detail-section-title">物品与费用</p>
            <div class="info-grid">
              <div class="info-cell">
                <span>物品类型</span>
                <b>{{ detail.itemType }}</b>
              </div>
              <div class="info-cell">
                <span>重量</span>
                <b>{{ detail.itemWeight }} kg</b>
              </div>
              <div class="info-cell full">
                <span>物品备注</span>
                <b>{{ detail.itemRemark || '无' }}</b>
              </div>
            </div>

            <div class="fee-table fee-block">
              <div class="kv-row"><span>估算里程</span><span>{{ detail.distance }} km</span></div>
              <div class="kv-row"><span>起步价</span><span>{{ money(detail.baseFee) }}</span></div>
              <div class="kv-row"><span>里程费</span><span>{{ money(detail.distanceFee) }}</span></div>
              <div class="kv-row"><span>超重费</span><span>{{ money(detail.weightFee) }}</span></div>
              <div class="kv-row"><span>夜间加价</span><span>{{ money(detail.nightFee) }}</span></div>
              <div class="kv-row total"><span>配送费合计</span><span class="money">{{ money(detail.totalFee) }}</span></div>
            </div>
          </section>

          <section v-if="detail.cancelReason || Number(detail.refundAmount) > 0" class="detail-section">
            <p class="detail-section-title">取消信息</p>
            <div class="info-grid">
              <div class="info-cell full">
                <span>取消原因</span>
                <b>{{ detail.cancelReason || '未填写' }}</b>
              </div>
              <div class="info-cell">
                <span>应退金额</span>
                <b>{{ money(detail.refundAmount) }} 元</b>
              </div>
              <div class="info-cell">
                <span>完成时间</span>
                <b>{{ formatTime(detail.finishTime) }}</b>
              </div>
            </div>
          </section>
        </template>
      </div>
    </el-drawer>
  </AppLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Monitor } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatusTag from '@/components/StatusTag.vue'
import OrderRoute from '@/components/OrderRoute.vue'
import { fetchAdminOrderDetail, fetchAdminOrders } from '@/api/adminOrder'

const STATUS_LABELS = {
  WAITING_ACCEPT: '待接单',
  ACCEPTED: '已接单',
  DELIVERING: '配送中',
  SIGNED: '已签收',
  CANCELLED: '已取消',
  CLOSED: '已关闭'
}

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const dateRange = ref([])
const filters = reactive({ status: '', senderPhone: '', riderId: '' })

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

function money(value) {
  return Number(value || 0).toFixed(2)
}

function payLabel(payStatus) {
  return payStatus === 'PAID' ? '已支付' : '未支付'
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ') : '—'
}

function queryParams() {
  const params = { page: page.value, size: size.value }
  if (filters.status) params.status = filters.status
  if (filters.senderPhone) params.senderPhone = filters.senderPhone.trim()
  if (filters.riderId) params.riderId = filters.riderId.trim()
  if (dateRange.value?.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  return params
}

async function load() {
  loading.value = true
  try {
    const res = await fetchAdminOrders(queryParams())
    rows.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

function reset() {
  filters.status = ''
  filters.senderPhone = ''
  filters.riderId = ''
  dateRange.value = []
  search()
}

function changePage(value) {
  page.value = value
  load()
}

function changeSize(value) {
  size.value = value
  page.value = 1
  load()
}

async function openDetail(id) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = (await fetchAdminOrderDetail(id)).data
  } finally {
    detailLoading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.w-150 {
  width: 150px;
}

.w-170 {
  width: 170px;
}

.w-260 {
  width: 260px;
}

.filter-actions {
  margin-left: auto;
}

.rider-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.avatar.mini {
  width: 26px;
  height: 26px;
  font-size: 11px;
}

.detail-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 15px 18px;
  border-radius: 14px;
  background: #fafbfd;
  border: 1px solid var(--line);
}

.detail-fee {
  font-size: 24px;
}

.fee-block {
  margin-top: 12px;
}

@media (max-width: 760px) {
  .filter-actions {
    margin-left: 0;
  }

  .w-150,
  .w-170,
  .w-260 {
    width: 100%;
  }
}
</style>
