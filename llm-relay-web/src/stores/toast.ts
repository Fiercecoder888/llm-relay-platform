import { ref, computed } from 'vue'

export type ToastType = 'success' | 'error' | 'info'

interface ToastItem { id: number; type: ToastType; message: string }

const toasts = ref<ToastItem[]>([])
let nextId = 0

export const toast = {
  list: computed(() => toasts.value),
  show(type: ToastType, message: string, duration = 3000) {
    const id = nextId++
    toasts.value.push({ id, type, message })
    setTimeout(() => {
      toasts.value = toasts.value.filter(t => t.id !== id)
    }, duration)
  },
  success(message: string) { this.show('success', message) },
  error(message: string) { this.show('error', message, 5000) },
  info(message: string) { this.show('info', message) },
}
