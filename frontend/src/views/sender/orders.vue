<template>
  <div class="page-container">
    <el-page-header content="我的订单" @back="$router.push('/sender')" />

    <el-card class="main-card">
      <el-form :inline="true" @submit.prevent>
        <el-form-item label="订单状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="(text, value) in STATUS_TEXT" :key="value" :label="text" :value="value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="rows" v-loading="loading" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="pickupAddress" label="取件地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="送达地址" min-width="180" show-overflow-tooltip />
        <el-table-column label="物品" width="110">
          <template #default="{ row }">{{ row.itemType }} / {{ row.itemWeight }}kg</template>
        </el-table-column>
        <el-table-column label="金额" width="100" align="right">
          <template #default="{ row }">￥{{ row.totalFee }}</template>
        </el-table-column>
        <el-table-column label="支付" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.payStatus === 'PAID' ? 'success' : 'warning'" size="small">
              {{ row.payStatus === 'PAID' ? '已支付' : '未支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ STATUS_TEXT[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.payStatus === 'UNPAID'"
              link
              type="success"
              @click="handlePay(row)"
            >
              支付
            </el-button>
            <el-button
              v-if="row.status === 'WAITING_ACCEPT'"
              link
              type="danger"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="还没有订单" />
        </template>
      </el-table>

      <el-pagination
        class="pager"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.size"
        :current-page="query.page"
        @current-change="handlePageChange"
      />
    </el-card>

    <el-drawer v-model="drawerVisible" title="订单详情" size="520px">
      <div v-if="detail" class="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detail.status)" size="small">
              {{ STATUS_TEXT[detail.status] || detail.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="取件">
            {{ detail.pickupContactName }} {{ detail.pickupContactPhone }}<br />
            {{ detail.pickupAddress }}
          </el-descriptions-item>
          <el-descriptions-item label="送达">
            {{ detail.deliveryContactName }} {{ detail.deliveryContactPhone }}<br />
            {{ detail.deliveryAddress }}
          </el-descriptions-item>
          <el-descriptions-item label="物品">
            {{ detail.itemType }} / {{ detail.itemWeight }}kg
            <span v-if="detail.itemRemark">（{{ detail.itemRemark }}）</span>
          </el-descriptions-item>
          <el-descriptions-item label="骑手">
            <span v-if="detail.riderName">{{ detail.riderName }} {{ detail.riderPhone }}</span>
            <span v-else>尚未接单</span>
          </el-descriptions-item>
          <el-descriptions-item label="签收码">
            <span v-if="detail.signCode" class="sign-code">{{ detail.signCode }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ detail.createTime }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="fee-title">费用明细</h4>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="里程">{{ detail.distance }} km</el-descriptions-item>
          <el-descriptions-item label="起步价">￥{{ detail.baseFee }}</el-descriptions-item>
          <el-descriptions-item label="里程费">￥{{ detail.distanceFee }}</el-descriptions-item>
          <el-descriptions-item label="超重费">￥{{ detail.weightFee }}</el-descriptions-item>
          <el-descriptions-item label="夜间费">￥{{ detail.nightFee }}</el-descriptions-item>
          <el-descriptions-item label="合计">
            <strong>￥{{ detail.totalFee }}</strong>
          </el-descriptions-item>
        </el-descriptions>

        <div class="drawer-actions">
          <el-button v-if="detail.payStatus === 'UNPAID'" type="success" @click="handlePay(detail)">
            立即支付
          </el-button>
          <el-button
            v-if="detail.status === 'WAITING_ACCEPT'"
            type="danger"
            plain
            @click="handleCancel(detail)"
          >
            取消订单
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelOrder, getOrderDetail, listMyOrders, payOrder } from '@/api/order'

const STATUS_TEXT = {
  WAITING_ACCEPT: '待接单',
  ACCEPTED: '已接单',
  DELIVERING: '配送中',
  SIGNED: '已签收',
  CANCELLED: '已取消',
  CLOSED: '已关闭'
}

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const drawerVisible = ref(false)
const detail = ref(null)

const query = reactive({ status: '', page: 1, size: 10 })

const statusType = (s) => ({
  WAITING_ACCEPT: 'warning',
  ACCEPTED: 'primary',
  DELIVERING: 'primary',
  SIGNED: 'success',
  CANCELLED: 'info',
  CLOSED: 'info'
}[s] || 'info')

async function loadData() {
  loading.value = true
  try {
    const res = await listMyOrders({ ...query, status: query.status || undefined })
    rows.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadData()
}

function handleReset() {
  query.status = ''
  query.page = 1
  loadData()
}

function handlePageChange(page) {
  query.page = page
  loadData()
}

async function openDetail(row) {
  detail.value = await getOrderDetail(row.id).then((res) => res.data)
  drawerVisible.value = true
}

async function handlePay(row) {
  await ElMessageBox.confirm(`确认支付 ￥${row.totalFee}？`, '模拟支付', { type: 'warning' })
  await payOrder(row.id)
  ElMessage.success('支付成功')
  await loadData()
  if (drawerVisible.value && detail.value) {
    detail.value = (await getOrderDetail(row.id)).data
  }
}

async function handleCancel(row) {
  const { value } = await ElMessageBox.prompt('请填写取消原因（选填）', '取消订单', {
    confirmButtonText: '确认取消',
    inputPlaceholder: '例如：临时不需要了'
  })
  await cancelOrder(row.id, value)
  ElMessage.success('订单已取消')
  drawerVisible.value = false
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.main-card {
  margin-top: 16px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.detail {
  padding-bottom: 20px;
}

.fee-title {
  margin: 20px 0 12px;
}

.drawer-actions {
  margin-top: 20px;
  display: flex;
  gap: 12px;
}

.sign-code {
  font-family: monospace;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 4px;
  color: #e6a23c;
}
</style>
