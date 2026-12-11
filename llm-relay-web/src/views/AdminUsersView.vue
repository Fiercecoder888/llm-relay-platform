<template>
  <section class="card">
    <h2>{{ $t('admin.users.create') }}</h2>
    <form class="row" @submit.prevent="createUser">
      <input v-model="form.username" :placeholder="$t('admin.users.username')" />
      <input v-model="form.password" :placeholder="$t('admin.users.password')" />
      <input v-model="form.nickname" :placeholder="$t('admin.users.nickname')" />
      <button>{{ $t('admin.users.create_btn') }}</button>
    </form>
  </section>

  <section class="card">
    <h2>{{ $t('admin.users.list') }}</h2>
    <table>
      <thead>
        <tr>
          <th>ID</th><th>{{ $t('user.username') }}</th><th>{{ $t('user.nickname') }}</th><th>{{ $t('user.balance') }}</th><th>{{ $t('keys.status') }}</th><th>{{ $t('admin.users.recharge') }}</th><th>{{ $t('admin.users.stats') }}</th><th>{{ $t('admin.users.ledger') }}</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="u in users" :key="u.id">
          <td>{{ u.id }}</td>
          <td><RouterLink :to="`/admin/users/${u.id}`">{{ u.username }}</RouterLink></td>
          <td>{{ u.nickname }}</td>
          <td>{{ Number(u.balance || 0).toFixed(6) }} {{ u.currency }}</td>
          <td>{{ u.status === 1 ? $t('keys.enabled') : $t('keys.disabled') }}</td>
          <td>
            <div class="row">
              <input v-model.number="rechargeMap[u.id]" type="number" step="0.01" :placeholder="$t('admin.users.amount')" />
              <button @click="recharge(u.id)">{{ $t('admin.users.add') }}</button>
            </div>
          </td>
          <td>
            <button @click="loadStats(u.id)">View</button>
          </td>
          <td>
            <button @click="loadLedger(u.id)">View</button>
          </td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card" v-if="stats">
    <h2>User Stats</h2>
    <div class="stats">
      <div><span>{{ $t('totalRequests') }}</span><strong>{{ stats.totalRequests }}</strong></div>
      <div><span>Success</span><strong>{{ stats.successRequests }}</strong></div>
      <div><span>{{ $t('successRate') }}</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>{{ $t('totalCost') }}</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
      <div><span>Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div>
    </div>
  </section>

  <section class="card" v-if="ledgerUserId">
    <h2>{{ $t('user.ledger') }} (ID: {{ ledgerUserId }})</h2>
    <table>
      <thead>
        <tr>
          <th>{{ $t('usage.time') }}</th><th>{{ $t('usage.type') }}</th><th>{{ $t('usage.amount') }}</th><th>{{ $t('usage.before') }}</th><th>{{ $t('usage.after') }}</th><th>{{ $t('usage.note') }}</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in ledgerRecords" :key="item.id">
          <td>{{ item.createdAt }}</td>
          <td>{{ item.changeType }}</td>
          <td :class="item.changeType === 'CREDIT' ? 'text-green' : 'text-red'">
            {{ item.changeType === 'CREDIT' ? '+' : '' }}{{ Number(item.amount).toFixed(6) }}
          </td>
          <td>{{ Number(item.balanceBefore).toFixed(6) }}</td>
          <td>{{ Number(item.balanceAfter).toFixed(6) }}</td>
          <td>{{ item.note || '-' }}</td>
        </tr>
        <tr v-if="ledgerRecords.length === 0">
          <td colspan="6" class="empty">{{ $t('usage.no_records') }}</td>
        </tr>
      </tbody>
    </table>
    <div class="pager" v-if="ledgerTotal > ledgerSize">
      <button :disabled="ledgerCurrent <= 1" @click="fetchLedger(ledgerUserId!, ledgerCurrent - 1)">{{ $t('usage.prev') }}</button>
      <span>{{ $t('usage.page', { current: ledgerCurrent, total: totalLedgerPages }) }}</span>
      <button :disabled="ledgerCurrent >= totalLedgerPages" @click="fetchLedger(ledgerUserId!, ledgerCurrent + 1)">{{ $t('usage.next') }}</button>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, computed } from 'vue'
import { RouterLink } from 'vue-router'
import { adminCreateUser, adminListUsers, adminRechargeUser, adminUserStats, adminUserLedger } from '../api/relay'
import { i18n } from '../stores/i18n'

const users = ref<any[]>([])
const rechargeMap = reactive<Record<number, number>>({})
const stats = ref<any>(null)
const form = reactive({ username: '', password: '', nickname: '' })

const ledgerUserId = ref<number | null>(null)
const ledgerRecords = ref<any[]>([])
const ledgerCurrent = ref(1)
const ledgerSize = 20
const ledgerTotal = ref(0)
const totalLedgerPages = computed(() => Math.ceil(ledgerTotal.value / ledgerSize))

function $t(key: string, params?: Record<string, string | number>) { return i18n.t(key, params) }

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

async function loadLedger(userId: number) {
  ledgerUserId.value = userId
  await fetchLedger(userId, 1)
}

async function fetchLedger(userId: number, page: number) {
  const res = await adminUserLedger(userId, page, ledgerSize)
  if (res.code === 0 && res.data) {
    ledgerRecords.value = res.data.records || []
    ledgerCurrent.value = res.data.current
    ledgerTotal.value = res.data.total
  }
}

onMounted(load)
</script>

<style scoped>
.text-green { color: #22c55e; }
.text-red { color: #ef4444; }
.empty { text-align: center; color: #888; padding: 16px; }
.pager { display: flex; align-items: center; gap: 12px; justify-content: center; margin-top: 12px; }
.pager button { padding: 4px 12px; }
.pager button:disabled { opacity: 0.4; cursor: not-allowed; }
</style>
