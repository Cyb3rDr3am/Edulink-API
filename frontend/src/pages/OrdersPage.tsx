import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Commande } from '../api/types'
import { Badge, Card, EmptyState, ErrorBanner, Spinner } from '../components/ui'
import RouletteCard from '../components/RouletteCard'
import { formatDateTime, formatPrice } from '../components/format'

export default function OrdersPage() {
  const [commandes, setCommandes] = useState<Commande[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  const load = useCallback(async () => {
    setError(null)
    try {
      setCommandes(await api.commandes.mine())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  return (
    <div>
      <h2 className="page-title">📦 Mes commandes</h2>
      <p className="page-sub">suivi de vos achats et de vos retraits</p>

      <div className="grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(min(320px, 100%), 1fr))' }}>
        <RouletteCard />
      </div>

      {error && <ErrorBanner message={error} />}
      {!commandes && !error && <Spinner />}

      {commandes && commandes.length === 0 && (
        <Card>
          <EmptyState>
            Aucune commande pour l'instant. Validez votre <Link to="/panier">panier</Link> ! 🛒
          </EmptyState>
        </Card>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
        {commandes?.map((c) => (
          <Card
            key={c.id}
            title={`Commande n°${c.id} — ${c.evenement?.nom ?? 'Événement supprimé'}`}
            emoji="🧾"
            actions={
              <>
                <Badge color={c.paid ? '#2e9e6b' : '#d64541'}>{c.paid ? '💳 Payée' : '⏳ À payer'}</Badge>
                <Badge color={c.delivered ? '#2f7fd6' : '#e08a1e'}>{c.delivered ? '📦 Livrée' : '🏫 À retirer'}</Badge>
              </>
            }
          >
            <p className="event-meta">🗓️ passée le {formatDateTime(c.createdDate)}</p>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Produit</th>
                    <th>Prix à l'achat</th>
                    <th>Qté</th>
                    <th>Sous-total</th>
                  </tr>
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
              <span className="small muted">
                {c.reductionValue > 0 && <>🎟️ Réduction appliquée : -{formatPrice(c.reductionValue)} — </>}
                <strong>Total : {formatPrice(c.commandPrice)}</strong>
              </span>
              {c.evenement?.id && (
                <Link className="btn btn-ghost btn-sm" to={`/evenements/${c.evenement.id}`}>Voir l'événement</Link>
              )}
            </div>
            {!c.delivered && c.evenement?.creneaux?.length > 0 && (
              <p className="small">
                📍 Retrait : {c.evenement.creneaux.map((cr) => `${cr.lieu} (${formatDateTime(cr.beginDate)} → ${formatDateTime(cr.endDate)})`).join(' · ')}
              </p>
            )}
          </Card>
        ))}
      </div>
    </div>
  )
}
