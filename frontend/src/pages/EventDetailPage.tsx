import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Evenement, PanierItem, PanierPriceResponse, Produit } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { Badge, Card, EmptyState, ErrorBanner, Modal, Spinner, useToast } from '../components/ui'
import { formatDate, formatDateTime, formatPrice, venteStatus, venteStatusColor, venteStatusLabel } from '../components/format'

export default function EventDetailPage() {
  const { id } = useParams<{ id: string }>()
  const eventId = Number(id)
  const navigate = useNavigate()
  const toast = useToast()
  const { isGestionnaire } = useAuth()

  const [event, setEvent] = useState<Evenement | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [panier, setPanier] = useState<PanierItem[] | null>(null)
  const [price, setPrice] = useState<PanierPriceResponse | null>(null)
  const [qty, setQty] = useState<Record<number, number>>({})
  const [busy, setBusy] = useState(false)
  const [imgError, setImgError] = useState<Record<number, boolean>>({})
  const [confirmDelete, setConfirmDelete] = useState(false)

  const load = useCallback(async () => {
    setError(null)
    try {
      const ev = await api.events.byId(eventId)
      setEvent(ev)
      const [items, prices] = await Promise.all([api.panier.byEvent(eventId), api.panier.priceEvent(eventId)])
      setPanier(items)
      setPrice(prices)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [eventId])

  useEffect(() => {
    load()
  }, [load])

  const status = venteStatus(event?.vente)
  const venteOuverte = status === 'ouverte'

  const onAdd = async (produit: Produit) => {
    setBusy(true)
    try {
      await api.panier.add(produit.id, eventId, qty[produit.id] || 1)
      toast(`${produit.nom} ajouté au panier 🛒`, 'success')
      setQty((q) => ({ ...q, [produit.id]: 1 }))
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Ajout impossible', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onUpdateQty = async (item: PanierItem, newQty: number) => {
    if (newQty < 1) return
    setBusy(true)
    try {
      await api.panier.update(item.produit.id, eventId, newQty)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onRemove = async (item: PanierItem) => {
    setBusy(true)
    try {
      await api.panier.remove(item.produit.id, eventId)
      toast('Produit retiré du panier.', 'info')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onValidate = async () => {
    setBusy(true)
    try {
      await api.panier.validateEvent(eventId)
      toast('Commande créée avec succès 🎉', 'success')
      navigate('/commandes')
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Validation impossible', 'error')
      setBusy(false)
    }
  }

  const onDelete = async () => {
    try {
      await api.events.remove(eventId)
      toast('Événement supprimé.', 'success')
      navigate('/evenements')
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    }
  }

  if (error) return <ErrorBanner message={error} />
  if (!event) return <Spinner label="Chargement de la fiche événement…" />

  return (
    <div>
      <p>
        <Link to="/evenements">← Retour aux événements</Link>
      </p>

      <h2 className="page-title">
        🎉 {event.nom}{' '}
        <Badge color={venteStatusColor(status)}>{venteStatusLabel(status)}</Badge>
      </h2>
      <p className="page-sub">{event.description || 'Pas de description.'}</p>

      <div className="grid">
        <Card title="Informations" emoji="📋">
          <dl className="kv">
            <dt>🗓️ Début</dt>
            <dd>{formatDateTime(event.beginDate)}</dd>
            <dt>🏁 Fin</dt>
            <dd>{formatDateTime(event.endDate)}</dd>
            <dt>🏫 Classes concernées</dt>
            <dd>{event.classesConcerned?.length ? event.classesConcerned.map((c) => c.className).join(', ') : '—'}</dd>
            {event.vente && (
              <>
                <dt>🛍️ Vente</dt>
                <dd>
                  du {formatDateTime(event.vente.debutVente)} au {formatDateTime(event.vente.finVente)}
                  <br />
                  💳 paiement jusqu'au {formatDateTime(event.vente.finPaiement)}
                </dd>
              </>
            )}
          </dl>
          {isGestionnaire && (
            <div className="card-footer">
              <Link className="btn btn-yellow btn-sm" to={`/admin/evenements?edit=${event.id}`}>✏️ Modifier</Link>
              <button className="btn btn-danger btn-sm" onClick={() => setConfirmDelete(true)}>🗑️ Supprimer</button>
            </div>
          )}
        </Card>

        <Card title="Créneaux de retrait" emoji="📍">
          {event.creneaux?.length ? (
            <ul style={{ margin: 0, paddingLeft: 18 }}>
              {event.creneaux.map((c) => (
                <li key={c.id}>
                  <strong>{c.lieu}</strong> — du {formatDateTime(c.beginDate)} au {formatDateTime(c.endDate)}
                </li>
              ))}
            </ul>
          ) : (
            <EmptyState>Aucun créneau de retrait prévu.</EmptyState>
          )}
        </Card>
      </div>

      <h3 className="section-title">🛍️ La boutique de l'événement</h3>
      {!event.vente || !event.vente.produits?.length ? (
        <EmptyState>Aucun produit en vente pour cet événement.</EmptyState>
      ) : (
        <div className="grid">
          {event.vente.produits.map((p) => (
            <Card key={p.id} title={p.nom} emoji="🍎">
              {!imgError[p.id] && (
                <img
                  className="product-img"
                  src={api.produits.imageUrl(p.id)}
                  alt={p.nom}
                  onError={() => setImgError((m) => ({ ...m, [p.id]: true }))}
                />
              )}
              <p className="small">{p.description || ''}</p>
              <p className="product-price">{formatPrice(p.prix)}</p>
              <div className="card-footer">
                <span className="qty-control">
                  <button className="btn btn-sm" disabled={busy} onClick={() => setQty((q) => ({ ...q, [p.id]: Math.max(1, (q[p.id] || 1) - 1) }))}>➖</button>
                  <span className="qty-value">{qty[p.id] || 1}</span>
                  <button className="btn btn-sm" disabled={busy} onClick={() => setQty((q) => ({ ...q, [p.id]: (q[p.id] || 1) + 1 }))}>➕</button>
                </span>
                <button className="btn btn-green btn-sm" disabled={busy || !venteOuverte} onClick={() => onAdd(p)}>
                  🛒 Ajouter
                </button>
              </div>
              {!venteOuverte && <p className="small muted">La vente n'est pas ouverte pour le moment.</p>}
            </Card>
          ))}
        </div>
      )}

      <h3 className="section-title">🧺 Mon panier pour cet événement</h3>
      <Card>
        {!panier || panier.length === 0 ? (
          <EmptyState>Votre panier est vide pour cet événement.</EmptyState>
        ) : (
          <>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Produit</th>
                    <th>Prix</th>
                    <th>Quantité</th>
                    <th>Sous-total</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {panier.map((item) => (
                    <tr key={item.id}>
                      <td>{item.produit.nom}</td>
                      <td>{formatPrice(item.produit.prix)}</td>
                      <td>
                        <span className="qty-control">
                          <button className="btn btn-sm" disabled={busy} onClick={() => onUpdateQty(item, item.quantite - 1)}>➖</button>
                          <span className="qty-value">{item.quantite}</span>
                          <button className="btn btn-sm" disabled={busy} onClick={() => onUpdateQty(item, item.quantite + 1)}>➕</button>
                        </span>
                      </td>
                      <td>{formatPrice(item.produit.prix * item.quantite)}</td>
                      <td>
                        <button className="btn btn-danger btn-sm" disabled={busy} onClick={() => onRemove(item)}>🗑️</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {price && (
              <div className="price-box" style={{ marginTop: 14 }}>
                Sous-total : {formatPrice(price.priceWithoutReduction)}
                {price.valueReduction > 0 && (
                  <>
                    {' '}<span className="price-reduc">— bon de réduction : -{formatPrice(price.valueReduction)}</span>
                  </>
                )}
                <div className="price-total">Total : {formatPrice(price.priceWithReduction)}</div>
              </div>
            )}
            <div className="form-actions">
              <button className="btn btn-primary" disabled={busy || panier.length === 0} onClick={onValidate}>
                ✅ Valider ce panier → commande
              </button>
            </div>
          </>
        )}
      </Card>

      <Modal open={confirmDelete} title="🗑️ Supprimer l'événement ?" onClose={() => setConfirmDelete(false)}>
        <p>Supprimer <strong>{event.nom}</strong> ? Cette action est définitive (ventes, créneaux et commandes associées).</p>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setConfirmDelete(false)}>Annuler</button>
          <button className="btn btn-danger" onClick={onDelete}>Oui, supprimer</button>
        </div>
      </Modal>
    </div>
  )
}
