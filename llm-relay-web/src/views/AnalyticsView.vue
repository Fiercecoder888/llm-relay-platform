<template>
  <section class="card">
    <div class="row">
      <h2>{{ $t('analytics.title') }}</h2>
      <select v-model.number="days" @change="load">
        <option :value="7">{{ $t('analytics.last7') }}</option>
        <option :value="14">{{ $t('analytics.last14') }}</option>
        <option :value="30">{{ $t('analytics.last30') }}</option>
      </select>
    </div>
    <div class="stats">
      <div><span>{{ $t('analytics.total_requests') }}</span><strong>{{ overview.totalRequests }}</strong></div>
      <div><span>{{ $t('analytics.success_requests') }}</span><strong>{{ overview.successRequests }}</strong></div>
      <div><span>{{ $t('successRate') }}</span><strong>{{ (overview.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>{{ $t('totalCost') }}</span><strong>{{ Number(overview.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Tokens</span><strong>{{ overview.totalTokens }}</strong></div>
      <div><span>Avg Latency</span><strong>{{ overview.avgLatencyMs }} ms</strong></div>
    </div>
  </section>

  <section class="card">
    <h2>{{ $t('analytics.daily_trend') }}</h2>
    <table>
      <thead>
        <tr><th>{{ $t('analytics.day') }}</th><th>{{ $t('analytics.requests') }}</th><th>{{ $t('analytics.success') }}</th><th>{{ $t('totalCost') }}</th><th>Tokens</th></tr>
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
    <h2>{{ $t('analytics.top_models') }}</h2>
    <table>
      <thead>
        <tr><th>{{ $t('analytics.model') }}</th><th>{{ $t('analytics.requests') }}</th><th>{{ $t('analytics.success') }}</th><th>{{ $t('totalCost') }}</th><th>Tokens</th></tr>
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
import { i18n } from '../stores/i18n'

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

function $t(key: string) { return i18n.t(key) }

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
