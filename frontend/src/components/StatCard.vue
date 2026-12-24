<template>
  <div class="stat-card" :class="[`tone-${tone}`, { 'is-clickable': clickable }]" @click="onClick">
    <div class="stat-top">
      <span class="stat-label">{{ label }}</span>
      <span v-if="icon" class="stat-icon">
        <el-icon><component :is="icon" /></el-icon>
      </span>
    </div>
    <p class="stat-value">
      {{ value }}<small v-if="unit">{{ unit }}</small>
    </p>
    <p v-if="hint" class="stat-hint">{{ hint }}</p>
  </div>
</template>

<script setup>
const props = defineProps({
  label: { type: String, default: '' },
  value: { type: [String, Number], default: '—' },
  unit: { type: String, default: '' },
  hint: { type: String, default: '' },
  tone: { type: String, default: 'orange' },
  icon: { type: [Object, Function], default: null },
  clickable: { type: Boolean, default: false }
})

const emit = defineEmits(['click'])

function onClick() {
  if (props.clickable) emit('click')
}
</script>
