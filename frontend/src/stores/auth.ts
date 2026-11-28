import { defineStore } from 'pinia'
import { auth as authApi, setToken } from '../api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') as string | null,
    username: localStorage.getItem('username') as string | null,
    role: localStorage.getItem('role') as string | null,
    error: '' as string,
    loading: false
  }),
  getters: {
    isAuthed: (s) => !!s.token,
    isAdmin: (s) => s.role === 'ADMIN'
  },
  actions: {
    async login(username: string, password: string): Promise<boolean> {
      this.error = ''
      this.loading = true
      try {
        const r = await authApi.login(username, password)
        this.token = r.token
        this.username = r.username
        this.role = r.role
        setToken(r.token)
        localStorage.setItem('username', r.username)
        localStorage.setItem('role', r.role)
        return true
      } catch (e) {
        this.error = (e as Error).message || String(e)
        return false
      } finally {
        this.loading = false
      }
    },
    logout() {
      this.token = null
      this.username = null
      this.role = null
      setToken(null)
      localStorage.removeItem('username')
      localStorage.removeItem('role')
    }
  }
})
