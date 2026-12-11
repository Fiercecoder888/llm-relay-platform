<template>
  <div class="login-page">
    <div class="login-card">
      <h1>{{ $t('login.title') }}</h1>
      <p class="muted">{{ $t('login.subtitle') }}</p>
      <form @submit.prevent="submit" class="form">
        <input v-model="username" :placeholder="$t('login.username')" />
        <input v-model="password" type="password" :placeholder="$t('login.password')" />
        <button :disabled="loading">{{ loading ? $t('login.signing') : $t('login.button') }}</button>
      </form>
      <p v-if="error" class="error">{{ error }}</p>
      <p class="muted" style="margin-top:16px; text-align:center">
        {{ $t('login.noreg') }} <RouterLink to="/register">{{ $t('login.signup') }}</RouterLink>
      </p>
      <div style="text-align:center; margin-top:8px">
        <button class="lang-btn" @click="i18n.toggle()">{{ i18n.opposite.value === 'zh' ? '中文' : 'English' }}</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/relay'
import { auth } from '../stores/auth'
import { i18n } from '../stores/i18n'

const router = useRouter()
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

function $t(key: string) { return i18n.t(key) }

async function submit() {
  loading.value = true
  error.value = ''
  try {
    const res = await login(username.value, password.value)
    if (res.code !== 0 || !res.data?.accessToken) throw new Error(res.message || 'Login failed')
    auth.setToken(res.data.accessToken)
    router.push('/portal')
  } catch (e: any) {
    error.value = e?.response?.data?.message || e?.message || 'Login failed'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #0f172a 100%); }
.login-card { background: #fff; border-radius: 12px; padding: 40px; width: 420px; box-shadow: 0 20px 60px rgba(0,0,0,.3); }
.login-card h1 { font-size: 24px; margin-bottom: 4px; }
.lang-btn {
  background: transparent; color: #6b7280; border: 1px solid #d1d5db;
  padding: 6px 14px; font-size: 13px; border-radius: 6px; cursor: pointer;
}
.lang-btn:hover { border-color: #2563eb; color: #2563eb; }
</style>
