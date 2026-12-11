<template>
  <div v-if="loading">Loading...</div>
  <div v-else-if="!user" class="empty">{{ $t('user.not_found') }}</div>
  <div v-else class="user-detail">
    <div class="breadcrumb">
      <RouterLink to="/admin/users">{{ $t('admin.users') }}</RouterLink> / {{ user.username }}
    </div>

    <div class="dash-grid">
      <div class="dash-card">
        <div class="dash-label">{{ $t('user.id') }}</div>
        <div class="dash-value">{{ user.id }}</div>
      </div>
      <div class="dash-card">
        <div class="dash-label">{{ $t('user.username') }}</div>
        <div class="dash-value">{{ user.username }}</div>
      </div>
      <div class="dash-card">
        <div class="dash-label">{{ $t('user.nickname') }}</div>
        <div class="dash-value">{{ user.nickname }}</div>
      </div>
      <div class="dash-card balance">
        <div class="dash-label">{{ $t('user.balance') }}</div>
        <div class="dash-value">{{ Number(user.balance || 0).toFixed(2) }} {{ user.currency }}</div>
      </div>
    </div>

    <div class="row-gap">
      <section class="card">
        <h2>{{ $t('user.recharge') }}</h2>
        <div class="row">
          <input v-model.number="rechargeAmount" type="number" step="0.01" :placeholder="$t('admin.users.amount')" />
          <button @click="onRecharge">{{ $t('user.recharge_btn') }}</button>
        </div>
      </section>

      <section class="card">
        <h2>Stats (30d)</h2>
        <div class="stats" v-if="stats">
          <div><span>{{ $t('totalRequests') }}</span><strong>{{ stats.totalRequests }}</strong></div>
          <div><span>Success</span><strong>{{ stats.successRequests }}</strong></div>
          <div><span>{{ $t('successRate') }}</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
          <div><span>{{ $t('totalCost') }}</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
          <div><span>Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
          <div><span>Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div>
        </div>
      </section>
    </div>

    <section class="card">
      <h2>{{ $t('user.apikeys') }}</h2>
      <table>
        <thead><tr><th>ID</th><th>{{ $t('keys.name_col') }}</th><th>{{ $t('keys.prefix') }}</th><th>{{ $t('keys.status') }}</th></tr></thead>
        <tbody>
          <tr v-for="k in userKeys" :key="k.id">
            <td>{{ k.id }}</td>
            <td>{{ k.name }}</td>
            <td>{{ k.keyPrefix }}</td>
            <td>{{ k.status === 1 ? $t('keys.enabled') : $t('keys.disabled') }}</td>
          </tr>
          <tr v-if="userKeys.length === 0"><td colspan="4" class="empty">{{ $t('user.no_keys') }}</td></tr>
        </tbody>
      </table>
    </section>

    <section class="card">
      <h2>{{ $t('admin.users.ledger') }}</h2>
      <table>
        <thead><tr><th>{{ $t('usage.time') }}</th><th>{{ $t('usage.type') }}</th><th>{{ $t('usage.amount') }}</th><th>{{ $t('usage.before') }}</th><th>{{ $t('usage.after') }}</th><th>{{ $t('usage.note') }}</th></tr></thead>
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
          <tr v-if="ledgerRecords.length === 0"><td colspan="6" class="empty">{{ $t('usage.no_records') }}</td></tr>
        </tbody>
      </table>
      <div class="pager" v-if="ledgerTotal > ledgerSize">
        <button :disabled="ledgerCurrent <= 1" @click="fetchLedger(ledgerCurrent - 1)">{{ $t('usage.prev') }}</button>
        <span>{{ $t('usage.page', { current: ledgerCurrent, total: totalLedgerPages }) }}</span>
        <button :disabled="ledgerCurrent >= totalLedgerPages" @click="fetchLedger(ledgerCurrent + 1)">{{ $t('usage.next') }}</button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { http } from '../api/http'
import { adminUserStats, adminUserLedger, adminRechargeUser } from '../api/relay'
import { toast } from '../stores/toast'
import { i18n } from '../stores/i18n'

const route = useRoute()
const userId = Number(route.params.id)
const loading = ref(true)
const user = ref<any>(null)
const stats = ref<any>(null)
const userKeys = ref<any[]>([])
const rechargeAmount = ref(0)

const ledgerRecords = ref<any[]>([])
const ledgerCurrent = ref(1)
const ledgerSize = 20
const ledgerTotal = ref(0)
const totalLedgerPages = computed(() => Math.ceil(ledgerTotal.value / ledgerSize))

function $t(key: string, params?: Record<string, string | number>) { return i18n.t(key, params) }

async function load() {
  try {
    const [detail, s, keys] = await Promise.all([
      http.get(`/admin/users/${userId}`),
      adminUserStats(userId, 30),
      http.get(`/admin/users/${userId}/keys`),
    ])
    user.value = detail.data?.data
    stats.value = s.data
    userKeys.value = keys.data?.data || []
    await fetchLedger(1)
  } finally {
    loading.value = false
  }
}

async function onRecharge() {
  if (!rechargeAmount.value || rechargeAmount.value <= 0) {
    toast.error($t('user.amount_positive'))
    return
  }
  await adminRechargeUser(userId, rechargeAmount.value)
  toast.success($t('user.recharged'))
  rechargeAmount.value = 0
  await load()
}

async function fetchLedger(page: number) {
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
.breadcrumb { font-size: 13px; color: #6b7280; margin-bottom: 16px; }
.breadcrumb a { color: #2563eb; text-decoration: none; }
.dash-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 16px; }
.dash-card {
  background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; padding: 16px;
}
.dash-card.balance { border-left: 4px solid #2563eb; }
.dash-label { font-size: 12px; color: #6b7280; text-transform: uppercase; margin-bottom: 4px; }
.dash-value { font-size: 20px; font-weight: 700; }
.row-gap { display: flex; flex-direction: column; gap: 14px; margin-bottom: 14px; }
.text-green { color: #22c55e; }
.text-red { color: #ef4444; }
.empty { color: #9ca3af; text-align: center; padding: 16px; }
.pager { display: flex; align-items: center; gap: 12px; justify-content: center; margin-top: 12px; }
.pager button { padding: 4px 12px; }
.pager button:disabled { opacity: 0.4; cursor: not-allowed; }
</style>
