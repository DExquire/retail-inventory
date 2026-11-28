import { ref } from 'vue'

export type Theme = 'light' | 'dark'

const stored = localStorage.getItem('theme') as Theme | null
export const theme = ref<Theme>(stored ?? 'light')

export function applyTheme() {
  document.documentElement.setAttribute('data-theme', theme.value)
}

export function toggleTheme() {
  theme.value = theme.value === 'light' ? 'dark' : 'light'
  localStorage.setItem('theme', theme.value)
  applyTheme()
}

// apply persisted theme on load
applyTheme()
