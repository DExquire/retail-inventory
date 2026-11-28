<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'

const props = defineProps<{ modelValue: string; options: string[]; placeholder?: string }>()
const emit = defineEmits<{ (e: 'update:modelValue', v: string): void }>()

const open = ref(false)
const root = ref<HTMLElement | null>(null)

const filtered = computed(() => {
  const q = props.modelValue.trim().toLowerCase()
  const base = [...new Set(props.options)].filter((o) => o)
  return q ? base.filter((o) => o.toLowerCase().includes(q)) : base
})

function onInput(e: Event) {
  emit('update:modelValue', (e.target as HTMLInputElement).value)
  open.value = true
}
function choose(v: string) {
  emit('update:modelValue', v)
  open.value = false
}
function onDocClick(e: MouseEvent) {
  if (root.value && !root.value.contains(e.target as Node)) open.value = false
}
function onKey(e: KeyboardEvent) {
  if (e.key === 'Escape') open.value = false
}

onMounted(() => {
  document.addEventListener('mousedown', onDocClick)
  document.addEventListener('keydown', onKey)
})
onBeforeUnmount(() => {
  document.removeEventListener('mousedown', onDocClick)
  document.removeEventListener('keydown', onKey)
})
</script>

<template>
  <div class="cb" ref="root">
    <input
      class="cb-input"
      :value="modelValue"
      :placeholder="placeholder"
      @input="onInput"
      @focus="open = true" />
    <button type="button" class="cb-chev" tabindex="-1" @click="open = !open">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg>
    </button>
    <transition name="cb-pop">
      <div v-if="open && filtered.length" class="cb-menu" role="listbox">
        <button
          v-for="o in filtered"
          :key="o"
          type="button"
          class="cb-opt"
          :class="{ sel: o === modelValue }"
          @mousedown.prevent="choose(o)">
          {{ o }}
        </button>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.cb { position: relative; width: 100%; }
.cb-input { width: 100%; padding-right: 34px; }
.cb-chev { position: absolute; right: 6px; top: 50%; transform: translateY(-50%);
  background: transparent; border: none; box-shadow: none; padding: 6px; cursor: pointer; color: var(--dim); display: grid; place-items: center; }
.cb-chev:hover { color: var(--indigo); transform: translateY(-50%); filter: none; }
.cb-chev svg { width: 16px; height: 16px; }

.cb-menu {
  position: absolute; z-index: 40; top: calc(100% + 6px); left: 0; right: 0;
  background: var(--panel); border: 1px solid var(--line); border-radius: 12px;
  padding: 6px; box-shadow: 0 18px 44px -20px rgba(10, 15, 40, .6); max-height: 220px; overflow: auto;
}
.cb-opt {
  width: 100%; display: block; text-align: left; font: inherit; cursor: pointer;
  padding: 9px 10px; border: none; border-radius: 8px; background: transparent; color: var(--text);
  box-shadow: none; transition: background .12s; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.cb-opt:hover { background: var(--panel-2); transform: none; filter: none; }
.cb-opt.sel { color: var(--indigo); font-weight: 600; }

.cb-pop-enter-active, .cb-pop-leave-active { transition: opacity .14s ease, transform .14s ease; }
.cb-pop-enter-from, .cb-pop-leave-to { opacity: 0; transform: translateY(-6px); }
</style>
