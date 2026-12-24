<template>
  <el-drawer
    :model-value="modelValue"
    title="订单详情"
    size="520px"
    @update:model-value="(value) => emit('update:modelValue', value)"
  >
    <div v-loading="loading">
      <template v-if="detail">
        <el-descriptions title="订单" :column="2" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statusLabel }}</el-descriptions-item>
          <el-descriptions-item label="取件联系人">
            {{ detail.pickupContactName }}（{{ detail.pickupContactPhone }}）
          </el-descriptions-item>
          <el-descriptions-item label="收件联系人">
            {{ detail.deliveryContactName }}（{{ detail.deliveryContactPhone }}）
          </el-descriptions-item>
          <el-descriptions-item label="取件地址" :span="2">{{ detail.pickupAddress }}</el-descriptions-item>
          <el-descriptions-item label="送达地址" :span="2">{{ detail.deliveryAddress }}</el-descriptions-item>
          <el-descriptions-item label="物品类型">{{ detail.itemType }}</el-descriptions-item>
          <el-descriptions-item label="重量（公斤）">{{ detail.itemWeight }}</el-descriptions-item>
          <el-descriptions-item label="物品备注" :span="2">{{ detail.itemRemark || '无' }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions title="计价明细" :column="2" border class="detail-block">
          <el-descriptions-item label="里程（公里）">{{ detail.distance }}</el-descriptions-item>
          <el-descriptions-item label="起步价（元）">{{ detail.baseFee }}</el-descriptions-item>
          <el-descriptions-item label="里程费（元）">{{ detail.distanceFee }}</el-descriptions-item>
          <el-descriptions-item label="超重费（元）">{{ detail.weightFee }}</el-descriptions-item>
          <el-descriptions-item label="夜间加价（元）">{{ detail.nightFee }}</el-descriptions-item>
          <el-descriptions-item label="配送费合计（元）">{{ detail.totalFee }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions title="节点时间" :column="1" border class="detail-block">
          <el-descriptions-item label="下单时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="接单时间">{{ formatTime(detail.acceptTime) }}</el-descriptions-item>
          <el-descriptions-item label="取件时间">{{ formatTime(detail.pickupTime) }}</el-descriptions-item>
          <el-descriptions-item label="签收时间">{{ formatTime(detail.signTime) }}</el-descriptions-item>
          <el-descriptions-item label="取消/关闭时间">{{ formatTime(detail.finishTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-drawer>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  detail: { type: Object, default: null },
  loading: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const STATUS_LABELS = {
  ACCEPTED: '已接单',
  DELIVERING: '配送中',
  SIGNED: '已签收',
  CANCELLED: '已取消',
  CLOSED: '已关闭'
}

const statusLabel = computed(() => STATUS_LABELS[props.detail?.status] || props.detail?.status || '-')

function formatTime(value) {
  return value ? value.replace('T', ' ') : '—'
}
</script>

<style scoped>
.detail-block { margin-top: 20px; }
</style>
