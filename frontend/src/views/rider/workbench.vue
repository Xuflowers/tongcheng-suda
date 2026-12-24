<template>
  <div class="page-container">
    <el-page-header content="我的工作台" @back="router.push('/rider')">
      <template #title>返回骑手工作台</template>
    </el-page-header>

    <el-card v-loading="loading" class="workbench-card">
      <el-row :gutter="16">
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <p class="stat-label">累计收入（元）</p>
            <p class="stat-value">{{ income.income }}</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <p class="stat-label">累计接单数</p>
            <p class="stat-value">{{ income.acceptCount }}</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <p class="stat-label">违约次数</p>
            <p class="stat-value">{{ income.violationCount }}</p>
          </el-card>
        </el-col>
      </el-row>

      <el-divider content-position="left">接单开关</el-divider>
      <div class="switch-row">
        <span>开启后才会出现在抢单大厅并可以抢单</span>
        <el-switch
          v-model="acceptEnabled"
          :active-value="1"
          :inactive-value="0"
          :disabled="switching"
          :loading="switching"
          @change="onSwitchChange"
        />
      </div>
      <el-alert
        v-if="!auditPassed"
        type="warning"
        :closable="false"
        title="骑手资质未通过审核，暂不能开启接单"
        class="audit-alert"
      />

      <el-divider content-position="left">我的资料</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="真实姓名">{{ profile.realName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="健康证号">{{ profile.healthCertNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">{{ auditLabel }}</el-descriptions-item>
        <el-descriptions-item label="审核备注">{{ profile.auditRemark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="entry-row">
        <el-button @click="router.push('/rider/delivery')">我的配送</el-button>
        <el-button @click="router.push('/rider/pool')">抢单大厅</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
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
.workbench-card { margin-top: 20px; }
.stat-card { text-align: center; }
.stat-label { color: #909399; font-size: 13px; }
.stat-value { margin-top: 8px; font-size: 24px; font-weight: 600; color: #303133; }
.switch-row { display: flex; align-items: center; justify-content: space-between; color: #606266; }
.audit-alert { margin-top: 12px; }
.entry-row { margin-top: 20px; }
</style>
