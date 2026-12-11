<template>
  <section class="card"><h2>{{ $t('usage.title') }}</h2>
    <div class="stats"><div><span>{{ $t('totalRequests') }}</span><strong>{{ stats.totalRequests }}</strong></div>
      <div><span>Success</span><strong>{{ stats.successRequests }}</strong></div>
      <div><span>{{ $t('successRate') }}</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>{{ $t('totalCost') }}</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
      <div><span>Avg Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div></div></section>
  <section class="card"><h2>{{ $t('usage.ledger') }}</h2><table><thead><tr>
    <th>{{ $t('usage.time') }}</th><th>{{ $t('usage.type') }}</th><th>{{ $t('usage.amount') }}</th>
    <th>{{ $t('usage.before') }}</th><th>{{ $t('usage.after') }}</th><th>{{ $t('usage.note') }}</th></tr></thead>
    <tbody><tr v-for="item in ledgerRecords" :key="item.id"><td>{{ item.createdAt }}</td><td>{{ item.changeType }}</td>
      <td :class="item.changeType === 'CREDIT' ? 'text-green' : 'text-red'">{{ item.changeType === 'CREDIT' ? '+' : '' }}{{ Number(item.amount).toFixed(6) }}</td>
      <td>{{ Number(item.balanceBefore).toFixed(6) }}</td><td>{{ Number(item.balanceAfter).toFixed(6) }}</td><td>{{ item.note || '-' }}</td></tr>
      <tr v-if="ledgerRecords.length === 0"><td colspan="6" class="empty">{{ $t('usage.no_records') }}</td></tr></tbody></table>
    <div class="pager" v-if="ledgerTotal > ledgerSize">
      <button :disabled="ledgerCurrent <= 1" @click="loadLedger(ledgerCurrent - 1)">{{ $t('usage.prev') }}</button>
      <span>Page {{ ledgerCurrent }} / {{ totalPages }}</span>
      <button :disabled="ledgerCurrent >= totalPages" @click="loadLedger(ledgerCurrent + 1)">{{ $t('usage.next') }}</button></div></section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, computed } from 'vue'
import { getMyRequestStats, getMyLedger } from '../api/relay'
import { i18n } from '../stores/i18n'

const stats = reactive({ totalRequests: 0, successRequests: 0, successRate: 0, totalCost: 0, totalTokens: 0, avgLatencyMs: 0 })
const ledgerRecords = ref<any[]>([]); const ledgerCurrent = ref(1); const ledgerSize = 20; const ledgerTotal = ref(0)
const totalPages = computed(() => Math.ceil(ledgerTotal.value / ledgerSize))

function $t(key: string) { return i18n.t(key) }

async function loadStats() { const res = await getMyRequestStats(); Object.assign(stats, res.data || {}) }
async function loadLedger(page = 1) { const res = await getMyLedger(page, ledgerSize); if (res.code === 0 && res.data) { ledgerRecords.value = res.data.records || []; ledgerCurrent.value = res.data.current; ledgerTotal.value = res.data.total } }
onMounted(() => { loadStats(); loadLedger(1) })
</script>

<style scoped>
.text-green { color: #22c55e; } .text-red { color: #ef4444; } .empty { text-align: center; color: #888; padding: 16px; }
.pager { display: flex; align-items: center; gap: 12px; justify-content: center; margin-top: 12px; }
.pager button { padding: 4px 12px; } .pager button:disabled { opacity: 0.4; cursor: not-allowed; }
</style>
