<template>
  <AppLayout title="统计报表" subtitle="当日订单量、完成率、骑手排行与配送费总额">
    <div class="page-stack">
      <section class="panel">
        <div class="panel-body stats-filter">
          <el-form inline class="filter-bar" @submit.prevent>
            <el-form-item label="统计日期">
              <el-date-picker
                v-model="date"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择日期"
                :clearable="false"
                class="date-picker"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="load">查询</el-button>
            </el-form-item>
          </el-form>
          <p class="hint">口径：以下指标均按订单下单时间归属所选日期，收入只统计已签收订单。</p>
        </div>
      </section>

      <div class="stat-grid" v-loading="loading">
        <StatCard
          label="当日订单量"
          :value="overview.orderCount ?? '—'"
          unit="单"
          hint="所选日期创建的订单"
          tone="orange"
          :icon="Tickets"
        />
        <StatCard
          label="当日已签收"
          :value="overview.signedCount ?? '—'"
          unit="单"
          hint="已完成的订单数"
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
          hint="已签收订单配送费之和"
          tone="amber"
          :icon="Money"
        />
      </div>

      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">
              骑手排行榜
              <small>按当日已签收单量，前 10 名</small>
            </p>
            <p class="panel-sub">配送费合计为该骑手当日已签收订单的配送费之和</p>
          </div>
          <span class="chip">{{ ranking.length }} 位骑手</span>
        </div>

        <div v-if="ranking.length" class="rank-list">
          <div v-for="(row, index) in ranking" :key="row.riderId || index" class="rank-row">
            <span class="rank-badge" :class="index < 3 ? `top${index + 1}` : ''">
              {{ index + 1 }}
            </span>
            <div class="rank-name">
              <span class="avatar mini" :class="{ blue: index % 2 === 1 }">
                {{ (row.riderName || '骑').slice(0, 1) }}
              </span>
              <b>{{ row.riderName || `骑手 ${row.riderId}` }}</b>
            </div>
            <div class="rank-bar"><i :style="{ width: barWidth(row) }" /></div>
            <span class="rank-count">{{ row.orderCount }} 单</span>
            <span class="rank-fee money">{{ money(row.feeTotal) }}</span>
          </div>
        </div>

        <div v-else class="empty-box">
          <span class="empty-icon"><el-icon><Trophy /></el-icon></span>
          <b>当日还没有已签收订单</b>
          <p>换个日期查询，或等骑手完成第一笔配送</p>
        </div>
      </section>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { CircleCheck, Money, Tickets, TrendCharts, Trophy } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatCard from '@/components/StatCard.vue'
import { fetchStatsOverview } from '@/api/stats'

const loading = ref(false)
const date = ref(todayText())
const overview = ref({})

const ranking = computed(() => overview.value.riderRanking || [])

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

function todayText() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

function money(value) {
  return Number(value || 0).toFixed(2)
}

function barWidth(row) {
  const max = Math.max(...ranking.value.map((r) => Number(r.orderCount) || 0), 1)
  return `${Math.max((Number(row.orderCount) / max) * 100, 6)}%`
}

async function load() {
  loading.value = true
  try {
    overview.value = (await fetchStatsOverview(date.value)).data || {}
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.date-picker {
  width: 180px;
}

.hint {
  margin: 10px 0 0;
  font-size: 12.5px;
  color: var(--text-3);
}

.avatar.mini {
  width: 26px;
  height: 26px;
  font-size: 11px;
}

.rank-count {
  font-size: 13px;
  font-weight: 600;
  text-align: right;
  color: var(--text-1);
}

.rank-fee {
  text-align: right;
  font-size: 13.5px;
}
</style>
