<template>
  <div class="page-container">
    <el-page-header content="抢单大厅" @back="router.push('/rider')">
      <template #title>返回骑手工作台</template>
    </el-page-header>

    <el-card class="pool-card">
      <div class="toolbar">
        <el-radio-group v-model="sort" @change="reload">
          <el-radio-button label="createTime">最新下单</el-radio-button>
          <el-radio-button label="distance">距离最近</el-radio-button>
        </el-radio-group>
        <el-button :loading="loading" @click="reload">刷新</el-button>
      </div>

      <el-table v-loading="loading" :data="orders" empty-text="暂时没有可抢的订单">
        <el-table-column prop="orderNo" label="订单号" width="140" />
        <el-table-column prop="pickupAddress" label="取件地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="送达地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="itemType" label="物品" width="90" />
        <el-table-column prop="itemWeight" label="重量(kg)" width="100" />
        <el-table-column prop="distance" label="里程(km)" width="100" />
        <el-table-column prop="totalFee" label="配送费(元)" width="110" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="grab(row)">抢单</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="sizes, prev, pager, next, total"
        class="pager"
        @current-change="load"
        @size-change="reload"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { acceptOrder, fetchPool } from '@/api/riderOrder'

const router = useRouter()
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const sort = ref('createTime')
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await fetchPool({ page: page.value, size: size.value, sort: sort.value })
    orders.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

async function grab(order) {
  try {
    await acceptOrder(order.id)
    ElMessage.success('抢单成功，请尽快取件')
  } catch (e) {
    // 失败提示已由请求拦截器统一展示
  } finally {
    load()
  }
}

onMounted(load)
</script>

<style scoped>
.pool-card { margin-top: 20px; }
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
