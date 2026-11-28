<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useI18n } from '../i18n'
import { theme, toggleTheme } from '../theme'

const auth = useAuthStore()
const { t, locale, setLocale } = useI18n()
const username = ref('admin')
const password = ref('admin123')
const showPassword = ref(false)

async function submit() {
  await auth.login(username.value.trim(), password.value)
}
</script>

<template>
  <div class="login-wrap">
    <form class="card login" @submit.prevent="submit">
      <div class="toprow">
        <div class="brand">
          <div class="logo">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 7l9-4 9 4-9 4-9-4z" /><path d="M3 7v10l9 4 9-4V7" /><path d="M12 11v10" />
            </svg>
          </div>
          <div>
            <h1 style="font-size:18px">Retail <span class="accent">Inventory</span></h1>
            <span class="tag">{{ t('login.subtitle') }}</span>
          </div>
        </div>
        <div class="ctrls">
          <button type="button" class="ghost ticon" @click="toggleTheme()">{{ theme === 'dark' ? '☀' : '☾' }}</button>
          <button type="button" class="ghost" :class="{ active: locale === 'en' }" @click="setLocale('en')">EN</button>
          <button type="button" class="ghost" :class="{ active: locale === 'de' }" @click="setLocale('de')">DE</button>
        </div>
      </div>

      <div class="field">
        <label>{{ t('login.username') }}</label>
        <input v-model="username" autocomplete="username" required />
      </div>
      <div class="field">
        <label>{{ t('login.password') }}</label>
        <div class="pwd">
          <input v-model="password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password" required />
          <button type="button" class="eye" @click="showPassword = !showPassword"
            :title="showPassword ? 'Hide password' : 'Show password'" :aria-label="showPassword ? 'Hide password' : 'Show password'">
            <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3l18 18"/><path d="M10.6 10.6a3 3 0 0 0 4.2 4.2"/><path d="M9.9 4.2A10.9 10.9 0 0 1 12 4c6.5 0 10 7 10 7a18.5 18.5 0 0 1-3.2 4.2M6.6 6.6A18.5 18.5 0 0 0 2 11s3.5 7 10 7a10.9 10.9 0 0 0 3-.4"/></svg>
          </button>
        </div>
      </div>

      <p v-if="auth.error" class="err">{{ auth.error }}</p>

      <button type="submit" :disabled="auth.loading">{{ auth.loading ? t('login.signingIn') : t('login.signIn') }}</button>

      <p class="hint">{{ t('login.demo') }}</p>
    </form>
  </div>
</template>

<style scoped>
.login-wrap { min-height: 100vh; display: grid; place-items: center; padding: 20px; }
.login { width: 100%; max-width: 380px; display: flex; flex-direction: column; gap: 14px; }
.toprow { display: flex; align-items: flex-start; justify-content: space-between; gap: 10px; }
.brand { display: flex; align-items: center; gap: 12px; }
.ctrls { display: flex; gap: 4px; }
.ctrls .ghost { padding: 6px 9px; font-size: 11px; font-weight: 700; }
.ctrls .ticon { font-size: 13px; }
.logo { width: 42px; height: 42px; border-radius: 12px; display: grid; place-items: center; color: #fff;
  background: linear-gradient(135deg, var(--indigo, #4b3fc4), var(--teal, #17b8b0)); }
.logo svg { width: 22px; height: 22px; }
.accent { color: var(--indigo, #4b3fc4); }
.tag { font-size: 11.5px; color: var(--dim, #99a1b7); }
.field { display: grid; gap: 6px; }
.field label { font-size: 12px; font-weight: 600; color: var(--muted, #727b93); }
.pwd { position: relative; }
.pwd input { width: 100%; padding-right: 40px; }
.eye { position: absolute; right: 6px; top: 50%; transform: translateY(-50%); background: transparent; border: none; box-shadow: none;
  padding: 6px; cursor: pointer; color: var(--dim, #99a1b7); display: grid; place-items: center; }
.eye:hover { color: var(--indigo, #4b3fc4); transform: translateY(-50%); filter: none; }
.eye svg { width: 18px; height: 18px; }
.err { color: var(--danger, #e5566b); font-size: 13px; margin: 0; }
.hint { font-size: 11.5px; color: var(--dim, #99a1b7); margin: 2px 0 0; text-align: center; }
</style>
