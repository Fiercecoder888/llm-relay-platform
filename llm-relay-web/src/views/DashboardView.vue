<template>
  <div class="grid">
    <section class="card">
      <h2>Account Balance</h2>
      <p class="big">{{ balance }} {{ currency }}</p>
    </section>
    <section class="card">
      <h2>Create API Key</h2>
      <form class="row" @submit.prevent="onCreate">
        <input v-model="keyName" placeholder="e.g. web-prod" />
        <button>Create</button>
      </form>
      <p v-if="createdKey" class="tip">
        New key (shown once): {{ createdKey }}
        <button class="ghost-btn" @click="copyCreatedKey">Copy</button>
      </p>
    </section>
  </div>

  <section class="card">
    <h2>API Key Policy</h2>
    <div class="toolbar">
      <select v-model.number="selectedKeyId" @change="loadPolicy">
        <option :value="0">Select API Key</option>
        <option v-for="k in keys" :key="k.id" :value="k.id">{{ k.name }} ({{ k.id }})</option>
      </select>
      <input v-model.number="policy.dailyLimit" type="number" min="1" placeholder="Daily limit" />
      <input v-model.number="policy.monthlyLimit" type="number" min="1" placeholder="Monthly limit" />
      <input v-model.number="policy.rpmLimit" type="number" min="1" placeholder="RPM limit" />
      <button @click="savePolicy">Save Policy</button>
    </div>
  </section>

  <section class="card">
    <h2>API Key List</h2>
    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Prefix</th>
          <th>Status</th>
          <th>Action</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="k in keys" :key="k.id">
          <td>{{ k.id }}</td>
          <td>{{ k.name }}</td>
          <td>{{ k.keyPrefix }}</td>
          <td>{{ k.status === 1 ? 'Enabled' : 'Disabled' }}</td>
          <td>
            <button v-if="k.status === 1" class="danger-btn" @click="onDisable(k.id)">Disable</button>
          </td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { createApiKey, disableApiKey, getAccount, getApiKeyPolicy, listApiKeys, updateApiKeyPolicy } from '../api/relay'

const balance = ref('0.000000')
const currency = ref('USD')
const keys = ref<Array<{ id: number; name: string; keyPrefix: string; status: number }>>([])
const keyName = ref('')
const createdKey = ref('')
const selectedKeyId = ref(0)
const policy = ref({ dailyLimit: 1000, monthlyLimit: 30000, rpmLimit: 60 })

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
