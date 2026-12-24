<template>
  <div class="route-stack">
    <div class="route-rail">
      <i class="route-dot" />
      <i class="route-line" />
      <i class="route-dot dest" />
    </div>
    <div class="route-lines">
      <div class="route-row">
        <span class="tag">{{ pickupLabel }}</span>
        <span class="text" :title="pickup">{{ pickup || '待填写' }}</span>
      </div>
      <div class="route-row">
        <span class="tag">{{ deliveryLabel }}</span>
        <span class="text" :title="delivery">{{ delivery || '待填写' }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  pickup: { type: String, default: '' },
  delivery: { type: String, default: '' },
  pickupLabel: { type: String, default: '取' },
  deliveryLabel: { type: String, default: '送' }
})
</script>
