<template>
  <div class="portal-shell">
    <header class="portal-header">
      <RouterLink to="/portal" class="portal-logo">{{ $t('app.name') }}</RouterLink>
      <nav class="portal-nav">
        <RouterLink to="/portal">{{ $t('portal.dashboard') }}</RouterLink>
        <RouterLink to="/portal/models">{{ $t('portal.models') }}</RouterLink>
        <RouterLink to="/portal/keys">{{ $t('portal.keys') }}</RouterLink>
        <RouterLink to="/portal/playground">{{ $t('portal.playground') }}</RouterLink>
        <RouterLink to="/portal/usage">{{ $t('portal.usage') }}</RouterLink>
      </nav>
      <div class="portal-right">
        <span class="balance-badge">${{ balance }}</span>
        <button class="lang-btn" @click="i18n.toggle()">{{ i18n.opposite.value === 'zh' ? '中' : 'EN' }}</button>
        <button class="logout-btn" @click="logout">{{ $t('logout') }}</button>
      </div>
    </header>
    <main class="portal-page">
      <RouterView />
    </main>
  </div>
  <div class="toast-container">
    <div v-for="t in toasts" :key="t.id" :class="['toast', `toast-${t.type}`]">{{ t.message }}</div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { auth } from '../stores/auth'
import { i18n } from '../stores/i18n'
import { toast } from '../stores/toast'
import { getAccount } from '../api/relay'

const router = useRouter()
const toasts = toast.list
const balance = ref('0.00')

function $t(key: string, params?: Record<string, string | number>) { return i18n.t(key, params) }

async function loadBalance() {
  try {
    const res = await getAccount()
    balance.value = Number(res.data?.balance ?? 0).toFixed(2)
  } catch {}
}

function logout() { auth.clear(); router.push('/login') }

onMounted(loadBalance)
</script>

<style scoped>
.portal-shell { min-height: 100vh; background: #f5f7fb; }
.portal-header {
  display: flex; align-items: center; gap: 24px;
  padding: 12px 24px; background: #fff;
  border-bottom: 1px solid #e5e7eb;
  position: sticky; top: 0; z-index: 100;
}
.portal-logo { font-weight: 800; font-size: 18px; color: #2563eb; text-decoration: none; }
.portal-nav { display: flex; gap: 4px; }
.portal-nav a {
  padding: 6px 14px; border-radius: 6px; text-decoration: none;
  color: #374151; font-size: 14px; font-weight: 500; transition: background .15s;
}
.portal-nav a:hover { background: #f3f4f6; }
.portal-nav a.router-link-active { background: #eff6ff; color: #2563eb; }
.portal-right { margin-left: auto; display: flex; align-items: center; gap: 12px; }
.balance-badge {
  background: #eff6ff; color: #1d4ed8; padding: 4px 12px;
  border-radius: 20px; font-size: 13px; font-weight: 600;
}
.lang-btn {
  background: transparent; color: #6b7280; border: 1px solid #d1d5db;
  padding: 4px 8px; font-size: 12px; border-radius: 4px; cursor: pointer;
  font-weight: 600; min-width: 32px;
}
.lang-btn:hover { border-color: #2563eb; color: #2563eb; }
.logout-btn {
  background: transparent; color: #6b7280; border: 1px solid #d1d5db;
  padding: 4px 12px; font-size: 13px; border-radius: 6px; cursor: pointer;
}
.logout-btn:hover { color: #dc2626; border-color: #fca5a5; }
.portal-page { padding: 24px; }
.toast-container {
  position: fixed; top: 16px; right: 16px; z-index: 9999;
  display: flex; flex-direction: column; gap: 8px;
}
.toast { padding: 10px 20px; border-radius: 6px; color: #fff; font-size: 14px; box-shadow: 0 2px 8px rgba(0,0,0,.15); animation: slideIn .25s ease; }
.toast-success { background: #22c55e; }
.toast-error { background: #ef4444; }
.toast-info { background: #3b82f6; }
@keyframes slideIn { from { opacity: 0; transform: translateX(40px); } to { opacity: 1; transform: translateX(0); } }
</style>
