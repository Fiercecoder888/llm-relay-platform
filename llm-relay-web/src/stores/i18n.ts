import { ref, computed } from 'vue'
import messages from '../locales'

type Locale = 'en' | 'zh'
const LOCALE_KEY = 'llm_relay_locale'

const current = ref<Locale>((localStorage.getItem(LOCALE_KEY) as Locale) || 'zh')

export const i18n = {
  locale: current,
  opposite: computed<Locale>(() => current.value === 'zh' ? 'en' : 'zh'),
  toggle() {
    current.value = current.value === 'zh' ? 'en' : 'zh'
    localStorage.setItem(LOCALE_KEY, current.value)
    location.reload()
  },
  t(key: string, params?: Record<string, string | number>) {
    let text = messages[current.value]?.[key] || messages.en[key] || key
    if (params) {
      Object.entries(params).forEach(([k, v]) => {
        text = text.replace(`{${k}}`, String(v))
      })
    }
    return text
  },
}
