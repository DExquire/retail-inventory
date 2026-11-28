<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useProductStore } from './stores/products'
import { useAuthStore } from './stores/auth'
import { useI18n } from './i18n'
import { theme, toggleTheme } from './theme'
import ProductForm from './components/ProductForm.vue'
import LoginView from './components/LoginView.vue'
import StockDialog from './components/StockDialog.vue'
import SelectBox from './components/SelectBox.vue'
import type { Product } from './api'

const store = useProductStore()
const auth = useAuthStore()
const { t, locale, setLocale } = useI18n()
const editing = ref<Product | null>(null)
const showForm = ref(false)
const search = ref('')
const onlyLow = ref(false)
const stockProduct = ref<Product | null>(null)

function openStock(p: Product) { stockProduct.value = p }

// load inventory once authenticated (reads require a valid JWT)
watch(() => auth.isAuthed, (v) => { if (v) store.load() }, { immediate: true })

function openNew() { editing.value = null; showForm.value = true }
function openEdit(p: Product) { editing.value = p; showForm.value = true }
async function onSave(p: Product) { await store.save(p); showForm.value = false }
function money(n: number) { return '€' + Number(n).toFixed(2) }
function isLow(p: Product) { return p.stock <= p.reorderLevel }

const categoryOptions = computed(() => [
  { value: '', label: t('toolbar.allCategories') },
  ...store.categories.map((c) => ({ value: c, label: c }))
])

const rows = computed(() => {
  const q = search.value.trim().toLowerCase()
  return store.filtered.filter((p) => {
    if (onlyLow.value && !isLow(p)) return false
    if (!q) return true
    return (p.name + ' ' + p.sku + ' ' + p.category + ' ' + (p.supplier ?? '')).toLowerCase().includes(q)
  })
})
</script>

