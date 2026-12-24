import request from '@/api/request'

// 统计看板：身份由 Axios 拦截器统一带 Authorization 令牌
export function fetchStatsOverview(date) {
  return request.get('/admin/stats/overview', { params: { date } })
}
