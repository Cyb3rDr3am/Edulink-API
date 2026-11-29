import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api/endpoints'
import type { Child, ChildRequest, UserEdulink, UserSex } from '../../api/types'
import { Card, EmptyState, ErrorBanner, Field, Modal, Spinner, useToast } from '../../components/ui'

const emptyChildForm = (): ChildRequest => ({ firstName: '', lastName: '', age: 6, sex: 'HOMME', idsResponsibles: [] })

export default function AdminChildrenPage() {
  const toast = useToast()
  const [children, setChildren] = useState<Child[] | null>(null)
  const [users, setUsers] = useState<UserEdulink[]>([])
  const [error, setError] = useState<string | null>(null)
  const [search, setSearch] = useState('')
  const [classFilter, setClassFilter] = useState('')
  const [busy, setBusy] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<Child | null>(null)
  const [form, setForm] = useState<ChildRequest>(emptyChildForm())
  const [confirmDelete, setConfirmDelete] = useState<Child | null>(null)
  const [linkUserId, setLinkUserId] = useState('')
  const [selectedChildren, setSelectedChildren] = useState<number[]>([])
  const [responsiblesOf, setResponsiblesOf] = useState<Record<number, UserEdulink[]>>({})

  const load = useCallback(async () => {
    setError(null)
    try {
      let kids: Child[]
      if (classFilter.trim()) kids = await api.children.byClassName(classFilter.trim())
      else if (search.trim()) kids = await api.children.search(search.trim())
      else kids = await api.children.all()
      setChildren(kids)
      setUsers(await api.users.all())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [search, classFilter])

  useEffect(() => {
    const t = setTimeout(load, 250)
    return () => clearTimeout(t)
  }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm(emptyChildForm())
    setModalOpen(true)
  }

  const openEdit = (c: Child) => {
    setEditing(c)
    setForm({ firstName: c.firstName, lastName: c.lastName, age: c.age, sex: c.sex, idsResponsibles: [] })
    setModalOpen(true)
  }

  const onSubmit = async () => {
    if (!form.firstName.trim() || !form.lastName.trim()) return toast('Prénom et nom obligatoires.', 'error')
    setBusy(true)
    try {
      if (editing) {
        await api.children.update(editing.id, form)
        toast('Enfant modifié ✏️', 'success')
      } else {
        await api.children.create(form)
        toast('Enfant créé 🧒', 'success')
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
      await api.children.remove(confirmDelete.id)
      toast('Enfant supprimé.', 'success')
      setConfirmDelete(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const toggleChild = (id: number) => setSelectedChildren((s) => (s.includes(id) ? s.filter((x) => x !== id) : [...s, id]))

  const linkAction = async (mode: 'add' | 'remove') => {
    const userId = Number(linkUserId)
    if (!userId || selectedChildren.length === 0) return toast('Choisissez un responsable et au moins un enfant.', 'error')
    setBusy(true)
    try {
      const req = { userId, childrenIds: selectedChildren }
      if (mode === 'add') await api.children.addExistantToResponsible(req)
      else await api.children.removeExistantFromResponsible(req)
      toast(mode === 'add' ? 'Enfants rattachés au responsable 🔗' : 'Enfants détachés du responsable 🔓', 'success')
      setSelectedChildren([])
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const showResponsibles = async (childId: number) => {
    try {
      const resp = await api.children.responsiblesOf(childId)
      setResponsiblesOf((m) => ({ ...m, [childId]: resp }))
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    }
  }

  return (
    <div>
      <h2 className="page-title">🧒 Gestion des enfants</h2>
      <p className="page-sub">élèves et responsables légaux</p>

      <div className="toolbar">
        <input type="text" placeholder="🔎 Rechercher un enfant…" value={search} onChange={(e) => setSearch(e.target.value)} />
        <input type="text" placeholder="🏫 Filtrer par classe (ex: CM2)" value={classFilter} onChange={(e) => setClassFilter(e.target.value)} />
        <button className="btn btn-primary" onClick={openCreate}>➕ Nouvel enfant</button>
      </div>

      <Card title="🔗 Rattacher / détacher des enfants à un responsable" emoji="👨‍👩‍👧">
        <div className="toolbar">
          <select value={linkUserId} onChange={(e) => setLinkUserId(e.target.value)} style={{ maxWidth: 320 }}>
            <option value="">— Choisir un utilisateur (responsable) —</option>
            {users.map((u) => (
              <option key={u.id} value={u.id}>#{u.id} {u.firstName} {u.lastName} ({u.username})</option>
            ))}
          </select>
          <button className="btn btn-green btn-sm" disabled={busy} onClick={() => linkAction('add')}>🔗 Rattacher la sélection</button>
          <button className="btn btn-danger btn-sm" disabled={busy} onClick={() => linkAction('remove')}>🔓 Détacher la sélection</button>
          {selectedChildren.length > 0 && <span className="small muted">{selectedChildren.length} enfant(s) sélectionné(s)</span>}
        </div>
      </Card>

      {error && <ErrorBanner message={error} />}
      {!children && !error && <Spinner />}
      {children && children.length === 0 && <EmptyState>Aucun enfant trouvé.</EmptyState>}

      {children && children.length > 0 && (
        <Card>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr><th></th><th>Id</th><th>Nom</th><th>Âge</th><th>Sexe</th><th>Responsables</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {children.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <input type="checkbox" checked={selectedChildren.includes(c.id)} onChange={() => toggleChild(c.id)} />
                    </td>
                    <td className="mono">#{c.id}</td>
                    <td><strong>{c.firstName} {c.lastName}</strong></td>
                    <td>{c.age} ans</td>
                    <td>{c.sex === 'FEMME' ? '👧 Fille' : '👦 Garçon'}</td>
                    <td className="small">
                      <button className="btn btn-ghost btn-sm" onClick={() => showResponsibles(c.id)}>👥 Voir</button>
                      {responsiblesOf[c.id] && (
                        <span> {responsiblesOf[c.id].map((u) => u.username).join(', ') || 'aucun'}</span>
                      )}
                    </td>
                    <td>
                      <button className="btn btn-yellow btn-sm" onClick={() => openEdit(c)}>✏️</button>{' '}
                      <button className="btn btn-danger btn-sm" onClick={() => setConfirmDelete(c)}>🗑️</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      )}

      <Modal open={modalOpen} title={editing ? `✏️ Modifier ${editing.firstName}` : '➕ Nouvel enfant'} onClose={() => setModalOpen(false)}>
        <div className="form-grid">
          <Field label="Prénom">
            <input type="text" value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} required />
          </Field>
          <Field label="Nom">
            <input type="text" value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} required />
          </Field>
          <Field label="🎂 Âge">
            <input type="number" min={0} max={25} value={form.age} onChange={(e) => setForm({ ...form, age: Number(e.target.value) })} />
          </Field>
          <Field label="🚻 Sexe">
            <select value={form.sex} onChange={(e) => setForm({ ...form, sex: e.target.value as UserSex })}>
              <option value="HOMME">Garçon</option>
              <option value="FEMME">Fille</option>
            </select>
          </Field>
        </div>
        {!editing && (
          <Field label="👥 Responsables (utilisateurs, sélectionner)">
            {users.map((u) => (
              <label key={u.id} className="check-row">
                <input
                  type="checkbox"
                  checked={(form.idsResponsibles ?? []).includes(u.id)}
                  onChange={() => setForm({ ...form, idsResponsibles: (form.idsResponsibles ?? []).includes(u.id) ? (form.idsResponsibles ?? []).filter((x) => x !== u.id) : [...(form.idsResponsibles ?? []), u.id] })}
                />
                #{u.id} {u.firstName} {u.lastName} ({u.username})
              </label>
            ))}
          </Field>
        )}
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setModalOpen(false)}>Annuler</button>
          <button className="btn btn-primary" disabled={busy} onClick={onSubmit}>{editing ? '💾 Enregistrer' : '✨ Créer'}</button>
        </div>
      </Modal>

      <Modal open={!!confirmDelete} title="🗑️ Supprimer l'enfant ?" onClose={() => setConfirmDelete(null)}>
        <p>Supprimer <strong>{confirmDelete?.firstName} {confirmDelete?.lastName}</strong> ?</p>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setConfirmDelete(null)}>Annuler</button>
          <button className="btn btn-danger" disabled={busy} onClick={onDelete}>Oui, supprimer</button>
        </div>
      </Modal>
    </div>
  )
}
