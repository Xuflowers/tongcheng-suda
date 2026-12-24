import { createRouter, createWebHistory } from 'vue-router'

// 三端共用一套工程，按角色进入各自路由分支
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/sender',
    name: 'SenderHome',
    component: () => import('@/views/sender/home.vue'),
    meta: { title: '寄件人端', role: 'USER' }
  },
  {
    path: '/sender/address',
    name: 'SenderAddress',
    component: () => import('@/views/sender/address.vue'),
    meta: { title: '地址簿', role: 'USER' }
  },
  {
    path: '/sender/orders',
    name: 'SenderOrders',
    component: () => import('@/views/sender/orders.vue'),
    meta: { title: '我的订单', role: 'USER' }
  },
  {
    path: '/sender/create',
    name: 'SenderCreateOrder',
    component: () => import('@/views/sender/create-order.vue'),
    meta: { title: '立即下单', role: 'USER' }
  },
  {
    path: '/rider',
    name: 'RiderHome',
    component: () => import('@/views/rider/home.vue'),
    meta: { title: '骑手端', role: 'RIDER' }
  },
  {
    path: '/rider/pool',
    name: 'RiderPool',
    component: () => import('@/views/rider/pool.vue'),
    meta: { title: '抢单大厅', role: 'RIDER' }
  },
  {
    path: '/rider/delivery',
    name: 'RiderDelivery',
    component: () => import('@/views/rider/delivery.vue'),
    meta: { title: '取件与送达', role: 'RIDER' }
  },
  {
    path: '/rider/workbench',
    name: 'RiderWorkbench',
    component: () => import('@/views/rider/workbench.vue'),
    meta: { title: '我的工作台', role: 'RIDER' }
  },
  {
    path: '/rider/history',
    name: 'RiderHistory',
    component: () => import('@/views/rider/history.vue'),
    meta: { title: '历史订单', role: 'RIDER' }
  },
  {
    path: '/admin',
    name: 'AdminHome',
    component: () => import('@/views/admin/home.vue'),
    meta: { title: '管理后台', role: 'ADMIN' }
  },
  {
    path: '/admin/pricing',
    name: 'AdminPricing',
    component: () => import('@/views/admin/pricing.vue'),
    meta: { title: '计价规则维护', role: 'ADMIN' }
  },
  {
    path: '/admin/orders',
    name: 'AdminOrders',
    component: () => import('@/views/admin/orders.vue'),
    meta: { title: '订单监控', role: 'ADMIN' }
  },
  {
    path: '/admin/stats',
    name: 'AdminStats',
    component: () => import('@/views/admin/stats.vue'),
    meta: { title: '统计报表', role: 'ADMIN' }
  },
  {
    path: '/admin/riders',
    name: 'AdminRiderAudit',
    component: () => import('@/views/admin/rider-audit.vue'),
    meta: { title: '骑手审核', role: 'ADMIN' }
  },
  { path: '/', redirect: '/login' },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 登录与角色守卫：未登录回登录页，角色不匹配回自己的首页
router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 同城速送` : '同城速送平台'
  if (to.path === '/login' || to.path === '/register') return true

  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (!token) return '/login'

  const homeOf = { USER: '/sender', RIDER: '/rider', ADMIN: '/admin' }
  if (to.meta.role && to.meta.role !== role) {
    return homeOf[role] || '/login'
  }
  return true
})

export default router
