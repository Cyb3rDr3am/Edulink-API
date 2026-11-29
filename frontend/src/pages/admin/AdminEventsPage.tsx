import { useCallback, useEffect, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../../api/endpoints'
import type { Evenement, EvenementRequest, Produit, SchoolClass } from '../../api/types'
import { Badge, Card, EmptyState, ErrorBanner, Field, Modal, Spinner, useToast } from '../../components/ui'
import { formatDateTime, fromInputDateTime, toInputDateTime, venteStatus, venteStatusColor, venteStatusLabel } from '../../components/format'
import type { CreneauReservation } from '../../api/types'

interface CreneauForm {
  beginDate: string
  endDate: string
  lieu: string
}

interface EventFormState {
  nom: string
  description: string
  beginDate: string
  endDate: string
  venteSeule: boolean
  debutVente: string
  finVente: string
  finPaiement: string
  produitsIds: number[]
  creneaux: CreneauForm[]
  classesIds: number[]
}

const emptyEventForm: EventFormState = {
  nom: '',
  description: '',
  beginDate: '',
  endDate: '',
  venteSeule: false,
  debutVente: '',
  finVente: '',
  finPaiement: '',
  produitsIds: [],
  creneaux: [],
  classesIds: [],
}

export default function AdminEventsPage() {
  const [events, setEvents] = useState<Evenement[] | null>(null)
  const [presets, setPresets] = useState<Evenement[] | null>(null)
  const [classes, setClasses] = useState<SchoolClass[]>([])
  const [produits, setProduits] = useState<Produit[]>([])
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<Evenement | null>(null)
  const [form, setForm] = useState<EventFormState>(emptyEventForm)
  const [confirmDelete, setConfirmDelete] = useState<Evenement | null>(null)
  const [newPresetEventId, setNewPresetEventId] = useState('')
  const [newPresetName, setNewPresetName] = useState('')
  const [renameEventId, setRenameEventId] = useState('')
  const [renameNewName, setRenameNewName] = useState('')
  const toast = useToast()
  const [searchParams] = useSearchParams()

  const load = useCallback(async () => {
    setError(null)
    try {
      const [evts, pr, cl, prods] = await Promise.all([api.events.all(), api.presets.all(), api.school.classes(), api.produits.all()])
      setEvents((evts ?? []).filter((e) => !e.isPreset))
      setPresets(pr ?? [])
      setClasses(cl ?? [])
      setProduits(prods ?? [])
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  // ouverture directe en édition via ?edit=<id>
  useEffect(() => {
    const editId = searchParams.get('edit')
    if (editId && events) {
      const ev = events.find((e) => e.id === Number(editId))
      if (ev) void openEdit(ev)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [searchParams, events])

  const openCreate = () => {
    setEditing(null)
    setForm(emptyEventForm)
    setModalOpen(true)
  }

  const openEdit = async (ev: Evenement) => {
    setEditing(ev)
    // On recharge le détail complet : la liste peut contenir une vente sans produits
    // (proxy lazy), ce qui fausserait le pré-cochage des produits vendus.
    let full = ev
    try {
      full = await api.events.byId(ev.id)
    } catch {
      full = ev
    }
    setForm({
      nom: full.nom,
      description: full.description ?? '',
      beginDate: toInputDateTime(full.beginDate),
      endDate: toInputDateTime(full.endDate),
      venteSeule: full.vente?.venteSeule ?? false,
      debutVente: toInputDateTime(full.vente?.debutVente),
      finVente: toInputDateTime(full.vente?.finVente),
      finPaiement: toInputDateTime(full.vente?.finPaiement),
      produitsIds: full.vente?.produits?.map((p) => p.id) ?? [],
      creneaux: (full.creneaux ?? []).map((c) => ({ beginDate: toInputDateTime(c.beginDate), endDate: toInputDateTime(c.endDate), lieu: c.lieu })),
      classesIds: full.classesConcerned?.map((c) => c.id) ?? [],
    })
    setModalOpen(true)
  }

  const toggleInList = (list: number[], id: number) =>
    list.includes(id) ? list.filter((x) => x !== id) : [...list, id]

  const toRequest = (): EvenementRequest | null => {
    const beginDate = fromInputDateTime(form.beginDate)
    const endDate = fromInputDateTime(form.endDate)
    const debutVente = fromInputDateTime(form.debutVente)
    const finVente = fromInputDateTime(form.finVente)
    const finPaiement = fromInputDateTime(form.finPaiement)
    if (!form.nom.trim() || !beginDate || !endDate || !debutVente || !finVente || !finPaiement) {
      toast('Nom et toutes les dates sont obligatoires.', 'error')
      return null
    }
    // mêmes règles que validateEvenement côté API (évite un 400 opaque)
    if (new Date(beginDate) > new Date(endDate)) {
      toast("La date de début de l'événement doit être avant sa date de fin.", 'error')
      return null
    }
    if (new Date(debutVente) > new Date(finVente) || new Date(debutVente) > new Date(finPaiement) || new Date(finVente) > new Date(finPaiement)) {
      toast('Ordre des dates de vente invalide : début vente ≤ fin vente ≤ fin paiement.', 'error')
      return null
    }
    if (new Date(debutVente) < new Date(beginDate)) {
      toast("La vente ne peut pas commencer avant le début de l'événement.", 'error')
      return null
    }
    const creneaux: CreneauReservation[] = form.creneaux
      .filter((c) => c.lieu.trim() && c.beginDate && c.endDate)
      .map((c) => ({ beginDate: fromInputDateTime(c.beginDate)!, endDate: fromInputDateTime(c.endDate)!, lieu: c.lieu.trim() }))
    return {
      nom: form.nom.trim(),
      description: form.description.trim(),
      beginDate,
      endDate,
      vente: {
        produitsId: form.produitsIds,
        estVenteSeule: form.venteSeule,
        debutVente,
        finVente,
        finPaiement,
      },
      creneaux,
    }
  }

  const onSubmit = async () => {
    const req = toRequest()
    if (!req) return
    setBusy(true)
    try {
      if (editing) {
        await api.events.update(editing.id, req)
        toast('Événement modifié ✏️', 'success')
      } else {
        await api.events.create(req, form.classesIds)
        toast('Événement créé 🎉', 'success')
      }
      setModalOpen(false)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onDelete = async () => {
    if (!confirmDelete) return
    setBusy(true)
    try {
      await api.events.remove(confirmDelete.id)
      toast('Événement supprimé.', 'success')
      setConfirmDelete(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onCreatePreset = async () => {
    const idEvent = Number(newPresetEventId)
    if (!idEvent) return toast("Indiquez l'id de l'événement source.", 'error')
    setBusy(true)
    try {
      if (newPresetName.trim()) await api.presets.createFromEventWithName(idEvent, newPresetName.trim())
      else await api.presets.createFromEvent(idEvent)
      toast('Preset créé 🎟️', 'success')
      setNewPresetEventId('')
      setNewPresetName('')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onCreateFromPreset = async (idPreset: number) => {
    setBusy(true)
    try {
      const ev = await api.events.fromPreset(idPreset)
      toast(`Événement « ${ev.nom} » créé depuis le preset 🎉`, 'success')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onRenamePreset = async () => {
    const idEvent = Number(renameEventId)
    if (!idEvent || !renameNewName.trim()) return toast("Indiquez l'id de l'événement lié et le nouveau nom.", 'error')
    setBusy(true)
    try {
      await api.presets.rename(idEvent, renameNewName.trim())
      toast('Preset renommé ✏️', 'success')
      setRenameEventId('')
      setRenameNewName('')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onDeletePreset = async (id: number) => {
    setBusy(true)
    try {
      await api.presets.remove(id)
      toast('Preset supprimé.', 'success')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const eventById = useMemo(() => new Map((events ?? []).map((e) => [e.id, e])), [events])

  return (
    <div>
      <h2 className="page-title">📋 Gestion des événements</h2>
      <p className="page-sub">créer, modifier, supprimer les événements et leurs ventes</p>

      <div className="toolbar">
        <button className="btn btn-primary" onClick={openCreate}>➕ Nouvel événement</button>
      </div>

      {error && <ErrorBanner message={error} />}
      {!events && !error && <Spinner />}

      {events && events.length === 0 && <EmptyState>Aucun événement. Créez-en un !</EmptyState>}

      <div className="table-wrap">
        <table className="table">
          <thead>
            <tr>
              <th>Id</th>
              <th>Nom</th>
              <th>Dates</th>
              <th>Vente</th>
              <th>Classes</th>
              <th>Produits</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {events?.map((ev) => {
              const status = venteStatus(ev.vente)
              return (
                <tr key={ev.id}>
                  <td className="mono">#{ev.id}</td>
                  <td>
                    <strong>{ev.nom}</strong>
                    <br />
                    <span className="small muted">{ev.description}</span>
                  </td>
                  <td className="small">{formatDateTime(ev.beginDate)}<br />→ {formatDateTime(ev.endDate)}</td>
                  <td>
                    {ev.vente ? (
                      <>
                        <Badge color={venteStatusColor(status)}>{venteStatusLabel(status)}</Badge>{' '}
                        {ev.vente.venteSeule && <Badge color="#8e44ad">🍽️ à l'unité / enfant</Badge>}
                      </>
                    ) : (
                      <span className="muted small">—</span>
                    )}
                  </td>
                  <td className="small">{ev.classesConcerned?.map((c) => c.className).join(', ') || '—'}</td>
                  <td className="small">{ev.vente?.produits?.map((p) => p.nom).join(', ') || '—'}</td>
                  <td>
                    <button className="btn btn-yellow btn-sm" onClick={() => openEdit(ev)}>✏️</button>{' '}
                    <button className="btn btn-danger btn-sm" onClick={() => setConfirmDelete(ev)}>🗑️</button>
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>

      <h3 className="section-title">🎟️ Presets (modèles d'événements)</h3>
      <Card>
        <div className="toolbar">
          <input type="number" placeholder="id de l'événement source" value={newPresetEventId} onChange={(e) => setNewPresetEventId(e.target.value)} style={{ maxWidth: 220 }} />
          <input type="text" placeholder="nom du preset (optionnel)" value={newPresetName} onChange={(e) => setNewPresetName(e.target.value)} style={{ maxWidth: 260 }} />
          <button className="btn btn-blue btn-sm" disabled={busy} onClick={onCreatePreset}>💾 Créer le preset</button>
        </div>
        <div className="toolbar">
          <input type="number" placeholder="id événement lié au preset" value={renameEventId} onChange={(e) => setRenameEventId(e.target.value)} style={{ maxWidth: 220 }} />
          <input type="text" placeholder="nouveau nom du preset" value={renameNewName} onChange={(e) => setRenameNewName(e.target.value)} style={{ maxWidth: 260 }} />
          <button className="btn btn-yellow btn-sm" disabled={busy} onClick={onRenamePreset}>✏️ Renommer</button>
        </div>
        {!presets && <Spinner />}
        {presets && presets.length === 0 && <EmptyState>Aucun preset enregistré.</EmptyState>}
        {presets && presets.length > 0 && (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr><th>Id</th><th>Nom du preset</th><th>Modèle</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {presets.map((p) => (
                  <tr key={p.id}>
                    <td className="mono">#{p.id}</td>
                    <td>{p.namePreset || '—'}</td>
                    <td className="small">{p.nom} ({p.vente?.produits?.length ?? 0} produits)</td>
                    <td>
                      <button className="btn btn-green btn-sm" disabled={busy} onClick={() => onCreateFromPreset(p.id)}>➕ Créer un événement</button>{' '}
                      <button className="btn btn-danger btn-sm" disabled={busy} onClick={() => onDeletePreset(p.id)}>🗑️</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <p className="small muted">Astuce : pour renommer un preset, utilisez l'id d'un événement créé depuis ce preset.</p>
      </Card>

      {/* ---------- Modale création / édition ---------- */}
      <Modal open={modalOpen} title={editing ? `✏️ Modifier « ${editing.nom} »` : '➕ Nouvel événement'} onClose={() => setModalOpen(false)} wide>
        <div className="form-grid">
          <Field label="Nom de l'événement">
            <input type="text" value={form.nom} onChange={(e) => setForm({ ...form, nom: e.target.value })} required />
          </Field>
          <Field label="🗓️ Début">
            <input type="datetime-local" value={form.beginDate} onChange={(e) => setForm({ ...form, beginDate: e.target.value })} required />
          </Field>
          <Field label="🏁 Fin">
            <input type="datetime-local" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} required />
          </Field>
        </div>
        <Field label="Description">
          <textarea value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        </Field>

        <h3 className="section-title">🛍️ Vente associée</h3>
        <div className="form-grid">
          <Field label="🕒 Début de la vente">
            <input type="datetime-local" value={form.debutVente} onChange={(e) => setForm({ ...form, debutVente: e.target.value })} required />
          </Field>
          <Field label="🔚 Fin de la vente">
            <input type="datetime-local" value={form.finVente} onChange={(e) => setForm({ ...form, finVente: e.target.value })} required />
          </Field>
          <Field label="💳 Fin des paiements">
            <input type="datetime-local" value={form.finPaiement} onChange={(e) => setForm({ ...form, finPaiement: e.target.value })} required />
          </Field>
          <Field
            label="🍽️ Vente à l'unité (venteSeule)"
            hint="Si coché : chaque parent ne peut commander au total (pour cet événement) qu'autant d'articles que d'enfants dont il est responsable — règle appliquée par l'API (PanierServiceImpl). Ex : photo de classe, un exemplaire par enfant."
          >
            <label className="check-row">
              <input type="checkbox" checked={form.venteSeule} onChange={(e) => setForm({ ...form, venteSeule: e.target.checked })} />
              Vente à l'unité — maximum 1 article par enfant du responsable
            </label>
          </Field>
        </div>
        <Field label="🏷️ Produits vendus">
          {produits.length === 0 && <span className="small muted">Aucun produit — créez-en dans la rubrique Produits.</span>}
          {produits.map((p) => (
            <label key={p.id} className="check-row">
              <input
                type="checkbox"
                checked={form.produitsIds.includes(p.id)}
                onChange={() => setForm({ ...form, produitsIds: toggleInList(form.produitsIds, p.id) })}
              />
              {p.nom} — {p.prix.toFixed(2)} €
            </label>
          ))}
        </Field>

        <Field label="🏫 Classes concernées">
          {classes.map((c) => (
            <label key={c.id} className="check-row">
              <input
                type="checkbox"
                checked={form.classesIds.includes(c.id)}
                onChange={() => setForm({ ...form, classesIds: toggleInList(form.classesIds, c.id) })}
              />
              {c.className}
            </label>
          ))}
        </Field>

        <Field label="📍 Créneaux de retrait">
          <div className="creneau-list">
            {form.creneaux.map((c, i) => (
              <div className="creneau-row" key={i}>
                <input type="datetime-local" value={c.beginDate} onChange={(e) => { const arr = [...form.creneaux]; arr[i] = { ...c, beginDate: e.target.value }; setForm({ ...form, creneaux: arr }) }} />
                <input type="datetime-local" value={c.endDate} onChange={(e) => { const arr = [...form.creneaux]; arr[i] = { ...c, endDate: e.target.value }; setForm({ ...form, creneaux: arr }) }} />
                <input type="text" placeholder="Lieu (ex: Hall de l'école)" value={c.lieu} onChange={(e) => { const arr = [...form.creneaux]; arr[i] = { ...c, lieu: e.target.value }; setForm({ ...form, creneaux: arr }) }} />
                <button className="btn btn-danger btn-sm" onClick={() => setForm({ ...form, creneaux: form.creneaux.filter((_, j) => j !== i) })}>🗑️</button>
              </div>
            ))}
          </div>
          <button className="btn btn-blue btn-sm" onClick={() => setForm({ ...form, creneaux: [...form.creneaux, { beginDate: '', endDate: '', lieu: '' }] })}>➕ Ajouter un créneau</button>
        </Field>

        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setModalOpen(false)}>Annuler</button>
          <button className="btn btn-primary" disabled={busy} onClick={onSubmit}>{editing ? '💾 Enregistrer' : '✨ Créer l’événement'}</button>
        </div>
      </Modal>

      <Modal open={!!confirmDelete} title="🗑️ Supprimer l'événement ?" onClose={() => setConfirmDelete(null)}>
        <p>
          Supprimer <strong>{confirmDelete?.nom}</strong> (id {confirmDelete?.id}) ? Action définitive.
        </p>
        <p className="small muted">Événement source du preset : {confirmDelete && eventById.get(confirmDelete.id)?.nom}</p>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setConfirmDelete(null)}>Annuler</button>
          <button className="btn btn-danger" disabled={busy} onClick={onDelete}>Oui, supprimer</button>
        </div>
      </Modal>
    </div>
  )
}
