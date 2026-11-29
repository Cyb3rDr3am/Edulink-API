import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api/endpoints'
import type { Commande, Evenement } from '../../api/types'
import { Badge, Card, EmptyState, ErrorBanner, Spinner, useToast } from '../../components/ui'
import { formatDateTime, formatPrice } from '../../components/format'

export default function AdminOrdersPage() {
  const [commandes, setCommandes] = useState<Commande[] | null>(null)
  const [events, setEvents] = useState<Evenement[]>([])
  const [selectedEvent, setSelectedEvent] = useState<number | ''>('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const toast = useToast()

  const load = useCallback(async () => {
    setError(null)
    try {
      const evts = await api.events.all()
      setEvents((evts ?? []).filter((e) => !e.isPreset))
      if (selectedEvent === '') {
        setCommandes(await api.commandes.all())
      } else {
        setCommandes(await api.commandes.byEvent(Number(selectedEvent)))
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [selectedEvent])

  useEffect(() => {
    load()
  }, [load])

  const act = async (fn: () => Promise<unknown>, successMsg: string) => {
    setBusy(true)
    try {
      await fn()
      toast(successMsg, 'success')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div>
      <h2 className="page-title">📦 Toutes les commandes</h2>
      <p className="page-sub">valider les paiements, les retraits, annuler</p>

      <div className="toolbar">
        <label className="small" style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          Filtrer par événement :
          <select value={selectedEvent} onChange={(e) => setSelectedEvent(e.target.value === '' ? '' : Number(e.target.value))}>
            <option value="">Toutes</option>
            {events.map((e) => (
              <option key={e.id} value={e.id}>{e.nom} (#{e.id})</option>
            ))}
          </select>
        </label>
      </div>

      {error && <ErrorBanner message={error} />}
      {!commandes && !error && <Spinner />}

      {commandes && commandes.length === 0 && <EmptyState>Aucune commande.</EmptyState>}

      {commandes?.map((c) => (
        <Card
          key={c.id}
          title={`Commande n°${c.id} — ${c.evenement?.nom ?? '?'}`}
          emoji="🧾"
          actions={
            <>
              <Badge color={c.paid ? '#2e9e6b' : '#d64541'}>{c.paid ? '💳 Payée' : '⏳ À payer'}</Badge>
              <Badge color={c.delivered ? '#2f7fd6' : '#e08a1e'}>{c.delivered ? '📦 Livrée' : '🏫 À retirer'}</Badge>
            </>
          }
        >
          <p className="event-meta">
            👤 {c.user ? `${c.user.firstName ?? ''} ${c.user.lastName ?? ''} (${c.user.username})` : '—'} · 🗓️ {formatDateTime(c.createdDate)}
          </p>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr><th>Produit</th><th>Prix</th><th>Qté</th><th>Sous-total</th></tr>
              </thead>
              <tbody>
                {c.commandeItems?.map((it) => (
                  <tr key={it.id}>
                    <td>{it.produit?.nom ?? `#${it.produit?.id}`}</td>
                    <td>{formatPrice(it.priceAtPurchase)}</td>
                    <td>{it.quantite}</td>
                    <td>{formatPrice((it.priceAtPurchase ?? 0) * it.quantite)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="card-footer">
            <span>
              {c.reductionValue > 0 && <span className="price-reduc">🎟️ -{formatPrice(c.reductionValue)} </span>}
              <strong>Total : {formatPrice(c.commandPrice)}</strong>
            </span>
            <span style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
              {!c.paid && (
                <button className="btn btn-green btn-sm" disabled={busy} onClick={() => act(() => api.commandes.payer(c.id, true), 'Commande marquée payée 💳')}>
                  💳 Marquer payée
                </button>
              )}
              {c.paid && (
                <button className="btn btn-ghost btn-sm" disabled={busy} onClick={() => act(() => api.commandes.payer(c.id, false), 'Paiement annulé')}>
                  ↩️ Annuler le paiement
                </button>
              )}
              {!c.delivered && (
                <button className="btn btn-blue btn-sm" disabled={busy} onClick={() => act(() => api.commandes.livrer(c.id, true), 'Commande marquée livrée 📦')}>
                  📦 Marquer livrée
                </button>
              )}
              <button className="btn btn-danger btn-sm" disabled={busy} onClick={() => act(() => api.commandes.annuler(c.id), 'Commande annulée 🚫')}>
                🚫 Annuler
              </button>
            </span>
          </div>
        </Card>
      ))}
    </div>
  )
}
