import { defineStore } from 'pinia'
import { api, type Product, type Stats } from '../api'

export const useProductStore = defineStore('products', {
  state: () => ({
    items: [] as Product[],
    stats: null as Stats | null,
    loading: false,
    error: '' as string,
    categoryFilter: '' as string
  }),
  getters: {
    categories: (s) => Array.from(new Set(s.items.map((p) => p.category))).sort(),
    filtered: (s) =>
      s.categoryFilter ? s.items.filter((p) => p.category === s.categoryFilter) : s.items
  },
  actions: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        this.items = await api.list()
        this.stats = await api.stats()
      } catch (e) {
        this.error = String(e)
      } finally {
        this.loading = false
      }
    },
    async save(p: Product) {
      if (p.id) await api.update(p.id, p)
      else await api.create(p)
      await this.load()
    },
    async remove(id: number) {
      await api.remove(id)
      await this.load()
    }
  }
})
