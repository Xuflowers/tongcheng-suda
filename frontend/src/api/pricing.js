import request from '@/api/request'

// 管理端计价规则：读取与保存四段计价参数，身份由 Axios 拦截器统一带令牌
export function getPricingRule() {
  return request.get('/admin/pricing')
}

export function updatePricingRule(data) {
  return request.put('/admin/pricing', data)
}
