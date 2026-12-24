<template>
  <div class="page-container">
    <el-page-header content="骑手端" @back="logout">
      <template #title>退出登录</template>
    </el-page-header>

    <el-row :gutter="16" class="overview-row" v-loading="loading">
      <el-col :span="8">
        <el-card shadow="hover" class="overview-card" @click="router.push('/rider/delivery')">
          <p class="overview-label">已接单（待取件）</p>
          <p class="overview-value">{{ overview.toPickup }}</p>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="overview-card" @click="router.push('/rider/delivery')">
          <p class="overview-label">配送中</p>
          <p class="overview-value">{{ overview.delivering }}</p>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="overview-card" @click="router.push('/rider/history')">
          <p class="overview-label">今日已签收</p>
          <p class="overview-value">{{ overview.todaySigned }}</p>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="module-card">
      <h2>骑手工作台</h2>
      <el-row :gutter="16">
        <el-col :span="6" v-for="m in modules" :key="m.name">
          <el-card shadow="hover" class="module-item" @click="router.push(m.path)">{{ m.name }}</el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { fetchRiderOverview } from '@/api/riderOrder'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const overview = ref({ toPickup: 0, delivering: 0, todaySigned: 0 })
const modules = [
  { name: '抢单大厅', path: '/rider/pool' },
  { name: '我的配送', path: '/rider/delivery' },
  { name: '历史订单', path: '/rider/history' },
  { name: '收入与资料', path: '/rider/workbench' }
]

async function load() {
  loading.value = true
  try {
    overview.value = (await fetchRiderOverview()).data
  } finally {
    loading.value = false
  }
}

function logout() {
  userStore.logout()
  router.push('/login')
}

onMounted(load)
</script>

<style scoped>
.overview-row { margin-top: 20px; }
.overview-card { text-align: center; cursor: pointer; }
.overview-label { margin: 0; color: #909399; font-size: 13px; }
.overview-value { margin: 8px 0 0; font-size: 28px; font-weight: 600; color: #303133; }
.module-card { margin-top: 16px; }
.module-item { text-align: center; color: #606266; cursor: pointer; }
.module-item:hover { color: #409eff; }
</style>
