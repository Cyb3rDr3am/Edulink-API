import { useCallback, useEffect, useState } from 'react'
import { api } from '../api/endpoints'
import type { ReminderInfoUserEvenementResponse, UserEdulink, UserRequest, UserRole, UserSex } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { Card, ErrorBanner, Field, InfoBanner, Modal, Spinner, roleBadge, useToast } from '../components/ui'
import RouletteCard from '../components/RouletteCard'
import { formatDateTime } from '../components/format'

const ALL_ROLES: UserRole[] = ['ADMIN', 'PRESIDENT', 'ORGANISATEUR', 'PARENT', 'ENSEIGNANT', 'VISITEUR']

export default function ProfilePage() {
  const { user, refreshMe } = useAuth()
  const toast = useToast()
  const [me, setMe] = useState<UserEdulink | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [editOpen, setEditOpen] = useState(false)
  const [busy, setBusy] = useState(false)
  const [reminders, setReminders] = useState<ReminderInfoUserEvenementResponse | null>(null)

  const [form, setForm] = useState<UserRequest | null>(null)

  const load = useCallback(async () => {
    if (!user?.id) return
    setError(null)
    try {
      const [u, rem] = await Promise.all([
        api.users.me(),
        api.reminders(user.id).catch(() => null),
      ])
      setMe(u)
      setReminders(rem)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [user?.id])

  useEffect(() => {
    load()
  }, [load])

  const openEdit = () => {
    if (!me) return
    setForm({
      username: me.username,
      firstName: me.firstName ?? '',
      lastName: me.lastName ?? '',
      roles: me.roles ?? [],
      phoneNumber: me.phoneNumber ?? '',
      mail: me.mail ?? '',
      address: me.address ?? '',
      city: me.city ?? '',
      postcode: me.postcode ?? 0,
      sex: (me.sex as UserSex) ?? 'HOMME',
    })
    setEditOpen(true)
  }

  const onSave = async () => {
    if (!me || !form) return
    setBusy(true)
    try {
      await api.users.update(me.id, form)
      toast('Profil mis à jour ✏️', 'success')
      setEditOpen(false)
      await refreshMe()
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  if (error) return <ErrorBanner message={error} />
  if (!me) return <Spinner label="Chargement du profil…" />

  return (
    <div>
      <h2 className="page-title">👤 Mon profil</h2>
      <p className="page-sub">votre fiche d'inscription à l'école</p>

      <div className="grid">
        <Card title="Ma fiche" emoji="🪪" actions={<button className="btn btn-yellow btn-sm" onClick={openEdit}>✏️ Modifier</button>}>
          <dl className="kv">
            <dt>✏️ Identifiant</dt><dd className="mono">{me.username}</dd>
            <dt>🙂 Nom</dt><dd>{me.firstName} {me.lastName}</dd>
            <dt>🎭 Rôles</dt><dd><span className="tag-list">{me.roles?.map((r) => roleBadge(r))}</span></dd>
            <dt>📧 E-mail</dt><dd>{me.mail}</dd>
            <dt>📞 Téléphone</dt><dd>{me.phoneNumber || '—'}</dd>
            <dt>🏠 Adresse</dt><dd>{me.address || '—'} {me.postcode ? `${me.postcode}` : ''} {me.city || ''}</dd>
            <dt>🚻 Sexe</dt><dd>{me.sex === 'FEMME' ? 'Femme' : 'Homme'}</dd>
          </dl>
        </Card>

        <RouletteCard />

        <Card title="🔔 Mes rappels" emoji="⏰">
          {!reminders ? (
            <InfoBanner message="Aucun rappel disponible." />
          ) : (
            <>
              <p><strong>🆕 Nouveaux événements :</strong> {Object.keys(reminders.newEvents ?? {}).length ? Object.entries(reminders.newEvents).map(([id, nom]) => `#${id} ${nom}`).join(', ') : 'aucun'}</p>
              <p><strong>🛍️ Ventes bientôt terminées :</strong> {Object.keys(reminders.eventsSellsAlmostFinished ?? {}).length ? Object.entries(reminders.eventsSellsAlmostFinished).map(([id, nom]) => `#${id} ${nom}`).join(', ') : 'aucune'}</p>
              <p><strong>💳 Commandes à payer :</strong> {Object.keys(reminders.commandsEventsToPay ?? {}).length ? Object.entries(reminders.commandsEventsToPay).map(([id, nom]) => `#${id} ${nom}`).join(', ') : 'aucune'}</p>
              <p><strong>📍 Créneaux de retrait de vos commandes :</strong></p>
              {Object.keys(reminders.commandsCreneaux ?? {}).length === 0 && <p className="small muted">aucun</p>}
              <ul>
                {Object.values(reminders.commandsCreneaux ?? {}).map((c) => (
                  <li key={c.idCommande}>
                    Commande #{c.idCommande} — {c.nomEvenement} :{' '}
                    {(c.creneauAssociated ?? []).map((cr) => `${cr.lieu} (${formatDateTime(cr.beginDate)} → ${formatDateTime(cr.endDate)})`).join(' · ') || '—'}
                  </li>
                ))}
              </ul>
            </>
          )}
        </Card>
      </div>

      <Modal open={editOpen} title="✏️ Modifier mes informations" onClose={() => setEditOpen(false)} wide>
        {form && (
          <>
            <div className="form-grid">
              <Field label="Prénom">
                <input type="text" value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} />
              </Field>
              <Field label="Nom">
                <input type="text" value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} />
              </Field>
              <Field label="📧 E-mail">
                <input type="email" value={form.mail} onChange={(e) => setForm({ ...form, mail: e.target.value })} />
              </Field>
              <Field label="📞 Téléphone">
                <input type="text" value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} />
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
              <Field label="🚻 Sexe">
                <select value={form.sex} onChange={(e) => setForm({ ...form, sex: e.target.value as UserSex })}>
                  <option value="HOMME">Homme</option>
                  <option value="FEMME">Femme</option>
                </select>
              </Field>
            </div>
            <Field label="🎭 Rôles (modifiables uniquement par un administrateur)">
              <div className="tag-list">{form.roles.map((r) => roleBadge(r))}</div>
              <span className="field-hint">Vos rôles actuels sont affichés ; la modification se fait dans l'espace administration.</span>
            </Field>
            <div className="form-actions">
              <button className="btn btn-ghost" onClick={() => setEditOpen(false)}>Annuler</button>
              <button className="btn btn-primary" disabled={busy} onClick={onSave}>💾 Enregistrer</button>
            </div>
          </>
        )}
      </Modal>
    </div>
  )
}
