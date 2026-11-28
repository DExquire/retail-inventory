<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { api, type MovementType, type Product, type StockMovement } from '../api'
import { useI18n } from '../i18n'
import SelectBox from './SelectBox.vue'
import NumberField from './NumberField.vue'

const props = defineProps<{ product: Product }>()
const emit = defineEmits<{ (e: 'done'): void; (e: 'close'): void }>()
const { t } = useI18n()

const currentStock = ref(props.product.stock)
const history = ref<StockMovement[]>([])
const loading = ref(false)
const error = ref('')

const form = reactive<{ type: MovementType; quantity: number; reason: string }>({
  type: 'SALE',
  quantity: 1,
  reason: ''
})

const types: MovementType[] = ['SALE', 'WRITE_OFF', 'RECEIPT', 'RETURN']
const typeOptions = computed(() => types.map((ty) => ({ value: ty, label: t('type.' + ty) })))

async function loadHistory() {
  try {
    history.value = await api.movements(props.product.id!)
  } catch (e) {
    error.value = (e as Error).message
  }
}

async function submit() {
  error.value = ''
  if (form.quantity <= 0) { error.value = 'Quantity must be positive'; return }
  loading.value = true
  try {
    const m = await api.recordMovement(props.product.id!, {
      type: form.type,
      quantity: form.quantity,
      reason: form.reason || undefined
    })
    currentStock.value = m.resultingStock
    form.quantity = 1
    form.reason = ''
    await loadHistory()
    emit('done')
  } catch (e) {
    error.value = (e as Error).message
  } finally {
    loading.value = false
  }
}

function fmt(ts: string) { return new Date(ts).toLocaleString() }
function signed(n: number) { return n > 0 ? `+${n}` : `${n}` }

onMounted(loadHistory)
</script>

<template>
  <form class="card grid stockdlg" @submit.prevent="submit">
    <div>
      <h3 style="margin:0">{{ t('stock.title') }}</h3>
      <span class="sub">{{ product.name }} · SKU {{ product.sku }} · {{ t('stock.current') }}
        <b :style="{ color: currentStock <= product.reorderLevel ? 'var(--danger)' : 'var(--text)' }">{{ currentStock }}</b>
      </span>
    </div>

    <div class="row">
      <div class="field"><label>{{ t('stock.operation') }}</label>
        <SelectBox :model-value="form.type" @update:model-value="form.type = $event as MovementType" :options="typeOptions" />
      </div>
      <div class="field"><label>{{ t('stock.quantity') }}</label>
        <NumberField v-model="form.quantity" :min="1" placeholder="1" />
      </div>
      <div class="field" style="flex:2"><label>{{ t('stock.reason') }}</label>
        <input v-model="form.reason" :placeholder="t('stock.reasonPh')" />
      </div>
    </div>

    <p v-if="error" class="muted" :style="{ color: 'var(--danger)', margin: 0, fontSize: '13px' }">{{ error }}</p>

    <div class="row">
      <button type="submit" :disabled="loading">{{ loading ? t('stock.saving') : t('stock.record') }}</button>
      <button type="button" class="secondary" @click="emit('close')">{{ t('common.close') }}</button>
    </div>

    <div class="hist">
      <div class="hist-head">{{ t('stock.history') }}</div>
      <div v-if="!history.length" class="muted" style="font-size:13px">{{ t('stock.noMovements') }}</div>
      <div v-for="m in history" :key="m.id" class="hrow">
        <span class="badge" :class="m.quantity >= 0 ? 'ok' : 'low'">{{ t('type.' + m.type) }}</span>
        <span class="qty" :style="{ color: m.quantity >= 0 ? 'var(--green,#1f8f5c)' : 'var(--danger)' }">{{ signed(m.quantity) }}</span>
        <span class="muted">→ {{ m.resultingStock }}</span>
        <span class="muted reason">{{ m.reason || '—' }}</span>
        <span class="muted when">{{ fmt(m.createdAt) }}</span>
      </div>
    </div>
  </form>
</template>

<style scoped>
.stockdlg { width: 100%; max-width: 620px; }
.sub { font-size: 12px; color: var(--muted); }
.field { display: grid; gap: 6px; flex: 1; }
.field label { font-size: 12px; font-weight: 600; color: var(--muted); }
.hist { border-top: 1px solid var(--line); padding-top: 12px; max-height: 240px; overflow: auto; }
.hist-head { font-size: 11px; font-weight: 700; letter-spacing: .05em; text-transform: uppercase; color: var(--dim, #99a1b7); margin-bottom: 8px; }
.hrow { display: grid; grid-template-columns: auto 42px auto 1fr auto; gap: 8px; align-items: center; font-size: 12.5px; padding: 6px 0; border-bottom: 1px solid var(--line); }
.hrow:last-child { border-bottom: none; }
.qty { font-weight: 700; font-variant-numeric: tabular-nums; text-align: right; }
.reason { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.when { font-size: 11px; }
</style>
