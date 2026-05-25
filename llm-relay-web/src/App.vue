<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand">LLM Relay Console</div>
      <nav v-if="token" class="nav">
        <RouterLink to="/portal">Portal Home</RouterLink>
        <RouterLink to="/portal/keys">Portal Keys</RouterLink>
        <RouterLink to="/portal/playground">Portal Playground</RouterLink>
        <RouterLink to="/portal/usage">Portal Usage</RouterLink>
        <RouterLink to="/">Admin Dashboard</RouterLink>
        <RouterLink to="/playground">Admin Playground</RouterLink>
        <RouterLink to="/admin">Admin Config</RouterLink>
        <RouterLink to="/analytics">Admin Analytics</RouterLink>
        <RouterLink to="/admin/users">Admin Users</RouterLink>
        <button @click="logout">Logout</button>
      </nav>
    </header>
    <main class="page">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { auth } from './stores/auth'

const router = useRouter()
const token = computed(() => auth.token.value)

function logout() {
  auth.clear()
  router.push('/login')
}
</script>
