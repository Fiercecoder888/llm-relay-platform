import axios from 'axios'
import { auth } from '../stores/auth'
import { toast } from '../stores/toast'

export const http = axios.create({
  baseURL: '/api',
  timeout: 20000,
})

http.interceptors.request.use((config) => {
  const token = auth.token.value
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (resp) => resp,
  (err) => {
    const msg = err?.response?.data?.message || err?.message || 'Request failed'
    if (err?.response?.status === 401) {
      auth.clear()
      window.location.href = '/login'
    } else {
      toast.error(msg)
    }
    return Promise.reject(err)
  },
)
