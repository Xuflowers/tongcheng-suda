import request from './request'

// 订单接口
export function listMyOrders(params) {
  return request.get('/orders/my', { params })
}

export function getOrderDetail(id) {
  return request.get(`/orders/${id}`)
}

export function payOrder(id) {
  return request.post(`/orders/${id}/pay`)
}

export function cancelOrder(id, cancelReason) {
  return request.post(`/orders/${id}/cancel`, { cancelReason })
}

// 下单相关
export function quoteOrder(data) {
  return request.post('/orders/quote', data)
}

export function createOrder(data) {
  return request.post('/orders', data)
}
