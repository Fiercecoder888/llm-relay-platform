<template>
  <div class="register-page">
    <div class="register-card">
      <h1>{{ $t('register.title') }}</h1>
      <p class="muted">{{ $t('register.subtitle') }}</p>
      <form class="form" @submit.prevent="onRegister">
        <input v-model="form.username" :placeholder="$t('register.username')" />
        <input v-model="form.nickname" :placeholder="$t('register.nickname')" />
        <input v-model="form.password" type="password" :placeholder="$t('register.password')" />
        <input v-model="form.confirmPassword" type="password" :placeholder="$t('register.confirm')" />
        <button type="submit" :disabled="loading">{{ loading ? $t('register.creating') : $t('register.button') }}</button>
      </form>
      <p class="muted" style="margin-top:16px; text-align:center">
        {{ $t('register.hasacct') }} <RouterLink to="/login">{{ $t('register.signin') }}</RouterLink>
      </p>
      <div style="text-align:center; margin-top:8px">
        <button class="lang-btn" @click="i18n.toggle()">{{ i18n.opposite.value === 'zh' ? '中文' : 'English' }}</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { http } from '../api/http'
import { auth } from '../stores/auth'
import { i18n } from '../stores/i18n'
import { toast } from '../stores/toast'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })

function $t(key: string) { return i18n.t(key) }

async function onRegister() {
  if (!form.username || !form.nickname || !form.password) { toast.error($t('register.fillall')); return }
  if (form.password !== form.confirmPassword) { toast.error($t('register.mismatch')); return }
  if (form.password.length < 6) { toast.error($t('register.short')); return }
  loading.value = true
  try {
    const { data } = await http.post('/auth/register', { username: form.username, nickname: form.nickname, password: form.password })
    if (data.code === 0 && data.data?.accessToken) {
      auth.setToken(data.data.accessToken)
      toast.success($t('register.created'))
      router.push('/portal')
    } else {
      toast.error(data.message || 'Registration failed')
    }
  } catch {} finally { loading.value = false }
}
</script>

<style scoped>
.register-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #0f172a 100%); }
.register-card { background: #fff; border-radius: 12px; padding: 40px; width: 420px; box-shadow: 0 20px 60px rgba(0,0,0,.3); }
.register-card h1 { font-size: 24px; margin-bottom: 4px; }
.lang-btn {
  background: transparent; color: #6b7280; border: 1px solid #d1d5db;
  padding: 6px 14px; font-size: 13px; border-radius: 6px; cursor: pointer;
}
.lang-btn:hover { border-color: #2563eb; color: #2563eb; }
</style>
