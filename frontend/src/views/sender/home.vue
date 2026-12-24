<template>
  <div class="page-container">
    <el-page-header content="寄件人端" @back="logout">
      <template #title>退出登录</template>
    </el-page-header>
    <el-card class="placeholder-card">
      <div class="card-head">
        <h2>寄件人工作台</h2>
        <div class="head-actions">
          <el-button @click="$router.push('/sender/address')">地址簿</el-button>
          <el-button @click="$router.push('/sender/orders')">我的订单</el-button>
          <el-button type="primary" @click="$router.push('/sender/create')">立即下单</el-button>
        </div>
      </div>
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
const modules = ['我要下单', '模拟支付', '我的订单', '签收码查看', '地址簿', '取消订单']

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.placeholder-card { margin-top: 20px; }
.card-head { display: flex; align-items: center; justify-content: space-between; }
.head-actions { display: flex; gap: 8px; }
.module-list { margin-top: 20px; }
.module-card { text-align: center; color: #606266; }
</style>
