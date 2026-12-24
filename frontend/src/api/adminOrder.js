import request, { currentUserHeader } from '@/api/request'

export function fetchAdminOrders(params) {
  return request.get('/admin/orders', { params, headers: currentUserHeader() })
}

export function fetchAdminOrderDetail(id) {
  return request.get(`/admin/orders/${id}`, { headers: currentUserHeader() })
}
