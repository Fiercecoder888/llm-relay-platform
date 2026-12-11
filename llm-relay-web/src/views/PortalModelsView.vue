<template>
  <div class="models-page">
    <div class="models-header">
      <h1>{{ $t('models.title') }}</h1>
      <p>{{ $t('models.subtitle') }}</p>
    </div>

    <div class="models-toolbar">
      <div class="search-wrap">
        <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/></svg>
        <input v-model="search" :placeholder="$t('models.search')" class="search-input" />
      </div>
      <div class="provider-tabs">
        <button v-for="p in providers" :key="p.value"
          :class="['tab', { active: selectedProvider === p.value }]"
          @click="selectProvider(p.value)">
          <span v-if="p.dot" :class="['dot', p.dot]"></span>{{ p.label }}
        </button>
      </div>
    </div>

    <div class="model-grid">
      <div v-for="m in filtered" :key="m.id" class="model-card">
        <div class="card-header">
          <div :class="['model-avatar', providerClass(m.provider)]">
            <span>{{ providerInitial(m.provider) }}</span>
          </div>
          <div class="model-info">
            <div class="model-name-row">
              <h3>{{ m.model }}</h3>
              <span :class="['provider-tag', providerClass(m.provider)]">{{ m.provider }}</span>
            </div>
            <p class="model-desc">{{ desc(m.model) }}</p>
          </div>
        </div>
        <div class="card-pricing">
          <div class="price-item">
            <div class="price-label">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
              {{ $t('models.input') }}
            </div>
            <div class="price-num">${{ m.inputPricePer1k }}<small>/1K</small></div>
          </div>
          <div class="price-item">
            <div class="price-label">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M19 12H5M12 19l-7-7 7-7"/></svg>
              {{ $t('models.output') }}
            </div>
            <div class="price-num">${{ m.outputPricePer1k }}<small>/1K</small></div>
          </div>
        </div>
        <div class="card-actions">
          <button class="copy-btn" @click="copyModel(m.model)">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>
          </button>
          <RouterLink to="/portal/playground" class="try-btn">{{ $t('models.try') }}</RouterLink>
        </div>
      </div>
      <div v-if="filtered.length === 0" class="empty-state">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#9ca3af" stroke-width="1.5"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/></svg>
        <p>{{ search ? $t('models.nomatch') : $t('models.empty') }}</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { getModelCatalog } from '../api/relay'
import { i18n } from '../stores/i18n'
import { toast } from '../stores/toast'

const models = ref<any[]>([])
const search = ref('')
const selectedProvider = ref('')

const providers = [
  { value: '', label: 'All', dot: '' },
  { value: 'OpenAI', label: 'OpenAI', dot: 'openai' },
  { value: 'Anthropic', label: 'Anthropic', dot: 'anthropic' },
  { value: 'Google', label: 'Google', dot: 'google' },
  { value: 'DeepSeek', label: 'DeepSeek', dot: 'deepseek' },
  { value: 'Qwen', label: 'Qwen', dot: 'qwen' },
  { value: 'Meta', label: 'Meta', dot: 'meta' },
  { value: 'Mistral', label: 'Mistral', dot: 'mistral' },
  { value: 'Other', label: 'Other', dot: '' },
]

function $t(key: string) { return i18n.t(key) }

const filtered = computed(() => {
  if (!search.value) return models.value
  const q = search.value.toLowerCase()
  return models.value.filter((m: any) => m.model.toLowerCase().includes(q))
})

const providerNameMap: Record<string, string> = {
  '': '', OpenAI: 'openai', Anthropic: 'anthropic', Google: 'google',
  DeepSeek: 'deepseek', Qwen: 'qwen', Meta: 'meta', Mistral: 'mistral',
}

function providerClass(provider: string): string {
  return providerNameMap[provider] || 'other'
}

function providerInitial(provider: string): string {
  const map: Record<string, string> = { OpenAI: 'O', Anthropic: 'A', Google: 'G', DeepSeek: 'D', Qwen: 'Q', Meta: 'M', Mistral: 'Mi' }
  return map[provider] || '?'
}

