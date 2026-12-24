<template>
  <AppLayout title="骑手工作台" :subtitle="`${greeting}，注意安全，准时送达`">
    <div class="page-stack">
      <section class="hero">
        <div class="hero-copy">
          <span class="hero-eyebrow">骑手端 · 接单执行</span>
          <h2>抢单池的订单，<em>先到先得</em></h2>
          <p>审核通过并开启接单开关后，即可在抢单大厅看到「已支付 + 待接单」的订单。接单后请尽快取件，送达时向收件人索取 4 位签收码。</p>
          <div class="hero-actions">
            <el-button type="primary" size="large" @click="go('/rider/pool')">去抢单大厅</el-button>
            <el-button size="large" class="is-ghost" @click="go('/rider/delivery')">查看我的配送</el-button>
          </div>
        </div>

        <div class="flow-card">
          <p class="flow-title">一单的完整流程</p>
          <div class="flow-step">
            <i>1</i>
            <div><b>抢单</b><span>锁定订单，同一时刻只有一人成功</span></div>
          </div>
          <div class="flow-step">
            <i>2</i>
            <div><b>取件</b><span>到达取件地址后确认取件，进入配送中</span></div>
          </div>
          <div class="flow-step">
            <i>3</i>
            <div><b>签收</b><span>核对收件人提供的签收码后确认送达</span></div>
          </div>
        </div>
      </section>

      <div class="stat-grid" v-loading="loading">
        <StatCard
          label="已接单待取件"
          :value="overview.toPickup"
          unit="单"
          hint="尽快前往取件地址"
          tone="amber"
          :icon="Clock"
          clickable
          @click="go('/rider/delivery')"
        />
        <StatCard
          label="配送中"
          :value="overview.delivering"
          unit="单"
          hint="已取件，正在送往收件人"
          tone="orange"
          :icon="Van"
          clickable
          @click="go('/rider/delivery')"
        />
        <StatCard
          label="今日已签收"
          :value="overview.todaySigned"
          unit="单"
          hint="今日完成的配送单量"
          tone="green"
          :icon="CircleCheck"
          clickable
          @click="go('/rider/history')"
        />
      </div>

      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">快捷入口</p>
            <p class="panel-sub">配送执行与收入查询</p>
          </div>
        </div>
        <div class="panel-body">
          <div class="quick-grid">
            <div class="quick-item" @click="go('/rider/pool')">
              <span class="quick-icon"><el-icon><Compass /></el-icon></span>
              <div><b>抢单大厅</b><span>查看可抢订单，按时间或距离排序</span></div>
            </div>
            <div class="quick-item" @click="go('/rider/delivery')">
              <span class="quick-icon"><el-icon><Van /></el-icon></span>
              <div><b>我的配送</b><span>确认取件、放弃接单与送达签收</span></div>
            </div>
            <div class="quick-item" @click="go('/rider/history')">
              <span class="quick-icon"><el-icon><List /></el-icon></span>
              <div><b>历史订单</b><span>回看已签收订单与计价明细</span></div>
            </div>
            <div class="quick-item" @click="go('/rider/workbench')">
              <span class="quick-icon"><el-icon><Wallet /></el-icon></span>
              <div><b>收入与资料</b><span>累计收入、接单开关与资质状态</span></div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { CircleCheck, Clock, Compass, List, Van, Wallet } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatCard from '@/components/StatCard.vue'
import { fetchRiderOverview } from '@/api/riderOrder'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const overview = ref({ toPickup: 0, delivering: 0, todaySigned: 0 })

const greeting = computed(() => userStore.nickname || '骑手')

function go(path) {
  router.push(path)
}

async function load() {
  loading.value = true
  try {
    overview.value = (await fetchRiderOverview()).data
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.flow-card {
  position: relative;
  z-index: 1;
  flex: none;
  width: 320px;
  padding: 18px 20px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(6px);
}

.flow-title {
  margin-bottom: 14px;
  font-size: 12px;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.45);
}

.flow-step {
  display: flex;
  gap: 12px;
  padding: 10px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}

.flow-step:first-of-type {
  border-top: 0;
}

.flow-step i {
  width: 24px;
  height: 24px;
  flex: none;
  border-radius: 8px;
  display: grid;
  place-items: center;
  font-style: normal;
  font-size: 11.5px;
  font-weight: 700;
  color: var(--brand-300);
  background: rgba(255, 106, 0, 0.16);
}

.flow-step b {
  display: block;
  font-size: 13px;
  font-weight: 600;
}

.flow-step span {
  display: block;
  margin-top: 3px;
  font-size: 11.5px;
  line-height: 1.55;
  color: rgba(255, 255, 255, 0.48);
}

@media (max-width: 1180px) {
  .flow-card {
    width: 100%;
  }
}
</style>
