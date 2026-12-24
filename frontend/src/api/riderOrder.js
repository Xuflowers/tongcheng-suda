import request from '@/api/request'

// 身份由 Axios 拦截器统一带 Authorization 令牌，这里只负责路径与参数
export function fetchPool(params) {
  return request.get('/rider/orders/pool', { params })
}

export function acceptOrder(id) {
  return request.post(`/rider/orders/${id}/accept`)
}

export function fetchMyOrders(status, page = 1, size = 10) {
  return request.get('/rider/orders', { params: { status, page, size } })
}

export function fetchRiderOrderDetail(id) {
  return request.get(`/rider/orders/${id}`)
}

export function pickUpOrder(id) {
  return request.post(`/rider/orders/${id}/pickup`)
}

export function signOrder(id, signCode) {
  return request.post(`/rider/orders/${id}/sign`, { signCode })
}

export function abandonOrder(id) {
  return request.post(`/rider/orders/${id}/abandon`)
}

export function fetchIncome() {
  return request.get('/rider/income')
}

export function fetchRiderOverview() {
  return request.get('/rider/overview')
}

export function fetchProfile() {
  return request.get('/rider/profile')
}

export function switchAccept(enabled) {
  return request.put('/rider/accept-switch', { enabled })
}
