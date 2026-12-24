<template>
  <div class="page-container">
    <el-page-header content="历史订单" @back="router.push('/rider')">
      <template #title>返回骑手工作台</template>
    </el-page-header>

    <el-card class="history-card">
      <div class="toolbar">
        <span class="toolbar-title">已签收订单</span>
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
      <el-alert
        type="info"
        :closable="false"
        title="已取消与已关闭订单在骑手抢单前终结，不归属任何骑手，因此不在历史订单中展示"
        class="toolbar-alert"
      />

      <el-table v-loading="loading" :data="orders" empty-text="暂无已签收订单">
        <el-table-column prop="orderNo" label="订单号" width="140" />
        <el-table-column prop="pickupAddress" label="取件地址" min-width="170" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="送达地址" min-width="170" show-overflow-tooltip />
        <el-table-column label="配送费（元）" width="110">
          <template #default="{ row }">{{ Number(row.totalFee).toFixed(2) }}</template>
        </el-table-column>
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
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="sizes, prev, pager, next, total"
        class="pager"
        @current-change="load"
        @size-change="reload"
      />
    </el-card>

    <rider-order-detail-drawer v-model="detailVisible" :detail="detail" :loading="detailLoading" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchMyOrders, fetchRiderOrderDetail } from '@/api/riderOrder'
import RiderOrderDetailDrawer from '@/components/RiderOrderDetailDrawer.vue'

const router = useRouter()
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

function formatTime(value) {
  return value ? value.replace('T', ' ') : '—'
}

async function load() {
  loading.value = true
  try {
    const res = await fetchMyOrders('SIGNED', page.value, size.value)
    orders.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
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

onMounted(load)
</script>

<style scoped>
.history-card { margin-top: 20px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.toolbar-title { font-size: 15px; color: #303133; }
.toolbar-alert { margin-bottom: 12px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
