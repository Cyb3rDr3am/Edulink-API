import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Evenement } from '../api/types'
import { Badge, Card, EmptyState, ErrorBanner, Spinner } from '../components/ui'
import { formatDate, venteStatus, venteStatusColor, venteStatusLabel, fromInputDateTime } from '../components/format'

export default function EventsPage() {
  const [events, setEvents] = useState<Evenement[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [search, setSearch] = useState('')
  const [beginDate, setBeginDate] = useState('')
  const [endDate, setEndDate] = useState('')

  const load = useCallback(async () => {
    setError(null)
    try {
      let data: Evenement[]
      if (beginDate && endDate) {
        const b = fromInputDateTime(beginDate)
        const e = fromInputDateTime(endDate)
        data = b && e ? await api.events.byDate(b, e) : await api.events.all()
      } else if (search.trim()) {
        data = await api.events.search(search.trim())
      } else {
        data = await api.events.all()
      }
      // on masque les presets dans la liste publique
      setEvents((data ?? []).filter((ev) => !ev.isPreset))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
      setEvents([])
    }
  }, [search, beginDate, endDate])

  useEffect(() => {
    const t = setTimeout(load, 250)
    return () => clearTimeout(t)
  }, [load])

  return (
    <div>
      <h2 className="page-title">📅 Les événements de l'école</h2>
      <p className="page-sub">kermesses, voyages scolaires, ventes de gâteaux… c'est ici ! 🍰</p>

      <div className="toolbar">
        <Link className="btn btn-blue btn-sm" to="/calendrier">🗓️ Voir le calendrier</Link>
      </div>

      <div className="toolbar">
        <input
          type="text"
          placeholder="🔎 Rechercher un événement…"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <label className="small muted" style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
          Du <input type="datetime-local" value={beginDate} onChange={(e) => setBeginDate(e.target.value)} />
        </label>
        <label className="small muted" style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
          au <input type="datetime-local" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
        </label>
        {(search || beginDate || endDate) && (
          <button
            className="btn btn-ghost btn-sm"
            onClick={() => {
              setSearch('')
              setBeginDate('')
              setEndDate('')
            }}
          >
            ✖ Réinitialiser
          </button>
        )}
      </div>

      {error && <ErrorBanner message={error} />}
      {!events && !error && <Spinner />}

      {events && events.length === 0 && <EmptyState>Aucun événement trouvé. Revenez bientôt !</EmptyState>}

      <div className="grid">
        {events?.map((ev) => {
          const status = venteStatus(ev.vente)
          return (
            <Card
              key={ev.id}
              title={ev.nom}
              emoji="🎉"
              actions={<Badge color={venteStatusColor(status)}>{venteStatusLabel(status)}</Badge>}
            >
              <p className="event-desc">{ev.description || 'Pas de description.'}</p>
              <p className="event-meta">🗓️ Du {formatDate(ev.beginDate)} au {formatDate(ev.endDate)}</p>
              {ev.vente && (
                <p className="event-meta">
                  🛍️ Vente : {formatDate(ev.vente.debutVente)} → {formatDate(ev.vente.finVente)} (paiement jusqu'au{' '}
                  {formatDate(ev.vente.finPaiement)})
                </p>
              )}
              {ev.classesConcerned?.length > 0 && (
                <p className="event-meta">🏫 Classes : {ev.classesConcerned.map((c) => c.className).join(', ')}</p>
              )}
              <div className="card-footer">
                <span className="tag-list">
                  {ev.creneaux?.slice(0, 3).map((c) => (
                    <Badge key={c.id} color="#8a8f98">📍 {c.lieu}</Badge>
                  ))}
                </span>
                <Link className="btn btn-primary btn-sm" to={`/evenements/${ev.id}`}>
                  Voir la fiche ➜
                </Link>
              </div>
            </Card>
          )
        })}
      </div>
    </div>
  )
}
