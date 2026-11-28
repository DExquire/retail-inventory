<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'

interface Option { value: string; label: string }

const props = defineProps<{ modelValue: string; options: Option[] }>()
const emit = defineEmits<{ (e: 'update:modelValue', v: string): void }>()

const open = ref(false)
const root = ref<HTMLElement | null>(null)

const selectedLabel = computed(
  () => props.options.find((o) => o.value === props.modelValue)?.label ?? ''
)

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
  <div class="sb" ref="root">
    <button type="button" class="sb-trigger" :class="{ open }" @click="open = !open">
      <span class="sb-val">{{ selectedLabel }}</span>
      <svg class="sb-chev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg>
    </button>
    <transition name="sb-pop">
      <div v-if="open" class="sb-menu" role="listbox">
        <button
          v-for="o in options"
          :key="o.value"
          type="button"
          class="sb-opt"
          :class="{ sel: o.value === modelValue }"
          role="option"
          :aria-selected="o.value === modelValue"
          @click="choose(o.value)">
          <span class="sb-check">
            <svg v-if="o.value === modelValue" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="M20 6L9 17l-5-5"/></svg>
          </span>
          <span class="sb-label">{{ o.label }}</span>
        </button>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.sb { position: relative; width: 100%; }
.sb-trigger {
  width: 100%; display: flex; align-items: center; justify-content: space-between; gap: 8px;
  font: inherit; cursor: pointer; padding: 10px 12px; border-radius: 10px;
  border: 1px solid var(--line-strong); background: var(--input-bg); color: var(--text);
  box-shadow: none; transition: border-color .15s, box-shadow .15s;
}
.sb-trigger:hover { border-color: var(--indigo); transform: none; filter: none; }
.sb-trigger.open { border-color: var(--indigo); box-shadow: 0 0 0 3px rgba(75, 63, 196, .15); }
.sb-val { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 500; }
.sb-chev { width: 16px; height: 16px; color: var(--dim); flex: none; transition: transform .18s ease; }
.sb-trigger.open .sb-chev { transform: rotate(180deg); }

.sb-menu {
  position: absolute; z-index: 40; top: calc(100% + 6px); left: 0; right: 0;
  background: var(--panel); border: 1px solid var(--line); border-radius: 12px;
  padding: 6px; box-shadow: 0 18px 44px -20px rgba(10, 15, 40, .6); max-height: 260px; overflow: auto;
}
.sb-opt {
  width: 100%; display: flex; align-items: center; gap: 8px; text-align: left;
  font: inherit; cursor: pointer; padding: 9px 10px; border: none; border-radius: 8px;
  background: transparent; color: var(--text); box-shadow: none; transition: background .12s;
}
.sb-opt:hover { background: var(--panel-2); transform: none; filter: none; }
.sb-opt.sel { color: var(--indigo); font-weight: 600; }
.sb-check { width: 16px; flex: none; display: grid; place-items: center; color: var(--indigo); }
.sb-check svg { width: 15px; height: 15px; }
.sb-label { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.sb-pop-enter-active, .sb-pop-leave-active { transition: opacity .14s ease, transform .14s ease; }
.sb-pop-enter-from, .sb-pop-leave-to { opacity: 0; transform: translateY(-6px); }
</style>
