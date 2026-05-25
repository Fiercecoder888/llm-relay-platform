<template>
  <section class="card auth-card">
    <h1>登录中转站</h1>
    <p class="muted">使用后端账号登录，默认 admin / 123456</p>
    <form @submit.prevent="submit" class="form">
      <input v-model="username" placeholder="用户名" />
      <input v-model="password" type="password" placeholder="密码" />
      <button :disabled="loading">{{ loading ? '登录中...' : '登录' }}</button>
    </form>
    <p v-if="error" class="error">{{ error }}</p>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/relay'
import { auth } from '../stores/auth'

const router = useRouter()
const username = ref('admin')
const password = ref('123456')
const loading = ref(false)
const error = ref('')

async function submit() {
  loading.value = true
  error.value = ''
  try {
    const res = await login(username.value, password.value)
    if (res.code !== 0 || !res.data?.accessToken) throw new Error(res.message || '登录失败')
    auth.setToken(res.data.accessToken)
    router.push('/')
  } catch (e: any) {
    error.value = e?.response?.data?.message || e?.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

