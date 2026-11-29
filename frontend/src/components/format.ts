// Helpers de formatage des dates (l'API utilise des LocalDateTime ISO : "2025-06-01T10:30:00")

export function formatDateTime(iso?: string | null): string {
  if (!iso) return '—'
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return iso
  return d.toLocaleString('fr-FR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export function formatDate(iso?: string | null): string {
  if (!iso) return '—'
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return iso
  return d.toLocaleDateString('fr-FR', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

export function formatPrice(v: number | null | undefined): string {
  if (v === null || v === undefined) return '—'
  return `${v.toFixed(2)} €`
}

/** Valeur ISO pour un <input type="datetime-local"> à partir d'une date ISO API. */
export function toInputDateTime(iso?: string | null): string {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return ''
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

/** Convertit la valeur d'un <input type="datetime-local"> en ISO complet pour l'API (LocalDateTime.parse). */
export function fromInputDateTime(value: string): string | null {
  if (!value) return null
  return value.length === 16 ? `${value}:00` : value
}

export type VenteStatus = 'a-venir' | 'ouverte' | 'terminee' | 'paiement-ouvert'

export function venteStatus(vente?: { debutVente: string; finVente: string; finPaiement: string } | null, now = new Date()): VenteStatus | null {
  if (!vente) return null
  const debut = new Date(vente.debutVente)
  const fin = new Date(vente.finVente)
  const finPaie = new Date(vente.finPaiement)
  if (now < debut) return 'a-venir'
  if (now <= fin) return 'ouverte'
  if (now <= finPaie) return 'paiement-ouvert'
  return 'terminee'
}

export function venteStatusLabel(status: VenteStatus | null): string {
  switch (status) {
    case 'ouverte':
      return '🟢 Vente en cours'
    case 'a-venir':
      return '🕒 Vente bientôt ouverte'
    case 'paiement-ouvert':
      return '💳 Paiements ouverts'
    case 'terminee':
      return '🔴 Vente terminée'
    default:
      return '🚫 Pas de vente'
  }
}

export function venteStatusColor(status: VenteStatus | null): string {
  switch (status) {
    case 'ouverte':
      return '#2e9e6b'
    case 'a-venir':
      return '#e08a1e'
    case 'paiement-ouvert':
      return '#2f7fd6'
    case 'terminee':
      return '#d64541'
    default:
      return '#8a8f98'
  }
}
