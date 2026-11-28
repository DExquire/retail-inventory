<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  modelValue: number
  min?: number
  max?: number
  step?: number
  placeholder?: string
}>()
const emit = defineEmits<{ (e: 'update:modelValue', v: number): void }>()

const step = computed(() => props.step ?? 1)
const decimals = computed(() => (String(step.value).split('.')[1] || '').length)

function clamp(n: number) {
  if (props.min != null) n = Math.max(props.min, n)
  if (props.max != null) n = Math.min(props.max, n)
  return n
}
function roundStep(n: number) {
  return Number(n.toFixed(decimals.value))
}

function onInput(e: Event) {
  const v = parseFloat((e.target as HTMLInputElement).value)
  emit('update:modelValue', Number.isNaN(v) ? 0 : v)
}
function bump(dir: number) {
  const base = Number.isFinite(props.modelValue) ? props.modelValue : 0
  emit('update:modelValue', clamp(roundStep(base + dir * step.value)))
}
</script>

<template>
  <div class="nf">
    <input
      type="number"
      :value="modelValue"
      :min="min"
      :max="max"
      :step="step"
      :placeholder="placeholder"
      @input="onInput" />
    <div class="nf-btns">
      <button type="button" tabindex="-1" aria-label="Increase" @click="bump(1)">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M6 15l6-6 6 6"/></svg>
      </button>
      <button type="button" tabindex="-1" aria-label="Decrease" @click="bump(-1)">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg>
      </button>
    </div>
  </div>
</template>

<style scoped>
.nf { position: relative; width: 100%; }
.nf input { width: 100%; padding-right: 34px; }
/* hide native spinners */
.nf input::-webkit-outer-spin-button,
.nf input::-webkit-inner-spin-button { -webkit-appearance: none; margin: 0; }
.nf input { -moz-appearance: textfield; appearance: textfield; }

.nf-btns { position: absolute; right: 5px; top: 50%; transform: translateY(-50%); display: flex; flex-direction: column; gap: 2px; }
.nf-btns button {
  width: 22px; height: 15px; padding: 0; border-radius: 5px; cursor: pointer;
  background: var(--panel-2); color: var(--muted); border: 1px solid var(--line);
  box-shadow: none; display: grid; place-items: center;
}
.nf-btns button:hover { color: var(--indigo); border-color: var(--indigo); background: var(--input-bg); transform: none; filter: none; }
.nf-btns button:active { transform: translateY(0.5px); }
.nf-btns svg { width: 12px; height: 12px; }
</style>
