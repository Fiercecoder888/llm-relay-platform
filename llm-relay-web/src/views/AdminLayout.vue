<template>
  <div class="admin-shell">
    <header class="admin-header">
      <div class="admin-logo">{{ $t('app.admin') }}</div>
      <nav class="admin-nav">
        <RouterLink to="/admin">{{ $t('portal.dashboard') }}</RouterLink>
        <RouterLink to="/admin/config">{{ $t('admin.config') }}</RouterLink>
        <RouterLink to="/admin/analytics">{{ $t('admin.analytics') }}</RouterLink>
        <RouterLink to="/admin/users">{{ $t('admin.users') }}</RouterLink>
        <RouterLink to="/portal">{{ $t('portal.dashboard') }}</RouterLink>
      </nav>
      <button class="lang-btn" @click="i18n.toggle()">{{ i18n.opposite.value === 'zh' ? '中' : 'EN' }}</button>
      <button class="logout-btn" @click="logout">{{ $t('logout') }}</button>
    </header>
    <main class="admin-page"><RouterView /></main>
  </div>
  <div class="toast-container">
    <div v-for="t in toasts" :key="t.id" :class="['toast', `toast-${t.type}`]">{{ t.message }}</div>
  </div>
</template>

<script setup lang="ts">
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { auth } from '../stores/auth'
import { i18n } from '../stores/i18n'
import { toast } from '../stores/toast'

const router = useRouter()
const toasts = toast.list

function $t(key: string, params?: Record<string, string | number>) { return i18n.t(key, params) }

function logout() { auth.clear(); router.push('/login') }
</script>

<style scoped>
.admin-shell { min-height: 100vh; background: #f5f7fb; }
.admin-header {
  display: flex; align-items: center; gap: 24px;
  padding: 12px 24px; background: #fff;
  border-bottom: 1px solid #e5e7eb;
  position: sticky; top: 0; z-index: 100;
}
.admin-logo { font-weight: 800; font-size: 18px; color: #111827; }
.admin-nav { display: flex; gap: 4px; }
.admin-nav a {
  padding: 6px 14px; border-radius: 6px; text-decoration: none;
  color: #374151; font-size: 14px; font-weight: 500; transition: background .15s;
}
.admin-nav a:hover { background: #f3f4f6; }
.admin-nav a.router-link-active { background: #f3f4f6; color: #111827; }
.lang-btn {
  background: transparent; color: #6b7280; border: 1px solid #d1d5db;
  padding: 4px 8px; font-size: 12px; border-radius: 4px; cursor: pointer;
  font-weight: 600; min-width: 32px; margin-left: auto;
}
.lang-btn:hover { border-color: #2563eb; color: #2563eb; }
.logout-btn {
  background: transparent; color: #6b7280; border: 1px solid #d1d5db;
  padding: 4px 12px; font-size: 13px; border-radius: 6px; cursor: pointer;
}
.logout-btn:hover { color: #dc2626; border-color: #fca5a5; }
.admin-page { padding: 20px; max-width: 1100px; margin: 0 auto; }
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
