import { ref } from 'vue'

const TOKEN_KEY = 'llm_relay_token'

const token = ref<string>(localStorage.getItem(TOKEN_KEY) || '')

export const auth = {
  token,
  setToken(value: string) {
    token.value = value
    localStorage.setItem(TOKEN_KEY, value)
  },
  clear() {
    token.value = ''
    localStorage.removeItem(TOKEN_KEY)
  },
}

