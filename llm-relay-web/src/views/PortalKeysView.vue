<template>
  <section class="card">
    <h2>My API Keys</h2>
    <form class="row" @submit.prevent="onCreate">
      <input v-model="keyName" placeholder="e.g. mobile-app" />
      <button>Create Key</button>
    </form>
    <p v-if="createdKey" class="tip">New key (shown once): {{ createdKey }}</p>
  </section>

  <section class="card">
    <table>
      <thead>
        <tr><th>ID</th><th>Name</th><th>Prefix</th><th>Status</th><th>Action</th></tr>
      </thead>
      <tbody>
        <tr v-for="k in keys" :key="k.id">
          <td>{{ k.id }}</td>
          <td>{{ k.name }}</td>
          <td>{{ k.keyPrefix }}</td>
          <td>{{ k.status === 1 ? 'Enabled' : 'Disabled' }}</td>
          <td><button v-if="k.status === 1" class="danger-btn" @click="onDisable(k.id)">Disable</button></td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { createApiKey, disableApiKey, listApiKeys } from '../api/relay'

const keys = ref<Array<{ id: number; name: string; keyPrefix: string; status: number }>>([])
const keyName = ref('')
const createdKey = ref('')

async function load() {
  const list = await listApiKeys()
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

onMounted(load)
</script>

