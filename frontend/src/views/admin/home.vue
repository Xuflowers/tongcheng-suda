<template>
  <div class="page-container">
    <el-page-header content="管理后台" @back="logout">
      <template #title>退出登录</template>
    </el-page-header>
    <el-card class="placeholder-card">
      <div class="card-head">
        <h2>平台管理后台</h2>
        <el-button type="primary" @click="$router.push('/admin/riders')">骑手审核</el-button>
      </div>
      <el-alert type="success" :closable="false" title="计价规则、订单监控、统计报表与骑手审核均已开放" />
      <el-row :gutter="16" class="module-list">
        <el-col :span="8" v-for="m in modules" :key="m.name">
          <el-card
            shadow="hover"
            :class="['module-card', { 'is-clickable': m.path }]"
            @click="openModule(m)"
          >{{ m.name }}</el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const modules = [
  { name: '骑手资质审核', path: '/admin/riders' },
  { name: '订单监控', path: '/admin/orders' },
  { name: '计价规则维护', path: '/admin/pricing' },
  { name: '统计报表', path: '/admin/stats' }
]

function openModule(m) {
  if (m.path) router.push(m.path)
}

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.placeholder-card { margin-top: 20px; }
.card-head { display: flex; align-items: center; justify-content: space-between; }
.module-list { margin-top: 20px; }
.module-card { text-align: center; color: #606266; }
.module-card.is-clickable { cursor: pointer; }
.module-card.is-clickable:hover { color: #409eff; }
</style>
