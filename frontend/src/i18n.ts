import { ref } from 'vue'

export type Locale = 'en' | 'de'

const stored = localStorage.getItem('locale') as Locale | null
export const locale = ref<Locale>(stored ?? 'en')

type Dict = Record<string, string>

const messages: Record<Locale, Dict> = {
  en: {
    'common.loading': 'Loading…',
    'common.save': 'Save',
    'common.cancel': 'Cancel',
    'common.close': 'Close',

    'header.add': '+ Add product',
    'header.logout': 'Log out',

    'stats.products': 'Products',
    'stats.lowStock': 'Low stock',
    'stats.categories': 'Categories',
    'stats.inventoryValue': 'Inventory value',

    'toolbar.search': 'Search name, SKU, supplier…',
    'toolbar.allCategories': 'All categories',
    'toolbar.all': 'All',
    'toolbar.reorderOnly': 'Reorder only',

    'table.product': 'Product',
    'table.sku': 'SKU',
    'table.category': 'Category',
    'table.price': 'Price',
    'table.stock': 'Stock',
    'table.status': 'Status',
    'table.readOnly': 'read-only',
    'table.noMatch': 'No products match your filters',

    'status.ok': 'OK',
    'status.reorder': 'Reorder',
    'stock.min': 'min',

    'actions.stock': 'Stock',
    'actions.edit': 'Edit',
    'actions.delete': 'Delete',

    'login.subtitle': 'Sign in to continue',
    'login.username': 'Username',
    'login.password': 'Password',
    'login.signIn': 'Sign in',
    'login.signingIn': 'Signing in…',
    'login.demo': 'Demo: admin / admin123 (full access) · viewer / viewer123 (read-only)',

    'form.new': 'New product',
    'form.edit': 'Edit product',
    'form.subtitleNew': 'Create inventory record',
    'form.subtitleEdit': 'Update inventory record',
    'form.name': 'Name',
    'form.sku': 'SKU',
    'form.category': 'Category',
    'form.supplier': 'Supplier',
    'form.price': 'Price (€)',
    'form.stock': 'Stock',
    'form.reorderLevel': 'Reorder level',

    'stock.title': 'Stock movement',
    'stock.current': 'current stock',
    'stock.operation': 'Operation',
    'stock.quantity': 'Quantity',
    'stock.reason': 'Reason (optional)',
    'stock.reasonPh': 'e.g. Order #1024, stocktake, damaged…',
    'stock.record': 'Record movement',
    'stock.saving': 'Saving…',
    'stock.history': 'History',
    'stock.noMovements': 'No movements yet.',
    'type.SALE': 'Sale (−)',
    'type.WRITE_OFF': 'Write-off (−)',
    'type.RECEIPT': 'Receipt (+)',
    'type.RETURN': 'Return (+)'
  },
  de: {
    'common.loading': 'Lädt…',
    'common.save': 'Speichern',
    'common.cancel': 'Abbrechen',
    'common.close': 'Schließen',

    'header.add': '+ Produkt hinzufügen',
    'header.logout': 'Abmelden',

    'stats.products': 'Produkte',
    'stats.lowStock': 'Geringer Bestand',
    'stats.categories': 'Kategorien',
    'stats.inventoryValue': 'Lagerwert',

    'toolbar.search': 'Name, SKU, Lieferant suchen…',
    'toolbar.allCategories': 'Alle Kategorien',
    'toolbar.all': 'Alle',
    'toolbar.reorderOnly': 'Nur Nachbestellung',

    'table.product': 'Produkt',
    'table.sku': 'SKU',
    'table.category': 'Kategorie',
    'table.price': 'Preis',
    'table.stock': 'Bestand',
    'table.status': 'Status',
    'table.readOnly': 'nur Lesen',
    'table.noMatch': 'Keine Produkte entsprechen den Filtern',

    'status.ok': 'OK',
    'status.reorder': 'Nachbestellen',
    'stock.min': 'Min.',

    'actions.stock': 'Bestand',
    'actions.edit': 'Bearbeiten',
    'actions.delete': 'Löschen',

    'login.subtitle': 'Zum Fortfahren anmelden',
    'login.username': 'Benutzername',
    'login.password': 'Passwort',
    'login.signIn': 'Anmelden',
    'login.signingIn': 'Anmeldung…',
    'login.demo': 'Demo: admin / admin123 (Vollzugriff) · viewer / viewer123 (nur Lesen)',

    'form.new': 'Neues Produkt',
    'form.edit': 'Produkt bearbeiten',
    'form.subtitleNew': 'Lagerdatensatz anlegen',
    'form.subtitleEdit': 'Lagerdatensatz aktualisieren',
    'form.name': 'Name',
    'form.sku': 'SKU',
    'form.category': 'Kategorie',
    'form.supplier': 'Lieferant',
    'form.price': 'Preis (€)',
    'form.stock': 'Bestand',
    'form.reorderLevel': 'Meldebestand',

    'stock.title': 'Lagerbewegung',
    'stock.current': 'aktueller Bestand',
    'stock.operation': 'Vorgang',
    'stock.quantity': 'Menge',
    'stock.reason': 'Grund (optional)',
    'stock.reasonPh': 'z. B. Bestellung #1024, Inventur, beschädigt…',
    'stock.record': 'Bewegung erfassen',
    'stock.saving': 'Speichern…',
    'stock.history': 'Verlauf',
    'stock.noMovements': 'Noch keine Bewegungen.',
    'type.SALE': 'Verkauf (−)',
    'type.WRITE_OFF': 'Abschreibung (−)',
    'type.RECEIPT': 'Wareneingang (+)',
    'type.RETURN': 'Rückgabe (+)'
  }
}

export function setLocale(l: Locale) {
  locale.value = l
  localStorage.setItem('locale', l)
}

// Reading locale.value here makes any template calling t() reactive to language changes.
export function t(key: string): string {
  return messages[locale.value][key] ?? messages.en[key] ?? key
}

export function useI18n() {
  return { t, locale, setLocale }
}
