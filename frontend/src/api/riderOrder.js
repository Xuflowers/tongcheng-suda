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

export function fetchMyOrders(status) {
  return request.get('/rider/orders', { params: { status }, headers: riderHeader() })
}

export function pickUpOrder(id) {
  return request.post(`/rider/orders/${id}/pickup`, null, { headers: riderHeader() })
}

export function signOrder(id, signCode) {
  return request.post(`/rider/orders/${id}/sign`, { signCode }, { headers: riderHeader() })
}
