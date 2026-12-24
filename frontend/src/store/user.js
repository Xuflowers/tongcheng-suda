import { defineStore } from 'pinia'

// 登录态 store：token 与角色同时持久化到 localStorage，刷新页面不丢失
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    role: localStorage.getItem('role') || '',
    nickname: localStorage.getItem('nickname') || '',
    userId: localStorage.getItem('userId') || ''
  }),
  actions: {
    setLogin({ token, role, nickname, userId }) {
      this.token = token
      this.role = role
      this.nickname = nickname
      this.userId = userId ? String(userId) : ''
      localStorage.setItem('token', token)
      localStorage.setItem('role', role)
      localStorage.setItem('nickname', nickname)
      if (this.userId) localStorage.setItem('userId', this.userId)
    },
    logout() {
      this.token = ''
      this.role = ''
      this.nickname = ''
      this.userId = ''
      localStorage.clear()
    }
  }
})
