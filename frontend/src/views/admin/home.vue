<template>
  <AppLayout title="运营总览" :subtitle="`${todayText} · 平台当日数据与运营入口`">
    <div class="page-stack">
      <div class="stat-grid" v-loading="loading">
        <StatCard
          label="当日订单量"
          :value="overview.orderCount ?? '—'"
          unit="单"
          hint="按下单时间归属当日"
          tone="orange"
          :icon="Tickets"
        />
        <StatCard
          label="当日已签收"
          :value="overview.signedCount ?? '—'"
          unit="单"
          hint="收件人已凭签收码完成"
          tone="green"
          :icon="CircleCheck"
        />
        <StatCard
          label="当日完成率"
          :value="completionRateText"
          hint="已签收 / 当日创建"
          tone="blue"
          :icon="TrendCharts"
        />
        <StatCard
          label="当日配送费总额"
          :value="signedFeeText"
          unit="元"
          hint="只统计已签收订单"
          tone="amber"
          :icon="Money"
        />
      </div>

      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">运营模块</p>
            <p class="panel-sub">订单监控、骑手审核、计价规则与统计报表</p>
          </div>
          <el-button link type="primary" @click="router.push('/admin/stats')">查看统计报表</el-button>
        </div>
        <div class="panel-body">
          <div class="quick-grid">
            <div class="quick-item" @click="router.push('/admin/orders')">
              <span class="quick-icon"><el-icon><Monitor /></el-icon></span>
              <div>
                <b>订单监控</b>
                <span>按状态、寄件人、骑手与时间范围检索全量订单</span>
              </div>
            </div>
            <div class="quick-item" @click="router.push('/admin/riders')">
              <span class="quick-icon"><el-icon><Medal /></el-icon></span>
              <div>
                <b>骑手审核</b>
                <span>核验实名与健康证，通过或驳回骑手申请</span>
              </div>
            </div>
            <div class="quick-item" @click="router.push('/admin/pricing')">
              <span class="quick-icon"><el-icon><Setting /></el-icon></span>
              <div>
                <b>计价规则</b>
                <span>维护起步价、里程、超重与夜间加价参数</span>
              </div>
            </div>
            <div class="quick-item" @click="router.push('/admin/stats')">
              <span class="quick-icon"><el-icon><TrendCharts /></el-icon></span>
              <div>
                <b>统计报表</b>
                <span>查看当日完成率与骑手接单排行榜</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="panel">
        <div class="panel-body overview-note">
          <div class="note-icon"><el-icon><Bell /></el-icon></div>
          <div>
            <b>运营提示</b>
            <p>审核通过且开启接单开关的骑手才会进入抢单池；计价规则修改只影响此后创建的订单，历史订单的配送费不会变化。</p>
          </div>
        </div>
      </section>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Bell,
  CircleCheck,
  Medal,
  Money,
  Monitor,
  Setting,
  Tickets,
  TrendCharts
} from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatCard from '@/components/StatCard.vue'
import { fetchStatsOverview } from '@/api/stats'

const router = useRouter()
const loading = ref(false)
const overview = ref({})

const todayText = computed(() => {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
})

const completionRateText = computed(() => {
  if (overview.value.completionRate === undefined || overview.value.completionRate === null) {
    return '—'
  }
  return `${(Number(overview.value.completionRate) * 100).toFixed(2)}%`
})

const signedFeeText = computed(() => {
  if (overview.value.signedFeeTotal === undefined || overview.value.signedFeeTotal === null) {
    return '—'
  }
  return Number(overview.value.signedFeeTotal).toFixed(2)
})

async function load() {
  loading.value = true
  try {
    overview.value = (await fetchStatsOverview(todayText.value)).data || {}
  } catch (e) {
    overview.value = {}
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.overview-note {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.note-icon {
  width: 40px;
  height: 40px;
  flex: none;
  border-radius: 12px;
  display: grid;
  place-items: center;
  font-size: 18px;
  color: var(--brand-600);
  background: var(--brand-50);
}

.overview-note b {
  font-size: 14px;
}

.overview-note p {
  margin-top: 5px;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--text-3);
}
</style>
