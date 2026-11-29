import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Evenement } from '../api/types'
import { ErrorBanner, Spinner } from '../components/ui'
import { venteStatus, venteStatusColor } from '../components/format'

const MOIS = ['janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août', 'septembre', 'octobre', 'novembre', 'décembre']
const JOURS = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim']

function startOfDay(d: Date) {
  return new Date(d.getFullYear(), d.getMonth(), d.getDate())
}

function addDays(d: Date, n: number) {
  const r = new Date(d)
  r.setDate(r.getDate() + n)
  return r
}

/** Construit les 42 cellules (6 semaines) du mois affiché, semaines commençant lundi. */
function buildCells(year: number, month: number): Date[] {
  const first = new Date(year, month, 1)
  // lundi = 1 … dimanche = 7
  const dow = ((first.getDay() + 6) % 7) + 1
  const gridStart = addDays(first, 1 - dow)
  return Array.from({ length: 42 }, (_, i) => addDays(gridStart, i))
}

/** Événements visibles un jour donné (un événement multi-jours apparaît sur chaque jour). */
function eventsOnDay(events: Evenement[], day: Date): Evenement[] {
  const d = startOfDay(day)
  return events.filter((e) => {
    const b = startOfDay(new Date(e.beginDate))
    const end = startOfDay(new Date(e.endDate))
    return b <= d && d <= end
  })
}

export default function CalendarPage() {
  const [events, setEvents] = useState<Evenement[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const today = new Date()
  const [cursor, setCursor] = useState(() => new Date(today.getFullYear(), today.getMonth(), 1))
  const navigate = useNavigate()

  const load = useCallback(async () => {
    setError(null)
    try {
      const data = await api.events.all()
      setEvents((data ?? []).filter((e) => !e.isPreset))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  const cells = useMemo(() => buildCells(cursor.getFullYear(), cursor.getMonth()), [cursor])
  const todayStart = startOfDay(today)

  const goMonth = (delta: number) => setCursor((c) => new Date(c.getFullYear(), c.getMonth() + delta, 1))

  return (
    <div>
      <h2 className="page-title">🗓️ Calendrier des événements</h2>
      <p className="page-sub">tous les événements de l'école sur un coup d'œil — cliquez sur une étiquette pour voir la fiche</p>

      <div className="cal-toolbar">
        <button className="btn btn-sm" onClick={() => goMonth(-1)}>◀ Mois précédent</button>
        <h3 className="cal-title">{MOIS[cursor.getMonth()]} {cursor.getFullYear()}</h3>
        <button className="btn btn-sm" onClick={() => goMonth(1)}>Mois suivant ▶</button>
        <button className="btn btn-yellow btn-sm" onClick={() => setCursor(new Date(today.getFullYear(), today.getMonth(), 1))}>📌 Aujourd'hui</button>
        <button className="btn btn-ghost btn-sm" onClick={() => navigate('/evenements')}>📋 Vue liste</button>
      </div>

      {error && <ErrorBanner message={error} />}
      {!events && !error && <Spinner />}

      {events && (
        <>
          <div className="cal-grid" role="grid" aria-label="Calendrier mensuel">
            {JOURS.map((j) => (
              <div key={j} className="cal-head">{j}</div>
            ))}
            {cells.map((day) => {
              const out = day.getMonth() !== cursor.getMonth()
              const isToday = day.getTime() === todayStart.getTime()
              const evs = eventsOnDay(events, day)
              return (
                <div key={day.toISOString()} className={`cal-cell${out ? ' cal-cell-out' : ''}${isToday ? ' cal-cell-today' : ''}`}>
                  <span className="cal-daynum">{day.getDate()}</span>
                  {evs.map((e) => {
                    const status = venteStatus(e.vente)
                    return (
                      <button
                        key={e.id}
                        className="cal-chip"
                        style={{ backgroundColor: venteStatusColor(status) }}
                        title={`${e.nom} — ${e.description ?? ''}`}
                        onClick={() => navigate(`/evenements/${e.id}`)}
                      >
                        🎉 {e.nom}
                      </button>
                    )
                  })}
                </div>
              )
            })}
          </div>

          <div className="cal-legend">
            <span><span className="cal-dot" style={{ backgroundColor: '#2e9e6b' }} /> Vente en cours</span>
            <span><span className="cal-dot" style={{ backgroundColor: '#e08a1e' }} /> Vente bientôt ouverte</span>
            <span><span className="cal-dot" style={{ backgroundColor: '#2f7fd6' }} /> Paiements ouverts</span>
            <span><span className="cal-dot" style={{ backgroundColor: '#d64541' }} /> Vente terminée</span>
            <span><span className="cal-dot" style={{ backgroundColor: '#8a8f98' }} /> Pas de vente</span>
          </div>
        </>
      )}
    </div>
  )
}
