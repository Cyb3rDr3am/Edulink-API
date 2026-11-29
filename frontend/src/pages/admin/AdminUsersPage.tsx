import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api/endpoints'
import type { UserEdulink, UserRequest, UserRole, UserSex } from '../../api/types'
import { useAuth } from '../../auth/AuthContext'
import { Badge, Card, EmptyState, ErrorBanner, Field, Modal, Spinner, roleBadge, useToast } from '../../components/ui'

const ALL_ROLES: UserRole[] = ['ADMIN', 'PRESIDENT', 'ORGANISATEUR', 'PARENT', 'ENSEIGNANT', 'VISITEUR']

const emptyUserForm = (): UserRequest => ({
  username: '',
  firstName: '',
  lastName: '',
  roles: ['VISITEUR'],
  phoneNumber: '',
  mail: '',
  address: '',
  city: '',
  postcode: 0,
  sex: 'HOMME',
})

export default function AdminUsersPage() {
  const { isAdmin } = useAuth()
  const toast = useToast()
  const [users, setUsers] = useState<UserEdulink[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [search, setSearch] = useState('')
  const [busy, setBusy] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<UserEdulink | null>(null)
  const [form, setForm] = useState<UserRequest>(emptyUserForm())
  const [confirmDelete, setConfirmDelete] = useState<UserEdulink | null>(null)
  const [rolesUser, setRolesUser] = useState<UserEdulink | null>(null)
  const [selectedRoles, setSelectedRoles] = useState<UserRole[]>([])

  const load = useCallback(async () => {
    setError(null)
    try {
      setUsers(search.trim() ? await api.users.search(search.trim()) : await api.users.all())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [search])

  useEffect(() => {
    const t = setTimeout(load, 250)
    return () => clearTimeout(t)
  }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm(emptyUserForm())
    setModalOpen(true)
  }

  const openEdit = (u: UserEdulink) => {
    setEditing(u)
    setForm({
      username: u.username,
      firstName: u.firstName ?? '',
      lastName: u.lastName ?? '',
      roles: u.roles ?? [],
      phoneNumber: u.phoneNumber ?? '',
      mail: u.mail ?? '',
      address: u.address ?? '',
      city: u.city ?? '',
      postcode: u.postcode ?? 0,
      sex: (u.sex as UserSex) ?? 'HOMME',
    })
    setModalOpen(true)
  }

  const toggleRole = (r: UserRole) => setForm((f) => ({ ...f, roles: f.roles.includes(r) ? f.roles.filter((x) => x !== r) : [...f.roles, r] }))

  const onSubmit = async () => {
    if (!form.username.trim() || !form.mail.trim()) return toast('Identifiant et e-mail obligatoires.', 'error')
    setBusy(true)
    try {
      if (editing) {
        await api.users.update(editing.id, form)
        toast('Utilisateur modifié ✏️', 'success')
      } else {
        await api.users.create(form)
        toast('Utilisateur créé 👤 (mot de passe envoyé par e-mail)', 'success')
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
      await api.users.remove(confirmDelete.id)
      toast('Utilisateur supprimé.', 'success')
      setConfirmDelete(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const openRoles = (u: UserEdulink) => {
    setRolesUser(u)
    setSelectedRoles(u.roles ?? [])
  }

  const applyRoles = async (mode: 'set' | 'add' | 'remove') => {
    if (!rolesUser) return
    setBusy(true)
    try {
      if (mode === 'set') await api.users.setRoles(rolesUser.id, selectedRoles)
      else if (mode === 'add') await api.users.addRoles(rolesUser.id, selectedRoles)
      else await api.users.removeRoles(rolesUser.id, selectedRoles)
      toast('Rôles mis à jour 🎭', 'success')
      setRolesUser(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div>
      <h2 className="page-title">👥 Gestion des utilisateurs</h2>
      <p className="page-sub">comptes, rôles et accès</p>

      <div className="toolbar">
        <input type="text" placeholder="🔎 Rechercher (nom, prénom, mail…)" value={search} onChange={(e) => setSearch(e.target.value)} />
        {isAdmin && <button className="btn btn-primary" onClick={openCreate}>➕ Nouvel utilisateur</button>}
      </div>

      {error && <ErrorBanner message={error} />}
      {!users && !error && <Spinner />}
      {users && users.length === 0 && <EmptyState>Aucun utilisateur trouvé.</EmptyState>}

      {users && users.length > 0 && (
        <Card>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr><th>Id</th><th>Identifiant</th><th>Nom</th><th>E-mail</th><th>Téléphone</th><th>Rôles</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td className="mono">#{u.id}</td>
                    <td className="mono">{u.username}</td>
                    <td>{u.firstName} {u.lastName}</td>
                    <td className="small">{u.mail}</td>
                    <td className="small">{u.phoneNumber || '—'}</td>
                    <td><span className="tag-list">{u.roles?.map((r) => roleBadge(r))}</span></td>
                    <td>
                      {isAdmin && (
                        <>
                          <button className="btn btn-yellow btn-sm" onClick={() => openEdit(u)}>✏️</button>{' '}
                          <button className="btn btn-blue btn-sm" onClick={() => openRoles(u)}>🎭</button>{' '}
                          <button className="btn btn-ghost btn-sm" disabled={busy} onClick={async () => { setBusy(true); try { await api.users.resetRoles(u.id); toast('Rôles réinitialisés.', 'success'); await load() } catch (e) { toast(e instanceof Error ? e.message : 'Erreur', 'error') } finally { setBusy(false) } }}>↺</button>{' '}
                          <button className="btn btn-danger btn-sm" onClick={() => setConfirmDelete(u)}>🗑️</button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      )}

      <Modal open={modalOpen} title={editing ? `✏️ Modifier ${editing.username}` : '➕ Nouvel utilisateur'} onClose={() => setModalOpen(false)} wide>
        <div className="form-grid">
          <Field label="✏️ Identifiant (non modifiable après création)">
            <input type="text" value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} disabled={!!editing} required />
          </Field>
          <Field label="Prénom">
            <input type="text" value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} />
          </Field>
          <Field label="Nom">
            <input type="text" value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} />
          </Field>
          <Field label="📧 E-mail">
            <input type="email" value={form.mail} onChange={(e) => setForm({ ...form, mail: e.target.value })} required />
          </Field>
          <Field label="📞 Téléphone">
            <input type="text" value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} />
          </Field>
          <Field label="🚻 Sexe">
            <select value={form.sex} onChange={(e) => setForm({ ...form, sex: e.target.value as UserSex })}>
              <option value="HOMME">Homme</option>
              <option value="FEMME">Femme</option>
            </select>
          </Field>
          <Field label="🏠 Adresse">
            <input type="text" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
          </Field>
          <Field label="🏙️ Ville">
            <input type="text" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
          </Field>
          <Field label="📮 Code postal">
            <input type="number" value={form.postcode} onChange={(e) => setForm({ ...form, postcode: Number(e.target.value) })} />
          </Field>
        </div>
        <Field label="🎭 Rôles">
          {ALL_ROLES.map((r) => (
            <label key={r} className="check-row">
              <input type="checkbox" checked={form.roles.includes(r)} onChange={() => toggleRole(r)} />
              {roleBadge(r)}
            </label>
          ))}
        </Field>
        {!editing && <p className="small muted">Le mot de passe est généré et envoyé par e-mail au nouvel utilisateur.</p>}
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setModalOpen(false)}>Annuler</button>
          <button className="btn btn-primary" disabled={busy} onClick={onSubmit}>{editing ? '💾 Enregistrer' : '✨ Créer'}</button>
        </div>
      </Modal>

      <Modal open={!!rolesUser} title={`🎭 Rôles de ${rolesUser?.username}`} onClose={() => setRolesUser(null)}>
        {ALL_ROLES.map((r) => (
          <label key={r} className="check-row">
            <input
              type="checkbox"
              checked={selectedRoles.includes(r)}
              onChange={() => setSelectedRoles((s) => (s.includes(r) ? s.filter((x) => x !== r) : [...s, r]))}
            />
            {roleBadge(r)}
          </label>
        ))}
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setRolesUser(null)}>Fermer</button>
          <button className="btn btn-blue btn-sm" disabled={busy} onClick={() => applyRoles('add')}>➕ Ajouter</button>
          <button className="btn btn-yellow btn-sm" disabled={busy} onClick={() => applyRoles('set')}>🎯 Définir</button>
          <button className="btn btn-danger btn-sm" disabled={busy} onClick={() => applyRoles('remove')}>➖ Retirer</button>
        </div>
      </Modal>

      <Modal open={!!confirmDelete} title="🗑️ Supprimer l'utilisateur ?" onClose={() => setConfirmDelete(null)}>
        <p>Supprimer <strong>{confirmDelete?.username}</strong> ?</p>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setConfirmDelete(null)}>Annuler</button>
          <button className="btn btn-danger" disabled={busy} onClick={onDelete}>Oui, supprimer</button>
        </div>
      </Modal>
    </div>
  )
}
