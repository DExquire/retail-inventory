export interface Product {
  id?: number
  name: string
  sku: string
  category: string
  price: number
  stock: number
  reorderLevel: number
  supplier: string
}

export interface Stats {
  totalProducts: number
  lowStockCount: number
  inventoryValue: number
  categories: number
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface AuthResult {
  token: string
  username: string
  role: string
}

export type MovementType = 'SALE' | 'RECEIPT' | 'RETURN' | 'WRITE_OFF'

export interface StockMovement {
  id: number
  productId: number
  productName: string
  type: MovementType
  quantity: number
  resultingStock: number
  reason: string | null
  createdAt: string
}

const API_BASE = import.meta.env.VITE_API_BASE || '/api'
const BASE = `${API_BASE}/products`

/* ---- JWT token handling ---- */
let token: string | null = localStorage.getItem('token')
export function setToken(t: string | null) {
  token = t
  if (t) localStorage.setItem('token', t)
  else localStorage.removeItem('token')
}
export function getToken() { return token }

function headers(withBody = false): Record<string, string> {
  const h: Record<string, string> = {}
  if (withBody) h['Content-Type'] = 'application/json'
  if (token) h['Authorization'] = `Bearer ${token}`
  return h
}

async function json<T>(r: Response): Promise<T> {
  if (!r.ok) {
    let msg = `${r.status} ${r.statusText}`
    try {
      const body = await r.json()
      if (body?.message) msg = body.message
    } catch {
      /* ignore non-JSON error bodies */
    }
    throw new Error(msg)
  }
  return r.status === 204 ? (undefined as T) : r.json()
}

export const auth = {
  login: (username: string, password: string) =>
    fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    }).then(json<AuthResult>)
}

export const api = {
  list: () =>
    fetch(`${BASE}?size=500&sort=name,asc`, { headers: headers() })
      .then(json<Page<Product>>)
      .then((p) => p.content),
  stats: () => fetch(`${BASE}/stats`, { headers: headers() }).then(json<Stats>),
  create: (p: Product) =>
    fetch(BASE, { method: 'POST', headers: headers(true), body: JSON.stringify(p) }).then(json<Product>),
  update: (id: number, p: Product) =>
    fetch(`${BASE}/${id}`, { method: 'PUT', headers: headers(true), body: JSON.stringify(p) }).then(json<Product>),
  remove: (id: number) => fetch(`${BASE}/${id}`, { method: 'DELETE', headers: headers() }).then(json<void>),
  movements: (id: number) =>
    fetch(`${BASE}/${id}/movements`, { headers: headers() }).then(json<StockMovement[]>),
  recordMovement: (id: number, body: { type: MovementType; quantity: number; reason?: string }) =>
    fetch(`${BASE}/${id}/movements`, { method: 'POST', headers: headers(true), body: JSON.stringify(body) }).then(json<StockMovement>)
}
