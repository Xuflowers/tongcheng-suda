<template>
  <AppLayout title="寄件人工作台" :subtitle="`${greeting}，今天想寄点什么？`">
    <div class="page-stack">
      <section class="hero">
        <div class="hero-copy">
          <span class="hero-eyebrow">同城即时配送 · 全程可追踪</span>
          <h2>同城寄件，<em>最快 30 分钟</em>送达</h2>
          <p>从地址簿带入取送件信息，试算费用后一键下单；支付完成即进入骑手抢单池，状态变化在订单里实时可见。</p>
          <div class="hero-actions">
            <el-button type="primary" size="large" @click="go('/sender/create')">立即下单</el-button>
            <el-button size="large" class="is-ghost" @click="go('/sender/orders')">查看我的订单</el-button>
          </div>
        </div>
        <div class="hero-metrics">
          <div class="hero-metric">
            <b>30<small>分钟</small></b>
            <span>平均送达</span>
          </div>
          <div class="hero-metric">
            <b>4<small>位</small></b>
            <span>签收码核销</span>
          </div>
          <div class="hero-metric">
            <b>24<small>h</small></b>
            <span>全天候接单</span>
          </div>
        </div>
      </section>

      <div class="stat-grid" v-loading="loading">
        <StatCard
          label="待支付"
          :value="counts.unpaid"
          unit="单"
          hint="支付后才进入骑手抢单池"
          tone="amber"
          :icon="Wallet"
          clickable
          @click="go('/sender/orders')"
        />
        <StatCard
          label="运输中"
          :value="counts.active"
          unit="单"
          hint="已接单与配送中的订单"
          tone="orange"
          :icon="Van"
          clickable
          @click="go('/sender/orders')"
        />
        <StatCard
          label="已完成"
          :value="counts.signed"
          unit="单"
          hint="收件人已凭签收码完成签收"
          tone="green"
          :icon="CircleCheck"
          clickable
          @click="go('/sender/orders')"
        />
      </div>

      <div class="home-grid">
        <section class="panel">
          <div class="panel-head">
            <div>
              <p class="panel-title">快捷入口</p>
              <p class="panel-sub">常用操作，一步直达</p>
            </div>
          </div>
          <div class="panel-body">
            <div class="quick-list">
              <div class="quick-item" @click="go('/sender/create')">
                <span class="quick-icon"><el-icon><CirclePlus /></el-icon></span>
                <div>
                  <b>立即下单</b>
                  <span>填写取送件信息并试算运费</span>
                </div>
              </div>
              <div class="quick-item" @click="go('/sender/orders')">
                <span class="quick-icon"><el-icon><Tickets /></el-icon></span>
                <div>
                  <b>我的订单</b>
                  <span>查看配送进度、支付与取消</span>
                </div>
              </div>
              <div class="quick-item" @click="go('/sender/address')">
                <span class="quick-icon"><el-icon><Location /></el-icon></span>
                <div>
                  <b>地址簿</b>
                  <span>维护常用取件与收件地址</span>
                </div>
              </div>
              <div class="quick-item" @click="go('/sender/orders')">
                <span class="quick-icon"><el-icon><Money /></el-icon></span>
                <div>
                  <b>支付与取消</b>
                  <span>待付款订单在订单列表内处理</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section class="panel" v-loading="loading">
          <div class="panel-head">
            <div>
              <p class="panel-title">最近订单</p>
              <p class="panel-sub">最新 4 条寄件记录</p>
            </div>
            <el-button link type="primary" @click="go('/sender/orders')">查看全部</el-button>
          </div>
          <div v-if="recent.length" class="list">
            <div v-for="order in recent" :key="order.id" class="list-row recent-row">
              <div class="list-row-main">
                <div class="row-between">
                  <span class="mono">{{ order.orderNo }}</span>
                  <StatusTag :status="order.status" />
                </div>
                <OrderRoute
                  class="recent-route"
                  :pickup="order.pickupAddress"
                  :delivery="order.deliveryAddress"
                />
              </div>
              <div class="list-row-extra">
                <span class="money">{{ money(order.totalFee) }}</span>
              </div>
            </div>
          </div>
          <div v-else class="empty-box">
            <span class="empty-icon"><el-icon><Tickets /></el-icon></span>
            <b>还没有寄件记录</b>
            <p>点击「立即下单」创建第一笔同城配送</p>
          </div>
        </section>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  CircleCheck,
  CirclePlus,
  Location,
  Money,
  Tickets,
  Van,
  Wallet
} from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatCard from '@/components/StatCard.vue'
import StatusTag from '@/components/StatusTag.vue'
import OrderRoute from '@/components/OrderRoute.vue'
import { listMyOrders } from '@/api/order'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const orders = ref([])
const loading = ref(false)

const greeting = computed(() => userStore.nickname || '您好')

const counts = computed(() => {
  const list = orders.value
  return {
    unpaid: list.filter((o) => o.payStatus === 'UNPAID' && !['CANCELLED', 'CLOSED'].includes(o.status)).length,
    active: list.filter((o) => ['ACCEPTED', 'DELIVERING'].includes(o.status)).length,
    signed: list.filter((o) => o.status === 'SIGNED').length
  }
})

const recent = computed(() => orders.value.slice(0, 4))

function money(value) {
  return Number(value || 0).toFixed(2)
}

function go(path) {
  router.push(path)
}

async function load() {
  loading.value = true
  try {
    const res = await listMyOrders({ page: 1, size: 50 })
    orders.value = res.data.list || []
  } catch (e) {
    orders.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.home-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 18px;
}

.quick-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.quick-list .quick-item {
  padding: 16px;
}

.recent-row {
  padding-left: 22px;
  padding-right: 22px;
}

.recent-route {
  margin-top: 8px;
}

@media (max-width: 1000px) {
  .home-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .quick-list {
    grid-template-columns: 1fr;
  }
}
</style>
