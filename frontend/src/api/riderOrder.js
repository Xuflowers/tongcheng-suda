import request from '@/api/request'

// 登录态尚未接入，暂以本地保存的账号 ID 作为骑手身份
function riderHeader() {
  return { 'X-User-Id': localStorage.getItem('userId') || '' }
}

export function fetchPool(params) {
  return request.get('/rider/orders/pool', { params, headers: riderHeader() })
}

export function acceptOrder(id) {
  return request.post(`/rider/orders/${id}/accept`, null, { headers: riderHeader() })
}

export function fetchMyOrders(status, page = 1, size = 10) {
  return request.get('/rider/orders', { params: { status, page, size }, headers: riderHeader() })
}

export function fetchRiderOrderDetail(id) {
  return request.get(`/rider/orders/${id}`, { headers: riderHeader() })
}

export function pickUpOrder(id) {
  return request.post(`/rider/orders/${id}/pickup`, null, { headers: riderHeader() })
}

export function signOrder(id, signCode) {
  return request.post(`/rider/orders/${id}/sign`, { signCode }, { headers: riderHeader() })
}

export function abandonOrder(id) {
  return request.post(`/rider/orders/${id}/abandon`, null, { headers: riderHeader() })
}

export function fetchIncome() {
  return request.get('/rider/income', { headers: riderHeader() })
}

export function fetchRiderOverview() {
  return request.get('/rider/overview', { headers: riderHeader() })
}

export function fetchProfile() {
  return request.get('/rider/profile', { headers: riderHeader() })
}

export function switchAccept(enabled) {
  return request.put('/rider/accept-switch', { enabled }, { headers: riderHeader() })
}
