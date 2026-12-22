import { defineStore } from 'pinia'

// 登录态 store：token 与角色同时持久化到 localStorage，刷新页面不丢失
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    role: localStorage.getItem('role') || '',
    nickname: localStorage.getItem('nickname') || ''
  }),
  actions: {
    setLogin({ token, role, nickname }) {
      this.token = token
      this.role = role
      this.nickname = nickname
      localStorage.setItem('token', token)
      localStorage.setItem('role', role)
      localStorage.setItem('nickname', nickname)
    },
    logout() {
      this.token = ''
      this.role = ''
      this.nickname = ''
      localStorage.clear()
    }
  }
})
