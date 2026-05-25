<template>
  <section class="card">
    <h2>Create User</h2>
    <form class="row" @submit.prevent="createUser">
      <input v-model="form.username" placeholder="username" />
      <input v-model="form.password" placeholder="password" />
      <input v-model="form.nickname" placeholder="nickname" />
      <button>Create</button>
    </form>
  </section>

  <section class="card">
    <h2>User List</h2>
    <table>
      <thead>
        <tr>
          <th>ID</th><th>Username</th><th>Nickname</th><th>Balance</th><th>Status</th><th>Recharge</th><th>Stats(30d)</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="u in users" :key="u.id">
          <td>{{ u.id }}</td>
          <td>{{ u.username }}</td>
          <td>{{ u.nickname }}</td>
          <td>{{ Number(u.balance || 0).toFixed(6) }} {{ u.currency }}</td>
          <td>{{ u.status === 1 ? 'Enabled' : 'Disabled' }}</td>
          <td>
            <div class="row">
              <input v-model.number="rechargeMap[u.id]" type="number" step="0.01" placeholder="amount" />
              <button @click="recharge(u.id)">Add</button>
            </div>
          </td>
          <td>
            <button @click="loadStats(u.id)">View</button>
          </td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card" v-if="stats">
    <h2>User Stats</h2>
    <div class="stats">
      <div><span>Total</span><strong>{{ stats.totalRequests }}</strong></div>
      <div><span>Success</span><strong>{{ stats.successRequests }}</strong></div>
      <div><span>Rate</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>Cost</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
      <div><span>Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { adminCreateUser, adminListUsers, adminRechargeUser, adminUserStats } from '../api/relay'

const users = ref<any[]>([])
const rechargeMap = reactive<Record<number, number>>({})
const stats = ref<any>(null)
const form = reactive({ username: '', password: '', nickname: '' })

async function load() {
  const res = await adminListUsers()
  users.value = res.data || []
}

async function createUser() {
  if (!form.username || !form.password || !form.nickname) return
  await adminCreateUser({ ...form })
  form.username = ''
  form.password = ''
  form.nickname = ''
  await load()
}

async function recharge(userId: number) {
  const amount = rechargeMap[userId]
  if (!amount || amount <= 0) return
  await adminRechargeUser(userId, amount)
  rechargeMap[userId] = 0
  await load()
}

async function loadStats(userId: number) {
  const res = await adminUserStats(userId, 30)
  stats.value = res.data
}

onMounted(load)
</script>

