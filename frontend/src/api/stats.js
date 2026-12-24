import request, { currentUserHeader } from '@/api/request'

export function fetchStatsOverview(date) {
  return request.get('/admin/stats/overview', { params: { date }, headers: currentUserHeader() })
}
