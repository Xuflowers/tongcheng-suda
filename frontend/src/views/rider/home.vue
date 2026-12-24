<template>
  <div class="page-container">
    <el-page-header content="骑手端" @back="logout">
      <template #title>退出登录</template>
    </el-page-header>
    <el-card class="placeholder-card">
      <h2>骑手工作台</h2>
      <el-alert type="success" :closable="false" title="脚手架已就绪，业务模块将在下一批实现" />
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
  { name: '抢单大厅', path: '/rider/pool' },
  { name: '我的配送', path: '/rider/delivery' },
  { name: '取件 / 送达', path: '/rider/delivery' },
  { name: '历史订单', path: '/rider/history' },
  { name: '我的收入', path: '/rider/workbench' },
  { name: '接单开关', path: '/rider/workbench' }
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
.module-list { margin-top: 20px; }
.module-card { text-align: center; color: #606266; }
.module-card.is-clickable { cursor: pointer; }
.module-card.is-clickable:hover { color: #409eff; }
</style>
