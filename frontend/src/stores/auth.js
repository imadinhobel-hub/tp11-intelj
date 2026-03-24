import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'
import router from '../router/index.js'

export const useAuthStore = defineStore('auth', () => {
  const token    = ref(localStorage.getItem('token') || null)
  const userId   = ref(localStorage.getItem('userId') || null)
  const username = ref(localStorage.getItem('username') || null)
  const role     = ref(localStorage.getItem('role') || null)

  const isAuthenticated = computed(() => !!token.value)
  const isAdmin         = computed(() => role.value === 'ADMIN')

  function setAuth(data) {
    token.value    = data.token
    userId.value   = String(data.userId)
    username.value = data.username
    role.value     = data.role

    localStorage.setItem('token',    data.token)
    localStorage.setItem('userId',   data.userId)
    localStorage.setItem('username', data.username)
    localStorage.setItem('role',     data.role)

    axios.defaults.headers.common['Authorization'] = `Bearer ${data.token}`
  }

  async function login(usernameVal, password) {
    const res = await axios.post('/api/auth/login', { username: usernameVal, password })
    setAuth(res.data)
    router.push('/movies')
  }

  async function register(usernameVal, email, password) {
    const res = await axios.post('/api/auth/register', { username: usernameVal, email, password })
    setAuth(res.data)
    router.push('/movies')
  }

  function logout() {
    token.value = username.value = userId.value = role.value = null
    localStorage.clear()
    delete axios.defaults.headers.common['Authorization']
    router.push('/login')
  }

  if (token.value) {
    axios.defaults.headers.common['Authorization'] = `Bearer ${token.value}`
  }

  return { token, userId, username, role, isAuthenticated, isAdmin, login, register, logout }
})
