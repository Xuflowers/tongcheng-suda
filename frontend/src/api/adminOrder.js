import request from '@/api/request'

// 管理端订单监控：身份由 Axios 拦截器统一带 Authorization 令牌
export function fetchAdminOrders(params) {
  return request.get('/admin/orders', { params })
}

export function fetchAdminOrderDetail(id) {
  return request.get(`/admin/orders/${id}`)
}
