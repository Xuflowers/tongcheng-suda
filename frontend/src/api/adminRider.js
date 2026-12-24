import request from './request'

// 管理端骑手审核接口
export function listRiders(params) {
  return request.get('/admin/riders', { params })
}

export function auditRider(userId, data) {
  return request.post(`/admin/riders/${userId}/audit`, data)
}
