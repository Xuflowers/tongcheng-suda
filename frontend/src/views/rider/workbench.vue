<template>
  <AppLayout title="收入与资料" subtitle="累计收入、接单开关与骑手资质状态">
    <div class="page-stack" v-loading="loading">
      <div class="stat-grid">
        <StatCard
          label="累计收入"
          :value="money(income.income)"
          unit="元"
          hint="已签收订单的配送费之和"
          tone="dark"
          :icon="Wallet"
        />
        <StatCard
          label="累计接单数"
          :value="income.acceptCount || 0"
          unit="单"
          hint="抢单成功即计入接单数"
          tone="blue"
          :icon="Tickets"
        />
        <StatCard
          label="违约次数"
          :value="income.violationCount || 0"
          unit="次"
          hint="放弃接单累加，仅用于平台监控"
          tone="amber"
          :icon="Warning"
        />
      </div>

      <div class="workbench-grid">
        <section class="panel">
          <div class="panel-head">
            <div>
              <p class="panel-title">接单设置</p>
              <p class="panel-sub">开启后才会出现在抢单大厅并可抢单</p>
            </div>
            <StatusTag kind="audit" :status="profile.auditStatus" />
          </div>
          <div class="panel-body">
            <div class="switch-card" :class="{ 'is-on': acceptEnabled === 1, 'is-locked': !auditPassed }">
              <div class="switch-copy">
                <b>{{ acceptEnabled === 1 ? '正在接单' : '已停止接单' }}</b>
                <span v-if="auditPassed">
                  {{ acceptEnabled === 1 ? '抢单大厅会展示可抢订单' : '开启后立即进入抢单池' }}
                </span>
                <span v-else>资质未通过审核，暂时无法开启接单</span>
              </div>
              <el-switch
                v-model="acceptEnabled"
                :active-value="1"
                :inactive-value="0"
                :disabled="switching || !auditPassed"
                :loading="switching"
                @change="onSwitchChange"
              />
            </div>

            <el-alert
              v-if="!auditPassed"
              type="warning"
              :closable="false"
              show-icon
              title="骑手资质未通过审核，暂不能开启接单"
              description="请等待平台审核，或联系管理员查看驳回原因"
              class="audit-alert"
            />

            <ul class="notice-list switch-notice">
              <li>审核状态与接单开关相互独立：审核通过不代表自动接单。</li>
              <li>关闭开关后不会影响已经接下的订单，仍可继续取件与送达。</li>
              <li>已接单但尚未取件时放弃接单，会退回抢单池并计一次违约。</li>
            </ul>
          </div>
        </section>

        <section class="panel">
          <div class="panel-head">
            <div>
              <p class="panel-title">我的资料</p>
              <p class="panel-sub">实名与健康证信息由平台审核</p>
            </div>
            <span class="chip" :class="{ green: auditPassed }">{{ auditLabel }}</span>
          </div>
          <div class="panel-body">
            <div class="info-grid">
              <div class="info-cell">
                <span>真实姓名</span>
                <b>{{ profile.realName || '-' }}</b>
              </div>
              <div class="info-cell">
                <span>健康证号</span>
                <b>{{ profile.healthCertNo || '未填写' }}</b>
              </div>
              <div class="info-cell">
                <span>审核状态</span>
                <b>{{ auditLabel }}</b>
              </div>
              <div class="info-cell">
                <span>审核备注</span>
                <b>{{ profile.auditRemark || '无' }}</b>
              </div>
              <div class="info-cell full">
                <span>账号说明</span>
                <b>骑手本人也可以作为寄件人下单，登录后由寄件人端进入下单页</b>
              </div>
            </div>

            <div class="profile-actions">
              <el-button @click="router.push('/rider/delivery')">去我的配送</el-button>
              <el-button type="primary" @click="router.push('/rider/pool')">去抢单大厅</el-button>
            </div>
          </div>
        </section>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Tickets, Wallet, Warning } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatCard from '@/components/StatCard.vue'
import StatusTag from '@/components/StatusTag.vue'
import { fetchIncome, fetchProfile, switchAccept } from '@/api/riderOrder'

const router = useRouter()
const loading = ref(false)
const switching = ref(false)
const income = ref({ income: '0.00', acceptCount: 0, violationCount: 0 })
const profile = ref({})
const acceptEnabled = ref(0)

const auditPassed = computed(() => profile.value.auditStatus === 'APPROVED')
const auditLabel = computed(() => {
  const labels = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }
  return labels[profile.value.auditStatus] || '-'
})

function money(value) {
  return Number(value || 0).toFixed(2)
}

async function load() {
  loading.value = true
  try {
    const [incomeRes, profileRes] = await Promise.all([fetchIncome(), fetchProfile()])
    income.value = incomeRes.data
    profile.value = profileRes.data
    acceptEnabled.value = profileRes.data.acceptEnabled
  } finally {
    loading.value = false
  }
}

async function onSwitchChange(value) {
  switching.value = true
  try {
    const res = await switchAccept(value)
    acceptEnabled.value = res.data.acceptEnabled
    ElMessage.success(value === 1 ? '已开启接单' : '已关闭接单')
  } catch (e) {
    acceptEnabled.value = value === 1 ? 0 : 1
  } finally {
    switching.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.workbench-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.15fr);
  gap: 18px;
  align-items: start;
}

.switch-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 18px 20px;
  border-radius: 14px;
  border: 1px solid var(--line);
  background: #fafbfd;
  transition: 0.2s;
}

.switch-card.is-on {
  border-color: var(--brand-200);
  background: linear-gradient(135deg, #fff8f2, #fff);
}

.switch-card.is-locked {
  opacity: 0.75;
}

.switch-copy b {
  display: block;
  font-size: 16px;
  font-weight: 700;
}

.switch-copy span {
  display: block;
  margin-top: 5px;
  font-size: 12.5px;
  color: var(--text-3);
}

.audit-alert {
  margin-top: 14px;
}

.switch-notice {
  margin-top: 18px;
}

.profile-actions {
  display: flex;
  gap: 10px;
  margin-top: 18px;
}

.profile-actions .el-button {
  flex: 1;
  margin-left: 0;
}

@media (max-width: 1000px) {
  .workbench-grid {
    grid-template-columns: 1fr;
  }
}
</style>
