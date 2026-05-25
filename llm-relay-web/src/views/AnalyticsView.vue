<template>
  <section class="card">
    <div class="row">
      <h2>Analytics</h2>
      <select v-model.number="days" @change="load">
        <option :value="7">Last 7 days</option>
        <option :value="14">Last 14 days</option>
        <option :value="30">Last 30 days</option>
      </select>
    </div>
    <div class="stats">
      <div><span>Total Requests</span><strong>{{ overview.totalRequests }}</strong></div>
      <div><span>Success Requests</span><strong>{{ overview.successRequests }}</strong></div>
      <div><span>Success Rate</span><strong>{{ (overview.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>Total Cost</span><strong>{{ Number(overview.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Total Tokens</span><strong>{{ overview.totalTokens }}</strong></div>
      <div><span>Avg Latency</span><strong>{{ overview.avgLatencyMs }} ms</strong></div>
    </div>
  </section>

  <section class="card">
    <h2>Daily Trend</h2>
    <table>
      <thead>
        <tr><th>Day</th><th>Requests</th><th>Success</th><th>Cost</th><th>Tokens</th></tr>
      </thead>
      <tbody>
        <tr v-for="d in daily" :key="d.day">
          <td>{{ d.day }}</td>
          <td>{{ d.totalRequests }}</td>
          <td>{{ d.successRequests }}</td>
          <td>{{ Number(d.totalCost || 0).toFixed(6) }}</td>
          <td>{{ d.totalTokens }}</td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card">
    <h2>Top Models</h2>
    <table>
      <thead>
        <tr><th>Model</th><th>Requests</th><th>Success</th><th>Cost</th><th>Tokens</th></tr>
      </thead>
      <tbody>
        <tr v-for="m in models" :key="m.model">
          <td>{{ m.model }}</td>
          <td>{{ m.totalRequests }}</td>
          <td>{{ m.successRequests }}</td>
          <td>{{ Number(m.totalCost || 0).toFixed(6) }}</td>
          <td>{{ m.totalTokens }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { getMetricsDaily, getMetricsModels, getMetricsOverview } from '../api/relay'

const days = ref(7)
const overview = reactive({
  totalRequests: 0,
  successRequests: 0,
  successRate: 0,
  totalCost: 0,
  totalTokens: 0,
  avgLatencyMs: 0,
})
const daily = ref<any[]>([])
const models = ref<any[]>([])

async function load() {
  const [ov, d, m] = await Promise.all([
    getMetricsOverview(days.value),
    getMetricsDaily(days.value),
    getMetricsModels(days.value, 10),
  ])
  Object.assign(overview, ov.data || {})
  daily.value = d.data || []
  models.value = m.data || []
}

onMounted(load)
</script>

