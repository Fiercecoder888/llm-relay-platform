<template>
  <section class="card"><h2>{{ $t('keys.title') }}</h2>
    <form class="row" @submit.prevent="onCreate"><input v-model="keyName" :placeholder="$t('keys.name')" /><button>{{ $t('keys.create') }}</button></form>
    <p v-if="createdKey" class="tip">{{ $t('keys.new') }} {{ createdKey }}</p>
  </section>
  <section class="card"><table><thead><tr><th>{{ $t('keys.id') }}</th><th>{{ $t('keys.name_col') }}</th><th>{{ $t('keys.prefix') }}</th><th>{{ $t('keys.status') }}</th><th>{{ $t('keys.action') }}</th></tr></thead>
    <tbody><tr v-for="k in keys" :key="k.id"><td>{{ k.id }}</td><td>{{ k.name }}</td><td>{{ k.keyPrefix }}</td><td>{{ k.status === 1 ? $t('keys.enabled') : $t('keys.disabled') }}</td>
      <td><button v-if="k.status === 1" class="danger-btn" @click="onDisable(k.id)">{{ $t('keys.disable') }}</button>
      <button @click="loadKeyStats(k.id)">{{ $t('keys.stats') }}</button></td></tr></tbody></table></section>
  <section class="card" v-if="keyStats"><h2>{{ $t('keys.usage') }} — ID: {{ selectedKeyId }}</h2>
    <div class="stats"><div><span>{{ $t('totalRequests') }}</span><strong>{{ keyStats.totalRequests }}</strong></div>
      <div><span>{{ $t('keys.stats') }}</span><strong>{{ keyStats.successRequests }}</strong></div>
      <div><span>{{ $t('successRate') }}</span><strong>{{ (keyStats.successRate * 100).toFixed(2) }}%</strong></div>
      <div><span>{{ $t('totalCost') }}</span><strong>{{ Number(keyStats.totalCost || 0).toFixed(6) }}</strong></div>
      <div><span>Tokens</span><strong>{{ keyStats.totalTokens }}</strong></div>
      <div><span>Avg Latency</span><strong>{{ keyStats.avgLatencyMs }} ms</strong></div></div></section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { createApiKey, disableApiKey, listApiKeys, getApiKeyStats } from '../api/relay'
import { i18n } from '../stores/i18n'

const keys = ref<Array<{ id: number; name: string; keyPrefix: string; status: number }>>([])
const keyName = ref(''); const createdKey = ref(''); const selectedKeyId = ref<number | null>(null); const keyStats = ref<any>(null)

function $t(key: string) { return i18n.t(key) }

async function load() { const list = await listApiKeys(); keys.value = list.data || [] }
async function onCreate() { if (!keyName.value.trim()) return; const res = await createApiKey(keyName.value.trim()); if (res.code === 0) { createdKey.value = res.data.apiKey; keyName.value = ''; await load() } }
async function onDisable(id: number) { await disableApiKey(id); await load() }
async function loadKeyStats(id: number) { selectedKeyId.value = id; const res = await getApiKeyStats(id, 30); if (res.code === 0) keyStats.value = res.data }
onMounted(load)
</script>
