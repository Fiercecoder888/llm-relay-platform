<template>
  <section class="card">
    <h2>My Usage</h2>
    <div class="stats">
      <div><span>Total Requests</span><strong>{{ stats.totalRequests }}</strong></div>
      <div><span>Success Requests</span><strong>{{ stats.successRequests }}</strong></div>
      <div><span>Success Rate</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>Total Cost</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Total Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
      <div><span>Avg Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { getMyRequestStats } from '../api/relay'

const stats = reactive({
  totalRequests: 0,
  successRequests: 0,
  successRate: 0,
  totalCost: 0,
  totalTokens: 0,
  avgLatencyMs: 0,
})

async function load() {
  const res = await getMyRequestStats()
  Object.assign(stats, res.data || {})
}

onMounted(load)
</script>

