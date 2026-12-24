<template>
  <div class="page-container">
    <el-page-header content="订单监控" @back="router.push('/admin')">
      <template #title>返回管理后台</template>
    </el-page-header>

    <el-card class="filter-card">
      <el-form :model="filters" inline>
        <el-form-item label="订单状态">
          <el-select v-model="filters.status" clearable placeholder="全部" class="status-select">
            <el-option v-for="(label, value) in STATUS_LABELS" :key="value" :label="label" :value="value" />
          </el-select>
        </el-form-item>
        <el-form-item label="寄件人手机号">
          <el-input v-model="filters.senderPhone" clearable placeholder="精确匹配" class="phone-input" />
        </el-form-item>
        <el-form-item label="骑手 ID">
          <el-input v-model="filters.riderId" clearable placeholder="骑手账号 ID" class="rider-input" />
        </el-form-item>
        <el-form-item label="下单日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            class="date-picker"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="search">查询</el-button>
          <el-button :disabled="loading" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="orderNo" label="订单号" width="140" />
        <el-table-column prop="senderPhone" label="寄件人手机号" width="140" />
        <el-table-column label="骑手" width="140">
          <template #default="{ row }">
            {{ row.riderName || (row.riderId ? `骑手 ${row.riderId}` : '未接单') }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">{{ statusLabel(row.status) }}</template>
        </el-table-column>
        <el-table-column label="支付" width="90">
          <template #default="{ row }">{{ payLabel(row.payStatus) }}</template>
        </el-table-column>
        <el-table-column label="配送费（元）" width="110">
          <template #default="{ row }">{{ Number(row.totalFee).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="pickupAddress" label="取件地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="送达地址" min-width="180" show-overflow-tooltip />
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        layout="total, prev, pager, next, sizes"
        :total="total"
        :current-page="page"
        :page-size="size"
        :page-sizes="[10, 20, 50]"
        @current-change="changePage"
        @size-change="changeSize"
      />
    </el-card>

    <el-drawer v-model="detailVisible" title="订单详情" size="560px">
      <div v-loading="detailLoading">
        <template v-if="detail">
          <el-descriptions title="订单与骑手" :column="2" border>
            <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">{{ statusLabel(detail.status) }}</el-descriptions-item>
            <el-descriptions-item label="寄件人手机号">{{ detail.senderPhone }}</el-descriptions-item>
            <el-descriptions-item label="骑手">{{ detail.riderName || '未接单' }}</el-descriptions-item>
            <el-descriptions-item label="支付状态">
              {{ payLabel(detail.payStatus) }}
            </el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ formatTime(detail.payTime) }}</el-descriptions-item>
            <el-descriptions-item label="取件地址" :span="2">{{ detail.pickupAddress }}</el-descriptions-item>
            <el-descriptions-item label="送达地址" :span="2">{{ detail.deliveryAddress }}</el-descriptions-item>
            <el-descriptions-item label="寄件联系人">
              {{ detail.pickupContactName }}（{{ detail.pickupContactPhone }}）
            </el-descriptions-item>
            <el-descriptions-item label="收件联系人">
              {{ detail.deliveryContactName }}（{{ detail.deliveryContactPhone }}）
            </el-descriptions-item>
            <el-descriptions-item label="物品类型">{{ detail.itemType }}</el-descriptions-item>
            <el-descriptions-item label="重量（公斤）">{{ detail.itemWeight }}</el-descriptions-item>
            <el-descriptions-item label="物品备注" :span="2">{{ detail.itemRemark || '无' }}</el-descriptions-item>
          </el-descriptions>

          <el-descriptions title="计价明细" :column="2" border class="detail-block">
            <el-descriptions-item label="里程（公里）">{{ detail.distance }}</el-descriptions-item>
            <el-descriptions-item label="起步价（元）">{{ detail.baseFee }}</el-descriptions-item>
            <el-descriptions-item label="里程费（元）">{{ detail.distanceFee }}</el-descriptions-item>
            <el-descriptions-item label="超重费（元）">{{ detail.weightFee }}</el-descriptions-item>
            <el-descriptions-item label="夜间加价（元）">{{ detail.nightFee }}</el-descriptions-item>
            <el-descriptions-item label="配送费合计（元）">{{ detail.totalFee }}</el-descriptions-item>
          </el-descriptions>

          <el-descriptions title="节点时间" :column="1" border class="detail-block">
            <el-descriptions-item label="下单时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="接单时间">{{ formatTime(detail.acceptTime) }}</el-descriptions-item>
            <el-descriptions-item label="取件时间">{{ formatTime(detail.pickupTime) }}</el-descriptions-item>
            <el-descriptions-item label="签收时间">{{ formatTime(detail.signTime) }}</el-descriptions-item>
            <el-descriptions-item label="取消/关闭时间">{{ formatTime(detail.finishTime) }}</el-descriptions-item>
            <el-descriptions-item label="取消原因">{{ detail.cancelReason || '无' }}</el-descriptions-item>
            <el-descriptions-item label="应退金额（元）">{{ detail.refundAmount }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchAdminOrderDetail, fetchAdminOrders } from '@/api/adminOrder'

const STATUS_LABELS = {
  WAITING_ACCEPT: '待接单',
  ACCEPTED: '已接单',
  DELIVERING: '配送中',
  SIGNED: '已签收',
  CANCELLED: '已取消',
  CLOSED: '已关闭'
}

const router = useRouter()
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

function statusLabel(status) {
  return STATUS_LABELS[status] || status
}

function payLabel(payStatus) {
  return payStatus === 'PAID' ? '已支付' : '未支付'
}

function formatTime(value) {
  return value ? value.replace('T', ' ') : '—'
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
    rows.value = res.data.list
    total.value = res.data.total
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
.filter-card { margin-top: 20px; }
.table-card { margin-top: 16px; }
.status-select { width: 130px; }
.phone-input, .rider-input { width: 150px; }
.date-picker { width: 260px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
.detail-block { margin-top: 20px; }
</style>
