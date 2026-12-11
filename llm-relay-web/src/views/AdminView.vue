<template>
  <div class="grid">
    <section class="card">
      <h2>Request Stats</h2>
      <div class="stats">
        <div><span>{{ $t('totalRequests') }}</span><strong>{{ stats.totalRequests }}</strong></div>
        <div><span>Success</span><strong>{{ stats.successRequests }}</strong></div>
        <div><span>{{ $t('successRate') }}</span><strong>{{ (stats.successRate * 100).toFixed(2) }}%</strong></div>
        <div><span>{{ $t('totalCost') }}</span><strong>{{ Number(stats.totalCost || 0).toFixed(6) }}</strong></div>
        <div><span>Tokens</span><strong>{{ stats.totalTokens }}</strong></div>
        <div><span>Avg Latency</span><strong>{{ stats.avgLatencyMs }} ms</strong></div>
      </div>
    </section>
    <section class="card">
      <h2>{{ $t('admin.channels.create') }}</h2>
      <form class="form" @submit.prevent="onCreateChannel">
        <input v-model="channelForm.name" :placeholder="$t('admin.channels.name')" />
        <input v-model="channelForm.baseUrl" :placeholder="$t('admin.channels.baseUrl')" />
        <input v-model="channelForm.upstreamApiKey" :placeholder="$t('admin.channels.apiKey')" />
        <input v-model="channelForm.defaultModel" :placeholder="$t('admin.channels.model')" />
        <input v-model.number="channelForm.priority" type="number" :placeholder="$t('admin.channels.priority')" />
        <button>{{ $t('admin.channels.create') }}</button>
      </form>
    </section>
  </div>

  <section class="card">
    <h2>Model Pricing</h2>
    <form class="row" @submit.prevent="onUpsertPricing">
      <input v-model="pricingForm.model" placeholder="Model" />
      <input v-model.number="pricingForm.inputPricePer1k" type="number" step="0.000001" placeholder="Input / 1k" />
      <input v-model.number="pricingForm.outputPricePer1k" type="number" step="0.000001" placeholder="Output / 1k" />
      <button>{{ $t('save') }}</button>
    </form>
    <table>
      <thead><tr><th>Model</th><th>Input/1k</th><th>Output/1k</th><th>Status</th></tr></thead>
      <tbody>
        <tr v-for="p in pricingList" :key="p.id">
          <td>{{ p.model }}</td>
          <td>{{ p.inputPricePer1k }}</td>
          <td>{{ p.outputPricePer1k }}</td>
          <td>{{ p.status === 1 ? $t('keys.enabled') : $t('keys.disabled') }}</td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card">
    <h2>{{ $t('admin.channels') }}</h2>
    <table>
      <thead><tr><th>ID</th><th>{{ $t('keys.name_col') }}</th><th>Priority</th><th>Base URL</th><th>{{ $t('admin.channels.health') }}</th><th>{{ $t('keys.status') }}</th><th>{{ $t('keys.action') }}</th></tr></thead>
      <tbody>
        <tr v-for="c in channels" :key="c.id">
          <td>{{ c.id }}</td>
          <td>{{ c.name }}</td>
          <td>{{ c.priority ?? 100 }}</td>
          <td>{{ c.baseUrl }}</td>
          <td :style="{ color: c.lastHealthAt ? (c.status === 1 ? '#22c55e' : '#ef4444') : '#9ca3af' }">
            {{ c.lastHealthAt ? formatTime(c.lastHealthAt) : $t('admin.channels.never') }}
          </td>
          <td>{{ c.status === 1 ? $t('keys.enabled') : $t('keys.disabled') }}</td>
          <td>
            <button @click="onTestChannel(c.id)" style="margin-right:6px">{{ $t('admin.channels.test') }}</button>
            <button v-if="c.status === 1" class="danger-btn" @click="onDisableChannel(c.id)">{{ $t('keys.disable') }}</button>
            <button v-if="c.status !== 1" @click="onEnableChannel(c.id)">{{ $t('admin.channels.enable') }}</button>
            <span v-if="testResult[c.id] !== undefined" :style="{ marginLeft: '6px', color: testResult[c.id] ? '#22c55e' : '#ef4444' }">
              {{ testResult[c.id] ? 'OK' : 'FAIL' }}
            </span>
          </td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card">
    <h2>{{ $t('admin.logs') }}</h2>
    <div class="toolbar">
      <input v-model="filters.model" :placeholder="$t('admin.logs.model')" />
      <select v-model="filters.success">
        <option value="">{{ $t('admin.logs.all') }}</option>
        <option :value="1">{{ $t('admin.logs.success') }}</option>
        <option :value="0">{{ $t('admin.logs.failed') }}</option>
      </select>
      <input v-model="filters.startAt" placeholder="Start: yyyy-MM-dd HH:mm:ss" />
      <input v-model="filters.endAt" placeholder="End: yyyy-MM-dd HH:mm:ss" />
      <button @click="reloadLogs">{{ $t('search') }}</button>
    </div>
    <table>
      <thead><tr><th>{{ $t('usage.time') }}</th><th>Model</th><th>Success</th><th>Latency</th><th>Tokens</th><th>{{ $t('totalCost') }}</th></tr></thead>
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
      <button :disabled="pager.current <= 1" @click="changePage(pager.current - 1)">{{ $t('usage.prev') }}</button>
      <span>{{ $t('usage.page', { current: pager.current, total: Math.max(1, Math.ceil(pager.total / pager.size)) }) }}</span>
      <button :disabled="pager.current >= Math.ceil(pager.total / pager.size)" @click="changePage(pager.current + 1)">{{ $t('usage.next') }}</button>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  createChannel,
  disableChannel,
  enableChannel,
  getRequestLogStats,
  listChannels,
  listModelPricing,
  listRequestLogs,
  testChannel,
  upsertModelPricing,
} from '../api/relay'
import { toast } from '../stores/toast'
import { i18n } from '../stores/i18n'

const channels = ref<any[]>([])
const testResult = reactive<Record<number, boolean>>({})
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
  priority: 100,
})

const pricingForm = reactive({
  model: 'gpt-4o-mini',
  inputPricePer1k: 0.00015,
  outputPricePer1k: 0.0006,
})

function $t(key: string, params?: Record<string, string | number>) { return i18n.t(key, params) }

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

async function onEnableChannel(id: number) {
  await enableChannel(id)
  await load()
}

function formatTime(t: string) {
  if (!t) return '-'
  return new Date(t).toLocaleString()
}

async function onTestChannel(id: number) {
  try {
    const res = await testChannel(id)
    if (res.code === 0 && res.data) {
      testResult[id] = res.data.ok
      if (res.data.ok) {
        toast.success(`Channel #${id} OK — ${(res.data.models as any[])?.length ?? 0} models`)
      } else {
        toast.error(`Channel #${id} FAIL — ${res.data.error}`)
      }
    }
  } catch {
    testResult[id] = false
  }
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
