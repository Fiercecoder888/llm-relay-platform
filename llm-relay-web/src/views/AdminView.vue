<template>
  <div class="grid">
    <section class="card">
      <h2>Request Stats</h2>
      <div class="stats">
        <div><span>Total</span><strong>{{ stats.totalRequests }}</strong></div>
        <div><span>Success</span><strong>{{ stats.successRequests }}</strong></div>
        <div><span>Rate</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
        <div><span>Cost</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
        <div><span>Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
        <div><span>Avg Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div>
      </div>
    </section>
    <section class="card">
      <h2>Create Channel</h2>
      <form class="form" @submit.prevent="onCreateChannel">
        <input v-model="channelForm.name" placeholder="Channel name" />
        <input v-model="channelForm.baseUrl" placeholder="Base URL, e.g. http://127.0.0.1:3000" />
        <input v-model="channelForm.upstreamApiKey" placeholder="Upstream API Key" />
        <input v-model="channelForm.defaultModel" placeholder="Default model" />
        <button>Create Channel</button>
      </form>
    </section>
  </div>

  <section class="card">
    <h2>Model Pricing</h2>
    <form class="row" @submit.prevent="onUpsertPricing">
      <input v-model="pricingForm.model" placeholder="Model" />
      <input v-model.number="pricingForm.inputPricePer1k" type="number" step="0.000001" placeholder="Input / 1k" />
      <input v-model.number="pricingForm.outputPricePer1k" type="number" step="0.000001" placeholder="Output / 1k" />
      <button>Save</button>
    </form>
    <table>
      <thead><tr><th>Model</th><th>Input/1k</th><th>Output/1k</th><th>Status</th></tr></thead>
      <tbody>
        <tr v-for="p in pricingList" :key="p.id">
          <td>{{ p.model }}</td>
          <td>{{ p.inputPricePer1k }}</td>
          <td>{{ p.outputPricePer1k }}</td>
          <td>{{ p.status === 1 ? 'Enabled' : 'Disabled' }}</td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card">
    <h2>Channels</h2>
    <table>
      <thead><tr><th>ID</th><th>Name</th><th>Base URL</th><th>Default Model</th><th>Status</th><th>Action</th></tr></thead>
      <tbody>
        <tr v-for="c in channels" :key="c.id">
          <td>{{ c.id }}</td>
          <td>{{ c.name }}</td>
          <td>{{ c.baseUrl }}</td>
          <td>{{ c.defaultModel }}</td>
          <td>{{ c.status === 1 ? 'Enabled' : 'Disabled' }}</td>
          <td><button v-if="c.status === 1" class="danger-btn" @click="onDisableChannel(c.id)">Disable</button></td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card">
    <h2>Request Logs</h2>
    <div class="toolbar">
      <input v-model="filters.model" placeholder="Model filter" />
      <select v-model="filters.success">
        <option value="">All</option>
        <option :value="1">Success</option>
        <option :value="0">Failed</option>
      </select>
      <input v-model="filters.startAt" placeholder="Start: yyyy-MM-dd HH:mm:ss" />
      <input v-model="filters.endAt" placeholder="End: yyyy-MM-dd HH:mm:ss" />
      <button @click="reloadLogs">Search</button>
    </div>
    <table>
      <thead><tr><th>Time</th><th>Model</th><th>Success</th><th>Latency</th><th>Tokens</th><th>Cost</th></tr></thead>
      <tbody>
        <tr v-for="r in logs" :key="r.id">
          <td>{{ r.createdAt }}</td>
          <td>{{ r.model }}</td>
          <td>{{ r.success === 1 ? 'Yes' : 'No' }}</td>
          <td>{{ r.latencyMs }} ms</td>
          <td>{{ r.totalTokens || 0 }}</td>
          <td>{{ Number(r.estimatedCost || 0).toFixed(6) }}</td>
        </tr>
      </tbody>
    </table>
    <div class="pager">
      <button :disabled="pager.current <= 1" @click="changePage(pager.current - 1)">Prev</button>
      <span>Page {{ pager.current }} / {{ Math.max(1, Math.ceil(pager.total / pager.size)) }}</span>
      <button :disabled="pager.current >= Math.ceil(pager.total / pager.size)" @click="changePage(pager.current + 1)">Next</button>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  createChannel,
  disableChannel,
  getRequestLogStats,
  listChannels,
  listModelPricing,
  listRequestLogs,
  upsertModelPricing,
} from '../api/relay'

const channels = ref<any[]>([])
const pricingList = ref<any[]>([])
const logs = ref<any[]>([])
const pager = reactive({ current: 1, size: 20, total: 0 })
const filters = reactive<{ model: string; success: number | ''; startAt: string; endAt: string }>({
  model: '',
  success: '',
  startAt: '',
  endAt: '',
})
const stats = reactive({
  totalRequests: 0,
  successRequests: 0,
  successRate: 0,
  totalCost: 0,
  totalTokens: 0,
  avgLatencyMs: 0,
})

const channelForm = reactive({
  name: '',
  baseUrl: 'http://127.0.0.1:3000',
  upstreamApiKey: '',
  defaultModel: 'gpt-4o-mini',
})

const pricingForm = reactive({
  model: 'gpt-4o-mini',
  inputPricePer1k: 0.00015,
  outputPricePer1k: 0.0006,
})

async function load() {
  const [ch, pr, lg, st] = await Promise.all([
    listChannels(),
    listModelPricing(),
    listRequestLogs({
      current: pager.current,
      size: pager.size,
      model: filters.model || undefined,
      success: filters.success,
      startAt: filters.startAt || undefined,
      endAt: filters.endAt || undefined,
    }),
    getRequestLogStats(),
  ])
  channels.value = ch.data || []
  pricingList.value = pr.data || []
  logs.value = lg.data?.records || []
  pager.total = lg.data?.total || 0
  Object.assign(stats, st.data || {})
}

async function onCreateChannel() {
  await createChannel({ ...channelForm })
  channelForm.name = ''
  channelForm.upstreamApiKey = ''
  await load()
}

async function onUpsertPricing() {
  await upsertModelPricing({ ...pricingForm })
  await load()
}

async function onDisableChannel(id: number) {
  await disableChannel(id)
  await load()
}

async function changePage(next: number) {
  pager.current = next
  await load()
}

async function reloadLogs() {
  pager.current = 1
  await load()
}

onMounted(load)
</script>
