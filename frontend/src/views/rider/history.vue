<template>
  <AppLayout title="历史订单" subtitle="已签收订单与配送费明细">
    <div class="page-stack">
      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">
              已签收订单
              <small>{{ total }} 单</small>
            </p>
            <p class="panel-sub">已取消与已关闭订单在骑手抢单前终结，不归属任何骑手，因此不在历史订单中展示</p>
          </div>
          <el-button :loading="loading" @click="load">刷新</el-button>
        </div>

        <el-table :data="orders" v-loading="loading">
          <el-table-column label="订单" width="200">
            <template #default="{ row }">
              <div class="stack-6">
                <span class="mono">{{ row.orderNo }}</span>
                <span class="text-xs muted">{{ formatTime(row.createTime) }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="路线" min-width="330">
            <template #default="{ row }">
              <OrderRoute :pickup="row.pickupAddress" :delivery="row.deliveryAddress" />
            </template>
          </el-table-column>

          <el-table-column label="物品" width="130">
            <template #default="{ row }">
              <div class="stack-6">
                <span>{{ row.itemType }}</span>
                <span class="text-xs muted">{{ row.itemWeight }} kg</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="配送费" width="110" align="right">
            <template #default="{ row }">
              <span class="money">{{ money(row.totalFee) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="110" align="center">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>

          <el-table-column label="操作" width="96" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-box">
              <span class="empty-icon"><el-icon><List /></el-icon></span>
              <b>还没有已签收订单</b>
              <p>完成第一笔配送后，订单会归档到这里</p>
            </div>
          </template>
        </el-table>

        <div class="panel-foot">
          <span class="muted text-sm">仅统计已签收订单的配送费</span>
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="size"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="sizes, prev, pager, next"
            @current-change="load"
            @size-change="reload"
          />
        </div>
      </section>
    </div>

    <rider-order-detail-drawer v-model="detailVisible" :detail="detail" :loading="detailLoading" />
  </AppLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { List } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatusTag from '@/components/StatusTag.vue'
import OrderRoute from '@/components/OrderRoute.vue'
import RiderOrderDetailDrawer from '@/components/RiderOrderDetailDrawer.vue'
import { fetchMyOrders, fetchRiderOrderDetail } from '@/api/riderOrder'

const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

function money(value) {
  return Number(value || 0).toFixed(2)
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ') : '—'
}

async function load() {
  loading.value = true
  try {
    const res = await fetchMyOrders('SIGNED', page.value, size.value)
    orders.value = res.data.list || []
    total.value = res.data.total || 0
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
