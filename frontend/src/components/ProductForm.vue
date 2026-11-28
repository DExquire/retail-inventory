<script setup lang="ts">
import { reactive, watch } from 'vue'
import { useI18n } from '../i18n'
import ComboBox from './ComboBox.vue'
import NumberField from './NumberField.vue'
import type { Product } from '../api'

const props = withDefaults(defineProps<{ model: Product | null; categories?: string[] }>(), {
  categories: () => []
})
const emit = defineEmits<{ (e: 'save', p: Product): void; (e: 'cancel'): void }>()
const { t } = useI18n()

const empty = (): Product => ({ name: '', sku: '', category: '', price: 0, stock: 0, reorderLevel: 0, supplier: '' })
const form = reactive<Product>(empty())

watch(
  () => props.model,
  (m) => Object.assign(form, m ? { ...m } : empty()),
  { immediate: true }
)

function submit() {
  emit('save', { ...form })
}
</script>

<template>
  <form class="card grid" @submit.prevent="submit">
    <div>
      <h3>{{ form.id ? t('form.edit') : t('form.new') }}</h3>
      <span class="tag">{{ form.id ? t('form.subtitleEdit') : t('form.subtitleNew') }}</span>
    </div>
    <div class="row">
      <div class="field" style="flex:2"><label>{{ t('form.name') }}</label><input v-model="form.name" placeholder="Wireless mouse" required /></div>
      <div class="field"><label>{{ t('form.sku') }}</label><input v-model="form.sku" placeholder="SKU-001" required /></div>
    </div>
    <div class="row">
      <div class="field"><label>{{ t('form.category') }}</label><ComboBox v-model="form.category" :options="categories" placeholder="Electronics" /></div>
      <div class="field"><label>{{ t('form.supplier') }}</label><input v-model="form.supplier" placeholder="Acme Co." /></div>
    </div>
    <div class="row">
      <div class="field"><label>{{ t('form.price') }}</label><NumberField v-model="form.price" :step="0.01" :min="0" placeholder="0.00" /></div>
      <div class="field"><label>{{ t('form.stock') }}</label><NumberField v-model="form.stock" :min="0" placeholder="0" /></div>
      <div class="field"><label>{{ t('form.reorderLevel') }}</label><NumberField v-model="form.reorderLevel" :min="0" placeholder="0" /></div>
    </div>
    <div class="row" style="margin-top:4px">
      <button type="submit">{{ t('common.save') }}</button>
      <button type="button" class="secondary" @click="emit('cancel')">{{ t('common.cancel') }}</button>
    </div>
  </form>
</template>
