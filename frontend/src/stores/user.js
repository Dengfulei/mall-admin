import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    profile: JSON.parse(localStorage.getItem('profile') || '{}')
  }),
  actions: {
    setLogin(data) {
      this.token = data.token
      this.profile = data
      localStorage.setItem('token', data.token)
      localStorage.setItem('profile', JSON.stringify(data))
    },
    logout() {
      this.token = ''
      this.profile = {}
      localStorage.removeItem('token')
      localStorage.removeItem('profile')
    },
    hasPermission(permission) {
      return (this.profile.permissions || []).includes(permission)
    }
  }
})
