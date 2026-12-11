<template>
  <div class="grid">
    <section class="card">
      <h2>{{ $t('dashboard.balance') }}</h2>
      <p class="big">{{ balance }} {{ currency }}</p>
    </section>
    <section class="card">
      <h2>{{ $t('dashboard.create_key') }}</h2>
      <form class="row" @submit.prevent="onCreate">
        <input v-model="keyName" :placeholder="$t('dashboard.key_name')" />
        <button>{{ $t('dashboard.create') }}</button>
      </form>
      <p v-if="createdKey" class="tip">
        {{ $t('dashboard.new_key') }} {{ createdKey }}
        <button class="ghost-btn" @click="copyCreatedKey">{{ $t('dashboard.copy') }}</button>
      </p>
    </section>
  </div>

  <section class="card">
    <h2>{{ $t('dashboard.policy') }}</h2>
    <div class="toolbar">
      <select v-model.number="selectedKeyId" @change="loadPolicy">
        <option :value="0">{{ $t('dashboard.select_key') }}</option>
        <option v-for="k in keys" :key="k.id" :value="k.id">{{ k.name }} ({{ k.id }})</option>
      </select>
      <input v-model.number="policy.dailyLimit" type="number" min="1" :placeholder="$t('dashboard.daily_limit')" />
      <input v-model.number="policy.monthlyLimit" type="number" min="1" :placeholder="$t('dashboard.monthly_limit')" />
      <input v-model.number="policy.rpmLimit" type="number" min="1" :placeholder="$t('dashboard.rpm_limit')" />
      <button @click="savePolicy">{{ $t('dashboard.save_policy') }}</button>
    </div>
  </section>

  <section class="card">
    <h2>{{ $t('dashboard.key_list') }}</h2>
    <table>
      <thead>
        <tr>
          <th>{{ $t('keys.id') }}</th>
          <th>{{ $t('keys.name_col') }}</th>
          <th>{{ $t('keys.prefix') }}</th>
          <th>{{ $t('keys.status') }}</th>
          <th>{{ $t('keys.action') }}</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="k in keys" :key="k.id">
          <td>{{ k.id }}</td>
          <td>{{ k.name }}</td>
          <td>{{ k.keyPrefix }}</td>
          <td>{{ k.status === 1 ? $t('keys.enabled') : $t('keys.disabled') }}</td>
          <td>
            <button v-if="k.status === 1" class="danger-btn" @click="onDisable(k.id)">{{ $t('keys.disable') }}</button>
          </td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { createApiKey, disableApiKey, getAccount, getApiKeyPolicy, listApiKeys, updateApiKeyPolicy } from '../api/relay'
import { i18n } from '../stores/i18n'

const balance = ref('0.000000')
const currency = ref('USD')
const keys = ref<Array<{ id: number; name: string; keyPrefix: string; status: number }>>([])
const keyName = ref('')
const createdKey = ref('')
const selectedKeyId = ref(0)
const policy = ref({ dailyLimit: 1000, monthlyLimit: 30000, rpmLimit: 60 })

function $t(key: string) { return i18n.t(key) }

async function load() {
  const [acc, list] = await Promise.all([getAccount(), listApiKeys()])
  balance.value = Number(acc.data?.balance ?? 0).toFixed(6)
  currency.value = acc.data?.currency || 'USD'
  keys.value = list.data || []
}

async function onCreate() {
  if (!keyName.value.trim()) return
  const res = await createApiKey(keyName.value.trim())
  if (res.code === 0) {
    createdKey.value = res.data.apiKey
    keyName.value = ''
    await load()
  }
}

async function onDisable(id: number) {
  await disableApiKey(id)
  await load()
}

async function copyCreatedKey() {
  if (!createdKey.value) return
  await navigator.clipboard.writeText(createdKey.value)
}

async function loadPolicy() {
  if (!selectedKeyId.value) return
  const res = await getApiKeyPolicy(selectedKeyId.value)
  if (res.code === 0 && res.data) {
    policy.value = {
      dailyLimit: res.data.dailyLimit,
      monthlyLimit: res.data.monthlyLimit,
      rpmLimit: res.data.rpmLimit,
    }
  }
}

async function savePolicy() {
  if (!selectedKeyId.value) return
  await updateApiKeyPolicy(selectedKeyId.value, policy.value)
}

onMounted(load)
</script>