function desc(model: string): string {
  const m = model.toLowerCase()
  if (m.includes('gpt-4o') && m.includes('mini')) return '轻量级多模态旗舰，性价比之王'
  if (m.includes('gpt-4o')) return '最新多模态旗舰模型'
  if (m.includes('gpt-4-turbo')) return '高性能推理与代码生成'
  if (m.includes('gpt-4') && !m.includes('o')) return 'GPT-4 标准版，强大推理能力'
  if (m.includes('gpt-3.5')) return '经典快速模型，低延迟对话'
  if (m.includes('o4-mini')) return '最新轻量推理模型，高性价比'
  if (m.includes('o3-mini')) return '轻量推理专家，STEM 优化'
  if (m.includes('o1-mini')) return '快速推理专精，成本更低'
  if (m.includes('o1')) return '深度推理模型，复杂问题求解'
  if (m.includes('claude-4-opus')) return 'Anthropic 最强旗舰，深度推理与创作'
  if (m.includes('claude-4-sonnet')) return '最新平衡型，高性能与效率兼得'
  if (m.includes('claude-3.5-sonnet')) return '编程与推理标杆模型'
  if (m.includes('claude-3.5-haiku')) return '快速轻量，日常任务首选'
  if (m.includes('claude-3-opus')) return '前代旗舰，长文理解与创作'
  if (m.includes('claude-3-sonnet')) return '平衡性能与成本'
  if (m.includes('claude-3-haiku')) return '极速响应，超低延迟'
  if (m.includes('claude')) return '安全可靠的 Anthropic 模型'
  if (m.includes('gemini-2.5-pro')) return 'Google 最新旗舰，1M 超长上下文'
  if (m.includes('gemini-2.5-flash')) return 'Google 最快的多模态模型'
  if (m.includes('gemini-2.0-flash')) return '新一代快速推理模型'
  if (m.includes('gemini-1.5-pro')) return '长上下文理解专家'
  if (m.includes('gemini-1.5-flash')) return '轻量高速，多模态支持'
  if (m.includes('gemini')) return 'Google 多模态大模型'
  if (m.includes('deepseek-r1') || m.includes('deepseek-reasoner')) return '深度推理模型，数学与编程强项'
  if (m.includes('deepseek-v3') || m.includes('deepseek-chat')) return 'DeepSeek 最新旗舰，极致性价比'
  if (m.includes('deepseek')) return '国产开源旗舰模型'
  if (m.includes('qwen2.5-72b')) return '72B 开源旗舰，全能型模型'
  if (m.includes('qwen2.5-7b')) return '轻量开源模型，本地可部署'
  if (m.includes('qwen-max')) return '通义千问旗舰版'
  if (m.includes('qwen-plus')) return '平衡性能与成本'
  if (m.includes('qwen-turbo')) return '低延迟快速版'
  if (m.includes('qwen')) return '阿里通义千问系列'
  if (m.includes('llama-3.1-405b')) return 'Meta 最强开源模型，405B 参数'
  if (m.includes('llama-3.1-70b')) return '70B 开源旗舰，企业级性能'
  if (m.includes('llama-3.1-8b')) return '轻量高效，本地部署首选'
  if (m.includes('llama')) return 'Meta 开源大模型'
  if (m.includes('mistral-large')) return 'Mistral 旗舰模型，多语言优化'
  if (m.includes('mistral-medium')) return '中等规模，多任务平衡'
  if (m.includes('mistral-small')) return '轻量高效，快速推理'
  if (m.includes('mistral')) return '欧洲开源大模型'
  return '高性能大语言模型'
}

function selectProvider(p: string) {
  selectedProvider.value = p
  loadModels()
}

async function loadModels() {
  const provider = selectedProvider.value || undefined
  const res = await getModelCatalog(provider)
  if (res.code === 0) models.value = res.data || []
}

async function copyModel(model: string) {
  await navigator.clipboard.writeText(model)
  toast.success(`Copied: ${model}`)
}

onMounted(loadModels)
</script>

