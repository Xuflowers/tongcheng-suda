<template>
  <el-drawer
    :model-value="modelValue"
    size="560px"
    append-to-body
    @update:model-value="(value) => emit('update:modelValue', value)"
  >
    <template #header>
      <div class="drawer-title">
        配送详情
        <StatusTag v-if="detail" :status="detail.status" />
      </div>
    </template>

    <div v-loading="loading" class="drawer-body">
      <template v-if="detail">
        <div class="detail-hero">
          <OrderRoute :pickup="detail.pickupAddress" :delivery="detail.deliveryAddress" />
          <div class="detail-amount">
            <span class="text-xs muted">配送费</span>
            <b class="money">{{ money(detail.totalFee) }}</b>
          </div>
        </div>

        <section class="detail-section">
          <p class="detail-section-title">联系人</p>
          <div class="info-grid">
            <div class="info-cell">
              <span>取件联系人</span>
              <b>{{ detail.pickupContactName }} · {{ detail.pickupContactPhone }}</b>
            </div>
            <div class="info-cell">
              <span>收件联系人</span>
              <b>{{ detail.deliveryContactName }} · {{ detail.deliveryContactPhone }}</b>
            </div>
          </div>
        </section>

        <section class="detail-section">
          <p class="detail-section-title">物品信息</p>
          <div class="info-grid">
            <div class="info-cell">
              <span>物品类型</span>
              <b>{{ detail.itemType }}</b>
            </div>
            <div class="info-cell">
              <span>重量</span>
              <b>{{ detail.itemWeight }} kg</b>
            </div>
            <div class="info-cell full">
              <span>物品备注</span>
              <b>{{ detail.itemRemark || '无' }}</b>
            </div>
          </div>
        </section>

        <section class="detail-section">
          <p class="detail-section-title">费用明细</p>
          <div class="fee-table">
            <div class="kv-row"><span>估算里程</span><span>{{ detail.distance }} km</span></div>
            <div class="kv-row"><span>起步价</span><span>{{ money(detail.baseFee) }}</span></div>
            <div class="kv-row"><span>里程费</span><span>{{ money(detail.distanceFee) }}</span></div>
            <div class="kv-row"><span>超重费</span><span>{{ money(detail.weightFee) }}</span></div>
            <div class="kv-row"><span>夜间加价</span><span>{{ money(detail.nightFee) }}</span></div>
            <div class="kv-row total"><span>配送费合计</span><span class="money">{{ money(detail.totalFee) }}</span></div>
          </div>
        </section>

        <section class="detail-section">
          <p class="detail-section-title">状态轨迹</p>
          <el-timeline>
            <el-timeline-item :timestamp="formatTime(detail.createTime)" color="#ffb480">
              寄件人下单
            </el-timeline-item>
            <el-timeline-item
              v-if="detail.acceptTime"
              :timestamp="formatTime(detail.acceptTime)"
              color="#ff6a00"
            >
              骑手接单
            </el-timeline-item>
            <el-timeline-item
              v-if="detail.pickupTime"
              :timestamp="formatTime(detail.pickupTime)"
              color="#f79009"
            >
              确认取件，开始配送
            </el-timeline-item>
            <el-timeline-item
              v-if="detail.signTime"
              :timestamp="formatTime(detail.signTime)"
              color="#12b76a"
            >
              收件人签收，配送完成
            </el-timeline-item>
            <el-timeline-item
              v-if="detail.finishTime && (detail.status === 'CANCELLED' || detail.status === 'CLOSED')"
              :timestamp="formatTime(detail.finishTime)"
              color="#98a2b3"
            >
              {{ detail.status === 'CANCELLED' ? '寄件人取消订单' : '超时未接单，系统关闭订单' }}
            </el-timeline-item>
          </el-timeline>
        </section>
      </template>
    </div>
  </el-drawer>
</template>

<script setup>
import StatusTag from '@/components/StatusTag.vue'
import OrderRoute from '@/components/OrderRoute.vue'

defineProps({
  modelValue: { type: Boolean, default: false },
  detail: { type: Object, default: null },
  loading: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

function money(value) {
  return Number(value || 0).toFixed(2)
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ') : '—'
}
</script>

<style scoped>
.drawer-body {
  min-height: 160px;
}

.detail-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 16px 18px;
  border-radius: 14px;
  background: #fafbfd;
  border: 1px solid var(--line);
}

.detail-hero .route-stack {
  flex: 1;
}

.detail-amount {
  flex: none;
  text-align: right;
}

.detail-amount b {
  display: block;
  margin-top: 4px;
  font-size: 22px;
}
</style>
