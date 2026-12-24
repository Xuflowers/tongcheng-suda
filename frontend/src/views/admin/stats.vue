<template>
  <div class="page-container">
    <el-page-header content="统计报表" @back="router.push('/admin')">
      <template #title>返回管理后台</template>
    </el-page-header>

    <el-card class="filter-card">
      <el-form inline>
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
    </el-card>

    <el-row :gutter="16" class="metrics" v-loading="loading">
      <el-col :span="6">
        <el-card shadow="hover">
          <p class="metric-label">当日订单量</p>
          <p class="metric-value">{{ overview.orderCount }}</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <p class="metric-label">当日已签收</p>
          <p class="metric-value">{{ overview.signedCount }}</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <p class="metric-label">当日完成率</p>
          <p class="metric-value">{{ completionRateText }}</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <p class="metric-label">当日配送费总额（元）</p>
          <p class="metric-value">{{ signedFeeText }}</p>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <h3>骑手接单排行榜（按当日已签收单量，前 10 名）</h3>
      <el-table v-loading="loading" :data="overview.riderRanking || []" border>
        <el-table-column label="名次" width="80">
          <template #default="{ $index }">{{ $index + 1 }}</template>
        </el-table-column>
        <el-table-column label="骑手" width="160">
          <template #default="{ row }">{{ row.riderName || `骑手 ${row.riderId}` }}</template>
        </el-table-column>
        <el-table-column prop="orderCount" label="已签收单量" width="140" />
        <el-table-column label="配送费合计（元）" width="160">
          <template #default="{ row }">{{ Number(row.feeTotal).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !(overview.riderRanking || []).length" description="当日还没有已签收订单" />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchStatsOverview } from '@/api/stats'

const router = useRouter()
const loading = ref(false)
const date = ref(todayText())
const overview = ref({})

const completionRateText = computed(() => {
  const rate = Number(overview.value.completionRate || 0)
  return `${(rate * 100).toFixed(2)}%`
})

const signedFeeText = computed(() => Number(overview.value.signedFeeTotal || 0).toFixed(2))

function todayText() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

async function load() {
  loading.value = true
  try {
    overview.value = (await fetchStatsOverview(date.value)).data
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.filter-card { margin-top: 20px; }
.date-picker { width: 180px; }
.hint { margin: 0; color: #909399; font-size: 13px; }
.metrics { margin-top: 16px; }
.metric-label { margin: 0; color: #909399; font-size: 13px; }
.metric-value { margin: 8px 0 0; font-size: 26px; color: #303133; }
.table-card { margin-top: 16px; }
</style>
