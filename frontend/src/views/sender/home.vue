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

      <div class="welcome">{{ greeting }}，今天想寄点什么？</div>

      <el-row :gutter="16" class="module-list">
        <el-col :span="8" v-for="m in modules" :key="m.title">
          <el-card shadow="hover" class="module-card" @click="$router.push(m.path)">
            <div class="module-title">{{ m.title }}</div>
            <div class="module-desc">{{ m.desc }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const greeting = computed(() => userStore.nickname || '您好')

// 每个入口都指向真实可用页面；支付、取消、签收码都在「我的订单」的列表与详情里操作
const modules = [
  { title: '我要下单', desc: '填写取送件信息并试算运费', path: '/sender/create' },
  { title: '我的订单', desc: '查看全部订单与配送进度', path: '/sender/orders' },
  { title: '模拟支付', desc: '在订单列表中支付待付款订单', path: '/sender/orders' },
  { title: '取消订单', desc: '待接单的订单可在此取消', path: '/sender/orders' },
  { title: '签收码查看', desc: '详情中的签收码需告知收件人', path: '/sender/orders' },
  { title: '地址簿', desc: '维护常用取件与收件地址', path: '/sender/address' }
]

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.placeholder-card { margin-top: 20px; }
.card-head { display: flex; align-items: center; justify-content: space-between; }
.head-actions { display: flex; gap: 8px; }
.welcome { margin: 12px 0 4px; color: #909399; font-size: 14px; }
.module-list { margin-top: 16px; }
.module-card { text-align: center; color: #606266; cursor: pointer; transition: all 0.2s; }
.module-card:hover { color: #409eff; transform: translateY(-2px); }
.module-title { font-size: 16px; font-weight: 500; }
.module-desc { margin-top: 6px; font-size: 12px; color: #909399; }
</style>
