import axios from 'axios'
import { auth } from '../stores/auth'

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
    if (err?.response?.status === 401) {
      auth.clear()
      window.location.href = '/login'
    }
    return Promise.reject(err)
  },
)

