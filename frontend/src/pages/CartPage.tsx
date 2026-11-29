import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Evenement, PanierItem, PanierPriceResponse } from '../api/types'
import { Card, EmptyState, ErrorBanner, Spinner, useToast } from '../components/ui'
import RouletteCard from '../components/RouletteCard'
import { formatDate, formatPrice } from '../components/format'

interface Group {
  evenement: Evenement
  items: PanierItem[]
}

export default function CartPage() {
  const [items, setItems] = useState<PanierItem[] | null>(null)
  const [price, setPrice] = useState<PanierPriceResponse | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const toast = useToast()
  const navigate = useNavigate()

  const load = useCallback(async () => {
    setError(null)
    try {
      const [panier, prix] = await Promise.all([api.panier.get(), api.panier.price()])
      setItems(panier)
      setPrice(prix)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  const groups = useMemo<Group[]>(() => {
    if (!items) return []
    const map = new Map<number, Group>()
    for (const item of items) {
      const ev = item.evenement
      if (!map.has(ev.id)) map.set(ev.id, { evenement: ev, items: [] })
      map.get(ev.id)!.items.push(item)
    }
    return [...map.values()]
  }, [items])

  const updateQty = async (item: PanierItem, q: number) => {
    if (q < 1) return
    setBusy(true)
    try {
      await api.panier.update(item.produit.id, item.evenement.id, q)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const removeItem = async (item: PanierItem) => {
    setBusy(true)
    try {
      await api.panier.remove(item.produit.id, item.evenement.id)
      toast('Retiré du panier.', 'info')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const validateEvent = async (idEvenement: number) => {
    setBusy(true)
    try {
      await api.panier.validateEvent(idEvenement)
      toast('Commande créée 🎉', 'success')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const validateAll = async () => {
    setBusy(true)
    try {
      await api.panier.validate()
      toast('Toutes vos commandes ont été créées 🎉', 'success')
      navigate('/commandes')
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
      setBusy(false)
    }
  }

  return (
    <div>
      <h2 className="page-title">🛒 Mon panier</h2>
      <p className="page-sub">tout ce que vous avez mis de côté, par événement</p>

      {error && <ErrorBanner message={error} />}
      {!items && !error && <Spinner />}

      {items && items.length === 0 && (
        <Card>
          <EmptyState>
            Votre panier est vide. Rendez-vous sur un <Link to="/evenements">événement</Link> pour faire vos emplettes ! 🍪
          </EmptyState>
        </Card>
      )}

      <div className="grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(min(320px, 100%), 1fr))' }}>
        <RouletteCard />
      </div>

      {price && items && items.length > 0 && (
        <div className="price-box" style={{ marginBottom: 18 }}>
          Sous-total : {formatPrice(price.priceWithoutReduction)}
          {price.valueReduction > 0 && (
            <>
              {' '}<span className="price-reduc">— bon de réduction : -{formatPrice(price.valueReduction)}</span>
            </>
          )}
          <div className="price-total">Total du panier : {formatPrice(price.priceWithReduction)}</div>
        </div>
      )}

      {groups.map(({ evenement, items: groupItems }) => {
        const groupTotal = groupItems.reduce((s, i) => s + i.produit.prix * i.quantite, 0)
        return (
          <Card key={evenement.id} title={`🎉 ${evenement.nom}`} emoji="🧺">
            <p className="event-meta">
              🗓️ {formatDate(evenement.beginDate)} → {formatDate(evenement.endDate)} · 🛍️ vente jusqu'au{' '}
              {evenement.vente ? formatDate(evenement.vente.finVente) : '—'}
            </p>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Produit</th>
                    <th>Prix</th>
                    <th>Quantité</th>
                    <th>Sous-total</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {groupItems.map((item) => (
                    <tr key={item.id}>
                      <td>{item.produit.nom}</td>
                      <td>{formatPrice(item.produit.prix)}</td>
                      <td>
                        <span className="qty-control">
                          <button className="btn btn-sm" disabled={busy} onClick={() => updateQty(item, item.quantite - 1)}>➖</button>
                          <span className="qty-value">{item.quantite}</span>
                          <button className="btn btn-sm" disabled={busy} onClick={() => updateQty(item, item.quantite + 1)}>➕</button>
                        </span>
                      </td>
                      <td>{formatPrice(item.produit.prix * item.quantite)}</td>
                      <td>
                        <button className="btn btn-danger btn-sm" disabled={busy} onClick={() => removeItem(item)}>🗑️</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="card-footer">
              <strong>Total événement : {formatPrice(groupTotal)}</strong>
              <div style={{ display: 'flex', gap: 8 }}>
                <Link className="btn btn-ghost btn-sm" to={`/evenements/${evenement.id}`}>Voir l'événement</Link>
                <button className="btn btn-primary btn-sm" disabled={busy} onClick={() => validateEvent(evenement.id)}>
                  ✅ Valider ({formatPrice(groupTotal)})
                </button>
              </div>
            </div>
          </Card>
        )
      })}

      {items && items.length > 0 && (
        <div className="form-actions">
          <button className="btn btn-green" disabled={busy} onClick={validateAll}>
            🎉 Tout valider en commandes
          </button>
        </div>
      )}
    </div>
  )
}