<template>
  <LoginView v-if="!auth.isAuthed" />

  <div class="app" v-else>
    <!-- hero -->
    <header class="card hero">
      <div class="brand">
        <div class="logo">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 7l9-4 9 4-9 4-9-4z" /><path d="M3 7v10l9 4 9-4V7" /><path d="M12 11v10" />
          </svg>
        </div>
        <div>
          <h1>Retail <span class="accent">Inventory</span></h1>
          <span class="tag">Vue 3 · TypeScript · Pinia · Spring Boot · JWT · PostgreSQL</span>
        </div>
      </div>
      <div class="grid" style="justify-items:end;gap:10px">
        <div class="userbar">
          <button class="ghost ticon" @click="toggleTheme()" :title="theme === 'dark' ? 'Light mode' : 'Dark mode'">
            {{ theme === 'dark' ? '☀' : '☾' }}
          </button>
          <div class="langsw">
            <button class="ghost" :class="{ active: locale === 'en' }" @click="setLocale('en')">EN</button>
            <button class="ghost" :class="{ active: locale === 'de' }" @click="setLocale('de')">DE</button>
          </div>
          <span class="userchip">{{ auth.username }} · {{ auth.role }}</span>
          <button class="ghost" @click="auth.logout()">{{ t('header.logout') }}</button>
        </div>
        <button v-if="auth.isAdmin" @click="openNew">{{ t('header.add') }}</button>
      </div>
    </header>

    <!-- stats -->
    <section class="stats" v-if="store.stats">
      <div class="card stat">
        <div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M20 7L12 3 4 7v10l8 4 8-4V7z"/><path d="M4 7l8 4 8-4"/></svg></div>
        <div class="label">{{ t('stats.products') }}</div>
        <div class="num glow">{{ store.stats.totalProducts }}</div>
        <div class="spark"></div>
      </div>
      <div class="card stat v3">
        <div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M12 9v4M12 17h.01"/><path d="M10.3 3.9L2 18a2 2 0 001.7 3h16.6a2 2 0 001.7-3L13.7 3.9a2 2 0 00-3.4 0z"/></svg></div>
        <div class="label">{{ t('stats.lowStock') }}</div>
        <div class="num warn">{{ store.stats.lowStockCount }}</div>
        <div class="spark"></div>
      </div>
      <div class="card stat v2">
        <div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg></div>
        <div class="label">{{ t('stats.categories') }}</div>
        <div class="num">{{ store.stats.categories }}</div>
        <div class="spark"></div>
      </div>
      <div class="card stat v4">
        <div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M12 1v22M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/></svg></div>
        <div class="label">{{ t('stats.inventoryValue') }}</div>
        <div class="num glow">{{ money(store.stats.inventoryValue) }}</div>
        <div class="spark"></div>
      </div>
    </section>

    <!-- toolbar -->
    <div class="toolbar">
      <div class="search">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M21 21l-4-4"/></svg>
        <input v-model="search" :placeholder="t('toolbar.search')" />
      </div>
      <SelectBox v-model="store.categoryFilter" :options="categoryOptions" style="width:210px" />
      <div class="seg">
        <button class="ghost" :class="{ active: !onlyLow }" @click="onlyLow = false">{{ t('toolbar.all') }}</button>
        <button class="ghost" :class="{ active: onlyLow }" @click="onlyLow = true">{{ t('toolbar.reorderOnly') }}</button>
      </div>
      <span class="muted mono" style="font-size:12px" v-if="store.error" :style="{ color: 'var(--danger)' }">{{ store.error }}</span>
    </div>

    <!-- table -->
    <div class="card tablewrap">
      <table>
        <thead>
          <tr><th>{{ t('table.product') }}</th><th>{{ t('table.sku') }}</th><th>{{ t('table.category') }}</th><th>{{ t('table.price') }}</th><th>{{ t('table.stock') }}</th><th>{{ t('table.status') }}</th><th></th></tr>
        </thead>
        <tbody>
          <tr v-for="p in rows" :key="p.id">
            <td class="cell-name">{{ p.name }}</td>
            <td><span class="sku">{{ p.sku }}</span></td>
            <td><span class="catchip" v-if="p.category">{{ p.category }}</span></td>
            <td><span class="price">{{ money(p.price) }}</span></td>
            <td>
              <span class="stockval" :class="{ low: isLow(p) }">{{ p.stock }}</span>
              <span class="stockmin">/ {{ t('stock.min') }} {{ p.reorderLevel }}</span>
            </td>
            <td>
              <span class="badge" :class="isLow(p) ? 'low' : 'ok'">
                <span class="d"></span>{{ isLow(p) ? t('status.reorder') : t('status.ok') }}
              </span>
            </td>
            <td class="row" style="gap:6px;justify-content:flex-end;flex-wrap:nowrap">
              <template v-if="auth.isAdmin">
                <button class="secondary" @click="openStock(p)">{{ t('actions.stock') }}</button>
                <button class="secondary" @click="openEdit(p)">{{ t('actions.edit') }}</button>
                <button class="danger" @click="p.id && store.remove(p.id)">{{ t('actions.delete') }}</button>
              </template>
              <span v-else class="muted mono" style="font-size:11px">{{ t('table.readOnly') }}</span>
            </td>
          </tr>
          <tr v-if="!rows.length">
            <td colspan="7"><div class="empty">{{ store.loading ? t('common.loading') : t('table.noMatch') }}</div></td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- modal form (admins only) -->
    <div class="overlay" v-if="showForm && auth.isAdmin" @click.self="showForm = false">
      <ProductForm class="modal" :model="editing" :categories="store.categories" @save="onSave" @cancel="showForm = false" />
    </div>

    <!-- stock movement dialog (admins only) -->
    <div class="overlay" v-if="stockProduct && auth.isAdmin" @click.self="stockProduct = null">
      <StockDialog class="modal" :product="stockProduct" @done="store.load()" @close="stockProduct = null" />
    </div>
  </div>
</template>

<style scoped>
.userbar { display: flex; align-items: center; gap: 8px; }
.userchip { font-size: 12px; font-weight: 600; color: var(--muted); background: var(--panel-2); border: 1px solid var(--line); padding: 5px 10px; border-radius: 999px; }
.ticon { padding: 7px 10px; font-size: 14px; line-height: 1; }
.langsw { display: flex; gap: 4px; }
.langsw .ghost { padding: 6px 9px; font-size: 11px; font-weight: 700; }
.stockval { font-weight: 700; font-variant-numeric: tabular-nums; }
.stockval.low { color: var(--danger); }
.stockmin { color: var(--dim); font-size: 12px; margin-left: 5px; }
</style>
