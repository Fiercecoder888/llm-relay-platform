<template>
  <div class="portal-dashboard">
    <div class="welcome">
      <h1>{{ $t('portal.welcome') }}{{ nickname ? ', ' + nickname : '' }}</h1>
      <p>{{ $t('portal.tagline') }}</p>
    </div>
    <div class="dash-grid">
      <div class="dash-card balance"><div class="dash-label">{{ $t('balance') }}</div><div class="dash-value">${{ balance }}</div><div class="dash-sub">{{ currency }}</div></div>
      <div class="dash-card"><div class="dash-label">{{ $t('totalRequests') }}</div><div class="dash-value">{{ stats.totalRequests }}</div></div>
      <div class="dash-card"><div class="dash-label">{{ $t('successRate') }}</div><div class="dash-value">{{ (stats.successRate * 100).toFixed(1) }}%</div></div>
      <div class="dash-card"><div class="dash-label">{{ $t('totalCost') }}</div><div class="dash-value">${{ Number(stats.totalCost || 0).toFixed(4) }}</div></div>
    </div>
    <div class="quick-links">
      <RouterLink to="/portal/keys" class="ql-card"><h3>{{ $t('quick.apikeys') }}</h3><p>{{ $t('quick.apikeys.desc') }}</p></RouterLink>
      <RouterLink to="/portal/models" class="ql-card"><h3>{{ $t('quick.models') }}</h3><p>{{ $t('quick.models.desc') }}</p></RouterLink>
      <RouterLink to="/portal/playground" class="ql-card"><h3>{{ $t('quick.playground') }}</h3><p>{{ $t('quick.playground.desc') }}</p></RouterLink>
      <RouterLink to="/portal/usage" class="ql-card"><h3>{{ $t('quick.usage') }}</h3><p>{{ $t('quick.usage.desc') }}</p></RouterLink>
    </div>
    <div class="code-snippet">
      <h3>{{ $t('landing.quickstart') }}</h3>
      <pre>curl {{ origin }}/api/relay/chat/completions \
  -H "X-API-Key: {{ firstKey || 'sk-your-key' }}" \
  -H "Content-Type: application/json" \
  -d '{"model":"gpt-4o-mini","messages":[{"role":"user","content":"Hello!"}]}'</pre>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { getAccount, getMyRequestStats, listApiKeys } from '../api/relay'
import { i18n } from '../stores/i18n'

const balance = ref('0.000000')
const currency = ref('USD')
const nickname = ref('')
const firstKey = ref('')
const origin = typeof window !== 'undefined' ? window.location.origin : 'https://your-domain'

const stats = reactive({ totalRequests: 0, successRequests: 0, successRate: 0, totalCost: 0, totalTokens: 0, avgLatencyMs: 0 })

function $t(key: string) { return i18n.t(key) }

async function load() {
  const [acc, st, keys] = await Promise.all([getAccount(), getMyRequestStats(), listApiKeys()])
  balance.value = Number(acc.data?.balance ?? 0).toFixed(2)
  currency.value = acc.data?.currency || 'USD'
  Object.assign(stats, st.data || {})
  if (keys.data && keys.data.length > 0) firstKey.value = keys.data[0].keyPrefix + '...'
}

onMounted(load)
</script>

<style scoped>
.portal-dashboard { max-width: 900px; margin: 0 auto; }
.welcome h1 { font-size: 28px; font-weight: 700; margin-bottom: 4px; }
.welcome p { color: #6b7280; margin: 0 0 24px; }
.dash-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 24px; }
.dash-card { background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; padding: 20px; }
.dash-card.balance { border-left: 4px solid #2563eb; }
.dash-label { font-size: 12px; color: #6b7280; text-transform: uppercase; letter-spacing: .5px; margin-bottom: 6px; }
.dash-value { font-size: 24px; font-weight: 700; }
.dash-sub { font-size: 12px; color: #9ca3af; margin-top: 2px; }
.quick-links { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 24px; }
.ql-card { background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; padding: 20px; text-decoration: none; color: #111827; transition: border-color .2s, box-shadow .2s; }
.ql-card:hover { border-color: #2563eb; box-shadow: 0 4px 12px rgba(37,99,235,.1); }
.ql-card h3 { margin: 0 0 6px; font-size: 16px; }
.ql-card p { margin: 0; color: #6b7280; font-size: 13px; }
.code-snippet { margin-top: 8px; }
.code-snippet h3 { margin: 0 0 10px; }
.code-snippet pre { font-size: 13px; }
@media (max-width: 768px) { .dash-grid { grid-template-columns: repeat(2, 1fr); } .quick-links { grid-template-columns: repeat(2, 1fr); } }
</style>
