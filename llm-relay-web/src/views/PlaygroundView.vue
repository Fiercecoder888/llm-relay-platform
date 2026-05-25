<template>
  <section class="card">
    <h1>模型调试</h1>
    <div class="form">
      <input v-model="model" placeholder="模型名，如 gpt-4o-mini" />
      <textarea v-model="prompt" rows="6" placeholder="输入你的提示词"></textarea>
      <button :disabled="loading" @click="run">{{ loading ? '请求中...' : '发送请求' }}</button>
    </div>
  </section>

  <section class="card">
    <h2>响应</h2>
    <pre>{{ result }}</pre>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { chatCompletions } from '../api/relay'

const model = ref('gpt-4o-mini')
const prompt = ref('你好，请用一句话介绍你自己。')
const result = ref('')
const loading = ref(false)

async function run() {
  loading.value = true
  try {
    const res = await chatCompletions(model.value, prompt.value)
    result.value = JSON.stringify(res.data, null, 2)
  } catch (e: any) {
    result.value = JSON.stringify(e?.response?.data || { message: e?.message || '请求失败' }, null, 2)
  } finally {
    loading.value = false
  }
}
</script>

