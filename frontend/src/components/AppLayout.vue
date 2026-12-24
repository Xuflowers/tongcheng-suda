<template>
  <div class="app-shell">
    <aside class="app-sidebar">
      <div class="brand" @click="goHome">
        <span class="brand-mark">
          <el-icon :size="22"><Lightning /></el-icon>
        </span>
        <span class="brand-text">
          <b>同城速送</b>
          <span>INSTANT DELIVERY</span>
        </span>
      </div>

      <nav>
        <p class="nav-group">{{ roleLabel }}</p>
        <a
          v-for="item in items"
          :key="item.path"
          class="nav-item"
          :class="{ 'is-active': isActive(item.path) }"
          @click="router.push(item.path)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span class="nav-text">{{ item.label }}</span>
        </a>
      </nav>

      <div class="sidebar-foot">
        <div class="sidebar-user">
          <span class="avatar" :class="roleTone">{{ initial }}</span>
          <div class="sidebar-user-meta">
            <b>{{ nickname }}</b>
            <span>{{ roleLabel }} · 已登录</span>
          </div>
          <button class="icon-btn" title="退出登录" @click="logout">
            <el-icon><SwitchButton /></el-icon>
          </button>
        </div>
      </div>
    </aside>

    <div class="app-main">
      <header class="app-topbar">
        <div class="mobile-brand" @click="goHome">
          <span class="brand-mark"><el-icon :size="18"><Lightning /></el-icon></span>
          <b>同城速送</b>
        </div>

        <div class="topbar-title">
          <h1>{{ title }}</h1>
          <p v-if="subtitle">{{ subtitle }}</p>
        </div>

        <div class="topbar-actions">
          <slot name="actions" />
          <span class="topbar-role">
            <i class="dot" />
            {{ roleLabel }}
          </span>
          <button class="topbar-icon" title="消息通知">
            <el-icon><Bell /></el-icon>
          </button>
          <span class="topbar-divider" />
          <el-dropdown trigger="click" @command="onCommand">
            <div class="topbar-user">
              <span class="avatar" :class="roleTone">{{ initial }}</span>
              <span class="topbar-user-name">{{ nickname }}</span>
              <el-icon class="caret"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <nav class="mobile-nav">
          <a
            v-for="item in items"
            :key="`m-${item.path}`"
            class="nav-item"
            :class="{ 'is-active': isActive(item.path) }"
            @click="router.push(item.path)"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </a>
        </nav>
      </header>

      <main class="app-content">
        <slot />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  ArrowDown,
  Bell,
  CirclePlus,
  Compass,
  HomeFilled,
  Lightning,
  List,
  Location,
  Medal,
  Monitor,
  Setting,
  Tickets,
  TrendCharts,
  Van,
  Wallet,
  SwitchButton
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

defineProps({
  title: { type: String, default: '' },
  subtitle: { type: String, default: '' }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const NAV = {
  USER: [
    { label: '工作台', path: '/sender', icon: HomeFilled },
    { label: '立即下单', path: '/sender/create', icon: CirclePlus },
    { label: '我的订单', path: '/sender/orders', icon: Tickets },
    { label: '地址簿', path: '/sender/address', icon: Location }
  ],
  RIDER: [
    { label: '工作台', path: '/rider', icon: HomeFilled },
    { label: '抢单大厅', path: '/rider/pool', icon: Compass },
    { label: '我的配送', path: '/rider/delivery', icon: Van },
    { label: '历史订单', path: '/rider/history', icon: List },
    { label: '收入与资料', path: '/rider/workbench', icon: Wallet }
  ],
  ADMIN: [
    { label: '运营总览', path: '/admin', icon: HomeFilled },
    { label: '订单监控', path: '/admin/orders', icon: Monitor },
    { label: '骑手审核', path: '/admin/riders', icon: Medal },
    { label: '计价规则', path: '/admin/pricing', icon: Setting },
    { label: '统计报表', path: '/admin/stats', icon: TrendCharts }
  ]
}

const ROLE_LABEL = { USER: '寄件人', RIDER: '骑手', ADMIN: '平台管理员' }
const ROLE_TONE = { USER: '', RIDER: 'blue', ADMIN: 'green' }

const role = computed(() => userStore.role || 'USER')
const items = computed(() => NAV[role.value] || NAV.USER)
const roleLabel = computed(() => ROLE_LABEL[role.value] || '用户')
const roleTone = computed(() => ROLE_TONE[role.value] || '')
const nickname = computed(() => userStore.nickname || '未命名用户')
const initial = computed(() => (nickname.value || 'U').slice(0, 1).toUpperCase())
const homePath = computed(() => items.value[0]?.path || '/login')

function isActive(path) {
  return route.path === path
}

function goHome() {
  router.push(homePath.value)
}

async function logout() {
  try {
    await ElMessageBox.confirm('退出后需要重新登录，确定退出吗？', '退出登录', {
      confirmButtonText: '退出登录',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  userStore.logout()
  router.push('/login')
}

function onCommand(command) {
  if (command === 'logout') logout()
}
</script>

<style scoped>
.topbar-icon {
  width: 34px;
  height: 34px;
  border: 1px solid var(--line);
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: #fff;
  color: var(--text-2);
  cursor: pointer;
  transition: 0.18s;
}

.topbar-icon:hover {
  color: var(--brand-600);
  border-color: var(--brand-200);
  background: var(--brand-50);
}

.topbar-role .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--brand-500);
}

.topbar-user {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px 4px 4px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.18s;
}

.topbar-user:hover {
  background: var(--line-soft);
}

.topbar-user .avatar {
  width: 30px;
  height: 30px;
  font-size: 12px;
}

.topbar-user-name {
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-1);
}

.topbar-user .caret {
  font-size: 12px;
  color: var(--text-3);
}

@media (max-width: 860px) {
  .topbar-user-name,
  .topbar-icon,
  .topbar-role,
  .topbar-divider {
    display: none;
  }
}
</style>
