import request from './request'

// 账号认证相关接口
export function login(data) {
  return request.post('/auth/login', data)
}

export function registerSender(data) {
  return request.post('/auth/register', data)
}

export function registerRider(data) {
  return request.post('/auth/register/rider', data)
}

export function getCurrentUser() {
  return request.get('/auth/me')
}
