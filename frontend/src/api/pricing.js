import request, { currentUserHeader } from '@/api/request'

// 管理端计价规则：读取与保存四段计价参数
export function getPricingRule() {
  return request.get('/admin/pricing', { headers: currentUserHeader() })
}

export function updatePricingRule(data) {
  return request.put('/admin/pricing', data, { headers: currentUserHeader() })
}
