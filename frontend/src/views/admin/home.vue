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
const modules = ['骑手资质审核', '订单监控', '计价规则维护', '统计报表', '账号管理']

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
</style>
