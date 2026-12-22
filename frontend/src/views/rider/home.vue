<template>
  <div class="page-container">
    <el-page-header content="骑手端" @back="logout">
      <template #title>退出登录</template>
    </el-page-header>
    <el-card class="placeholder-card">
      <h2>骑手工作台</h2>
      <el-alert type="success" :closable="false" title="脚手架已就绪，业务模块将在下一批实现" />
      <el-row :gutter="16" class="module-list">
        <el-col :span="8" v-for="m in modules" :key="m">
          <el-card shadow="hover" class="module-card">{{ m }}</el-card>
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
const modules = ['抢单大厅', '我的配送', '取件 / 送达', '历史订单', '我的收入', '接单开关']

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.placeholder-card { margin-top: 20px; }
.module-list { margin-top: 20px; }
.module-card { text-align: center; color: #606266; }
</style>