<style scoped>
.models-page { max-width: 1100px; margin: 0 auto; }
.models-header { margin-bottom: 20px; }
.models-header h1 { font-size: 26px; font-weight: 700; margin-bottom: 4px; }
.models-header p { color: #6b7280; margin: 0; font-size: 14px; }

.models-toolbar { margin-bottom: 20px; display: flex; flex-direction: column; gap: 14px; }
.search-wrap { position: relative; max-width: 440px; }
.search-icon { position: absolute; left: 12px; top: 50%; transform: translateY(-50%); width: 18px; height: 18px; color: #9ca3af; }
.search-input { padding: 10px 10px 10px 40px; border-radius: 10px; border: 1px solid #e5e7eb; font-size: 14px; background: #fff; transition: border-color .2s; width: 100%; box-sizing: border-box; }
.search-input:focus { outline: none; border-color: #2563eb; box-shadow: 0 0 0 3px rgba(37,99,235,.1); }

.provider-tabs { display: flex; gap: 6px; flex-wrap: wrap; }
.tab {
  display: inline-flex; align-items: center; gap: 5px;
  padding: 6px 14px; border-radius: 20px; font-size: 13px;
  background: #fff; color: #6b7280; border: 1px solid #e5e7eb;
  cursor: pointer; transition: all .2s; font-weight: 500;
}
.tab:hover { border-color: #2563eb; color: #2563eb; }
.tab.active { background: #eff6ff; color: #2563eb; border-color: #2563eb; }
.dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; }
.dot.openai { background: #10a37f; } .dot.anthropic { background: #d97706; }
.dot.google { background: #4285f4; } .dot.deepseek { background: #4f46e5; }
.dot.qwen { background: #6366f1; } .dot.meta { background: #1877f2; }
.dot.mistral { background: #f59e0b; }

.model-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(340px, 1fr)); gap: 14px; }

.model-card {
  background: #fff; border: 1px solid #e5e7eb; border-radius: 14px;
  padding: 20px; transition: border-color .2s, box-shadow .2s, transform .2s;
  display: flex; flex-direction: column; gap: 16px;
}
.model-card:hover { border-color: #2563eb; box-shadow: 0 6px 24px rgba(37,99,235,.08); transform: translateY(-2px); }

.card-header { display: flex; gap: 14px; align-items: flex-start; }
.model-avatar {
  width: 44px; height: 44px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 17px; flex-shrink: 0; color: #fff;
}
.model-avatar.openai { background: linear-gradient(135deg, #10a37f, #0d8c6d); }
.model-avatar.anthropic { background: linear-gradient(135deg, #d97706, #b45309); }
.model-avatar.google { background: linear-gradient(135deg, #4285f4, #3367d6); }
.model-avatar.deepseek { background: linear-gradient(135deg, #4f46e5, #4338ca); }
.model-avatar.qwen { background: linear-gradient(135deg, #6366f1, #4f46e5); }
.model-avatar.meta { background: linear-gradient(135deg, #1877f2, #0c63d4); }
.model-avatar.mistral { background: linear-gradient(135deg, #f59e0b, #d97706); }
.model-avatar.other { background: linear-gradient(135deg, #6b7280, #4b5563); }

.model-info { flex: 1; min-width: 0; }
.model-name-row { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.model-name-row h3 { font-size: 16px; font-weight: 600; margin: 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.provider-tag {
  font-size: 11px; padding: 2px 8px; border-radius: 10px;
  font-weight: 500; white-space: nowrap; flex-shrink: 0;
  background: #f3f4f6; color: #6b7280;
}
.provider-tag.openai { background: #ecfdf5; color: #10a37f; }
.provider-tag.anthropic { background: #fffbeb; color: #b45309; }
.provider-tag.google { background: #eff6ff; color: #2563eb; }
.provider-tag.deepseek { background: #eef2ff; color: #4f46e5; }
.provider-tag.qwen { background: #f0f0ff; color: #6366f1; }
.provider-tag.meta { background: #eff6ff; color: #1877f2; }
.provider-tag.mistral { background: #fffbeb; color: #d97706; }

.model-desc { font-size: 13px; color: #6b7280; margin: 0; line-height: 1.4; }

.card-pricing { background: #f9fafb; border-radius: 10px; padding: 14px 16px; display: flex; flex-direction: column; gap: 10px; }
.price-item { display: flex; justify-content: space-between; align-items: center; }
.price-label { display: flex; align-items: center; gap: 6px; font-size: 13px; color: #6b7280; }
.price-label svg { color: #9ca3af; }
.price-num { font-size: 15px; font-weight: 700; }
.price-num small { font-weight: 400; color: #9ca3af; font-size: 12px; margin-left: 2px; }

.card-actions { display: flex; gap: 8px; justify-content: flex-end; align-items: center; }
.copy-btn {
  display: flex; align-items: center; justify-content: center;
  width: 34px; height: 34px; border-radius: 8px;
  background: #f3f4f6; color: #6b7280; border: none; cursor: pointer; transition: all .15s;
}
.copy-btn:hover { background: #e5e7eb; color: #374151; }
.try-btn {
  padding: 8px 20px; background: #2563eb; color: #fff; border-radius: 8px;
  text-decoration: none; font-size: 13px; font-weight: 500; transition: background .15s;
}
.try-btn:hover { background: #1d4ed8; }

.empty-state {
  grid-column: 1 / -1; display: flex; flex-direction: column;
  align-items: center; gap: 10px; padding: 60px 20px; color: #9ca3af;
}
.empty-state p { margin: 0; font-size: 14px; }

@media (max-width: 768px) {
  .model-grid { grid-template-columns: 1fr; }
  .model-name-row { flex-direction: column; align-items: flex-start; gap: 4px; }
}
</style>
