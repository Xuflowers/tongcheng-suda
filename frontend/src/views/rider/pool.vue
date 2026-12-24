<template>
  <AppLayout title="抢单大厅" subtitle="只展示已支付且待接单的订单，先到先得">
    <div class="page-stack">
      <section class="panel">
        <div class="panel-head pool-head">
          <div class="chip-tabs">
            <button
              class="chip-tab"
              :class="{ 'is-active': sort === 'createTime' }"
              @click="changeSort('createTime')"
            >
              最新下单
            </button>
            <button
              class="chip-tab"
              :class="{ 'is-active': sort === 'distance' }"
              @click="changeSort('distance')"
            >
              距离最近
            </button>
          </div>
          <div class="pool-head-right">
            <span class="muted text-sm">当前 {{ total }} 单可抢</span>
            <el-button :loading="loading" @click="reload">刷新</el-button>
          </div>
        </div>

        <div class="panel-body" v-loading="loading">
          <div v-if="orders.length" class="order-grid">
            <article v-for="order in orders" :key="order.id" class="order-card">
              <div class="order-card-top">
                <div class="stack-6">
                  <span class="mono">{{ order.orderNo }}</span>
                  <span class="text-xs muted">下单 {{ formatTime(order.createTime) }}</span>
                </div>
                <span class="order-card-fee">{{ money(order.totalFee) }}</span>
              </div>

              <OrderRoute :pickup="order.pickupAddress" :delivery="order.deliveryAddress" />

              <div class="order-card-meta">
                <span class="chip">{{ order.itemType }}</span>
                <span class="chip">{{ order.itemWeight }} kg</span>
                <span class="chip brand">{{ order.distance }} km</span>
              </div>

              <div class="order-card-foot">
                <span class="text-xs muted">抢单后请尽快前往取件</span>
                <el-button type="primary" @click="grab(order)">抢这一单</el-button>
              </div>
            </article>
          </div>

          <div v-else-if="!loading" class="empty-box">
            <span class="empty-icon"><el-icon><Compass /></el-icon></span>
            <b>暂时没有可抢的订单</b>
            <p>订单需要已支付且处于待接单状态，稍后刷新再看看</p>
          </div>
        </div>

        <div class="panel-foot">
          <span class="muted text-sm">
            按{{ sort === 'distance' ? '距离' : '下单时间' }}排序 · 每页 {{ size }} 单
          </span>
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
  </AppLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Compass } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import OrderRoute from '@/components/OrderRoute.vue'
import { acceptOrder, fetchPool } from '@/api/riderOrder'

const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const sort = ref('createTime')
const loading = ref(false)

function money(value) {
  return Number(value || 0).toFixed(2)
}

function formatTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 16)
}

async function load() {
  loading.value = true
  try {
    const res = await fetchPool({ page: page.value, size: size.value, sort: sort.value })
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

function changeSort(value) {
  if (sort.value === value) return
  sort.value = value
  reload()
}

async function grab(order) {
  try {
    await acceptOrder(order.id)
    ElMessage.success('抢单成功，请尽快前往取件')
  } catch (e) {
    // 失败提示已由请求拦截器统一展示
  } finally {
    load()
  }
}

onMounted(load)
</script>

<style scoped>
.pool-head-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: none;
}

@media (max-width: 760px) {
  .pool-head {
    flex-direction: column;
    align-items: stretch;
  }

  .pool-head-right {
    justify-content: space-between;
  }
}
</style>
