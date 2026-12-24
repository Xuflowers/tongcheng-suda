import request from '@/api/request'

// 登录态尚未接入，暂以本地保存的账号 ID 作为管理员身份
function adminHeader() {
  return { 'X-User-Id': localStorage.getItem('userId') || '' }
}

export function fetchAdminOrders(params) {
  return request.get('/admin/orders', { params, headers: adminHeader() })
}

export function fetchAdminOrderDetail(id) {
  return request.get(`/admin/orders/${id}`, { headers: adminHeader() })
}
