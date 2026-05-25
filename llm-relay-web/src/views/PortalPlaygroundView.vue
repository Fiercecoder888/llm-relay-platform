<template>
  <section class="card">
    <h2>Portal Playground</h2>
    <div class="form">
      <input v-model="model" placeholder="Model, e.g. gpt-4o-mini" />
      <textarea v-model="prompt" rows="6" placeholder="Type your prompt"></textarea>
      <button :disabled="loading" @click="run">{{ loading ? 'Sending...' : 'Send' }}</button>
    </div>
  </section>

  <section class="card">
    <h2>Response</h2>
    <pre>{{ result }}</pre>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { chatCompletions } from '../api/relay'

const model = ref('gpt-4o-mini')
const prompt = ref('Give me one sentence to verify relay is working.')
const result = ref('')
const loading = ref(false)

async function run() {
  loading.value = true
  try {
    const res = await chatCompletions(model.value, prompt.value)
    result.value = JSON.stringify(res.data, null, 2)
  } catch (e: any) {
    result.value = JSON.stringify(e?.response?.data || { message: e?.message || 'Request failed' }, null, 2)
  } finally {
    loading.value = false
  }
}
</script>

