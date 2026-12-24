<template>
  <span class="status-pill" :class="`is-${meta.tone}`">
    <i class="pill-dot" />
    {{ meta.label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: { type: String, default: '' },
  kind: { type: String, default: 'order' }
})

const ORDER = {
  WAITING_ACCEPT: { label: '待接单', tone: 'amber' },
  ACCEPTED: { label: '已接单', tone: 'blue' },
  DELIVERING: { label: '配送中', tone: 'orange' },
  SIGNED: { label: '已签收', tone: 'green' },
  CANCELLED: { label: '已取消', tone: 'gray' },
  CLOSED: { label: '已关闭', tone: 'gray' }
}

const PAY = {
  PAID: { label: '已支付', tone: 'green' },
  UNPAID: { label: '未支付', tone: 'amber' }
}

const AUDIT = {
  PENDING: { label: '待审核', tone: 'amber' },
  APPROVED: { label: '已通过', tone: 'green' },
  REJECTED: { label: '已驳回', tone: 'red' }
}

const MAPS = { order: ORDER, pay: PAY, audit: AUDIT }

const meta = computed(() => {
  const map = MAPS[props.kind] || ORDER
  return map[props.status] || { label: props.status || '-', tone: 'gray' }
})
</script>
