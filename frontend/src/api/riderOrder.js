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
