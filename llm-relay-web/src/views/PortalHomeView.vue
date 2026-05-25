<template>
  <section class="card">
    <h2>Portal Home</h2>
    <p class="muted">This is the user-facing portal summary.</p>
    <div class="stats">
      <div><span>Balance</span><strong>{{ balance }} {{ currency }}</strong></div>
      <div><span>Total Requests</span><strong>{{ stats.totalRequests }}</strong></div>
      <div><span>Success Rate</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>Total Cost</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Total Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
      <div><span>Avg Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { getAccount, getMyRequestStats } from '../api/relay'

const balance = ref('0.000000')
const currency = ref('USD')
const stats = reactive({
  totalRequests: 0,
  successRequests: 0,
  successRate: 0,
  totalCost: 0,
  totalTokens: 0,
  avgLatencyMs: 0,
})

async function load() {
  const [acc, st] = await Promise.all([getAccount(), getMyRequestStats()])
  balance.value = Number(acc.data?.balance ?? 0).toFixed(6)
  currency.value = acc.data?.currency || 'USD'
  Object.assign(stats, st.data || {})
}

onMounted(load)
</script>

