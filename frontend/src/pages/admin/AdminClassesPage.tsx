import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api/endpoints'
import type { Child, ChildRequest, ClassLevel, SchoolClass, SchoolClassRequest, UserEdulink, UserSex } from '../../api/types'
import { Card, EmptyState, ErrorBanner, Field, Modal, Spinner, useToast } from '../../components/ui'

// Un fixture du backend insère un niveau nommé "ClassLevel{id=..., levelName='...'}" (toString) :
// on l'ignore côté affichage tant que le backend n'est pas corrigé.
const isMalformedLevelName = (name: string | null | undefined) => !!name && /ClassLevel\{/.test(name)

export default function AdminClassesPage() {
  const toast = useToast()
  const [classes, setClasses] = useState<SchoolClass[] | null>(null)
  const [levels, setLevels] = useState<ClassLevel[]>([])
  const [teachers, setTeachers] = useState<UserEdulink[]>([])
  const [children, setChildren] = useState<Child[]>([])
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  // filtre multi-niveaux sur la liste des classes
  const [selectedLevels, setSelectedLevels] = useState<string[]>([])

  // niveaux
  const [newLevelName, setNewLevelName] = useState('')
  const [editLevel, setEditLevel] = useState<ClassLevel | null>(null)
  const [editLevelName, setEditLevelName] = useState('')
  const [confirmDeleteLevel, setConfirmDeleteLevel] = useState<ClassLevel | null>(null)

  // classes
  const [classModalOpen, setClassModalOpen] = useState(false)
  const [editingClass, setEditingClass] = useState<SchoolClass | null>(null)
  const [classForm, setClassForm] = useState<SchoolClassRequest>({ schoolClassName: '', classLevelName: '', idTeacher: null, listExistantStudents: [], listNewStudents: [] })
  const [newStudent, setNewStudent] = useState<ChildRequest>({ firstName: '', lastName: '', age: 6, sex: 'HOMME' })
  const [confirmDeleteClass, setConfirmDeleteClass] = useState<SchoolClass | null>(null)

  const load = useCallback(async () => {
    setError(null)
    try {
      const [lv, te, ch] = await Promise.all([
        api.school.levels(),
        api.users.teachers().catch(() => [] as UserEdulink[]),
        api.children.all().catch(() => [] as Child[]),
      ])
      const cleanLevels = (lv ?? []).filter((l) => !isMalformedLevelName(l.levelName))
      setLevels(cleanLevels)
      setTeachers(te)
      setChildren(ch)
      let cl: SchoolClass[]
      if (selectedLevels.length === 0) {
        cl = await api.school.classes()
      } else {
        // union des classes de chaque niveau sélectionné
        const perLevel = await Promise.all(
          selectedLevels.map((name) => api.school.classesByLevelName(name).catch(() => [] as SchoolClass[])),
        )
        const map = new Map<number, SchoolClass>()
        for (const list of perLevel) for (const c of list) map.set(c.id, c)
        cl = [...map.values()]
      }
      setClasses(cl)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [selectedLevels])

  useEffect(() => {
    load()
  }, [load])

  const toggleLevelFilter = (name: string) =>
    setSelectedLevels((s) => (s.includes(name) ? s.filter((x) => x !== name) : [...s, name]))

  /* ----- niveaux ----- */
  const onCreateLevel = async () => {
    if (!newLevelName.trim()) return toast('Nom du niveau obligatoire.', 'error')
    setBusy(true)
    try {
      await api.school.createLevel(newLevelName.trim())
      toast('Niveau créé 🏫', 'success')
      setNewLevelName('')
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onUpdateLevel = async () => {
    if (!editLevel || !editLevelName.trim()) return
    setBusy(true)
    try {
      await api.school.updateLevel(editLevel.id, editLevelName.trim())
      toast('Niveau renommé ✏️', 'success')
      setEditLevel(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onDeleteLevel = async () => {
    if (!confirmDeleteLevel) return
    setBusy(true)
    try {
      await api.school.removeLevel(confirmDeleteLevel.id)
      toast('Niveau supprimé.', 'success')
      setConfirmDeleteLevel(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  /* ----- classes ----- */
  const openCreateClass = () => {
    setEditingClass(null)
    setClassForm({ schoolClassName: '', classLevelName: '', idTeacher: null, listExistantStudents: [], listNewStudents: [] })
    setClassModalOpen(true)
  }

  const openEditClass = async (c: SchoolClass) => {
    setEditingClass(c)
    // classLevel n'est pas sérialisé dans le JSON de la classe : on retrouve le niveau
    // en scannant les classes de chaque niveau, et on pré-sélectionne les élèves de la classe.
    let currentLevel = ''
    for (const l of levels) {
      try {
        const cs = await api.school.classesByLevelName(l.levelName)
        if (cs.some((x) => x.id === c.id)) {
          currentLevel = l.levelName
          break
        }
      } catch {
        // niveau sans classe
      }
    }
    let currentStudents: number[] = []
    try {
      const kids = await api.children.byClassName(c.className)
      currentStudents = kids.map((k) => k.id)
    } catch {
      // pas d'élèves
    }
    setClassForm({
      schoolClassName: c.className,
      classLevelName: currentLevel,
      idTeacher: c.teacher?.id ?? null,
      listExistantStudents: currentStudents,
      listNewStudents: [],
    })
    setClassModalOpen(true)
  }

  const toggleStudent = (id: number) =>
    setClassForm({
      ...classForm,
      listExistantStudents: (classForm.listExistantStudents ?? []).includes(id)
        ? (classForm.listExistantStudents ?? []).filter((x) => x !== id)
        : [...(classForm.listExistantStudents ?? []), id],
    })

  const onSubmitClass = async () => {
    if (!classForm.schoolClassName.trim()) return toast('Nom de la classe obligatoire.', 'error')
    if (!classForm.classLevelName.trim()) return toast('Niveau obligatoire (sélectionnez-en un ou créez-en un).', 'error')
    setBusy(true)
    try {
      if (editingClass) {
        await api.school.updateClass(editingClass.id, classForm)
        toast('Classe modifiée ✏️ (élèves réassignés)', 'success')
      } else {
        await api.school.createClass(classForm)
        toast('Classe créée 🏫', 'success')
      }
      setClassModalOpen(false)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onDeleteClass = async () => {
    if (!confirmDeleteClass) return
    setBusy(true)
    try {
      await api.school.removeClass(confirmDeleteClass.id)
      toast('Classe supprimée.', 'success')
      setConfirmDeleteClass(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const levelSelectValue = levels.some((l) => l.levelName === classForm.classLevelName) ? classForm.classLevelName : classForm.classLevelName ? '__new__' : ''

  return (
    <div>
      <h2 className="page-title">🏫 Classes & niveaux</h2>
      <p className="page-sub">organisation de l'école</p>

      {error && <ErrorBanner message={error} />}
      {!classes && !error && <Spinner />}

      <div className="grid">
        <Card
          title="Niveaux (CP, CE1, CM2…)"
          emoji="🎚️"
          actions={
            <div className="toolbar" style={{ marginBottom: 0 }}>
              <input type="text" placeholder="Nouveau niveau (ex: CM2)" value={newLevelName} onChange={(e) => setNewLevelName(e.target.value)} style={{ maxWidth: 200 }} />
              <button className="btn btn-primary btn-sm" disabled={busy} onClick={onCreateLevel}>➕</button>
            </div>
          }
        >
          {!levels.length && <EmptyState>Aucun niveau.</EmptyState>}
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Id</th><th>Nom</th><th>Actions</th></tr></thead>
              <tbody>
                {levels.map((l) => (
                  <tr key={l.id}>
                    <td className="mono">#{l.id}</td>
                    <td><strong>{l.levelName}</strong></td>
                    <td>
                      <button className="btn btn-yellow btn-sm" onClick={() => { setEditLevel(l); setEditLevelName(l.levelName) }}>✏️</button>{' '}
                      <button className="btn btn-danger btn-sm" onClick={() => setConfirmDeleteLevel(l)}>🗑️</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>

        <Card
          title="Classes"
          emoji="🏫"
          actions={<button className="btn btn-primary btn-sm" onClick={openCreateClass}>➕ Nouvelle classe</button>}
        >
          <Field label="🔎 Filtrer par niveau">
            <div className="tag-list" style={{ marginBottom: 10 }}>
              {levels.map((l) => (
                <label key={l.id} className="check-row" style={{ border: '2px solid var(--ink)', borderRadius: 999, padding: '2px 10px', background: selectedLevels.includes(l.levelName) ? '#fff3c4' : '#fff' }}>
                  <input type="checkbox" checked={selectedLevels.includes(l.levelName)} onChange={() => toggleLevelFilter(l.levelName)} />
                  {l.levelName}
                </label>
              ))}
              {selectedLevels.length > 0 && (
                <button className="btn btn-ghost btn-sm" onClick={() => setSelectedLevels([])}>✖ Tout afficher</button>
              )}
            </div>
            {selectedLevels.length > 0 && <span className="small muted">Niveaux sélectionnés : {selectedLevels.join(', ')}</span>}
          </Field>

          {!classes && <Spinner />}
          {classes && classes.length === 0 && <EmptyState>Aucune classe pour ce filtre.</EmptyState>}
          {classes && classes.length > 0 && (
            <div className="table-wrap">
              <table className="table">
                <thead><tr><th>Id</th><th>Classe</th><th>Enseignant</th><th>Actions</th></tr></thead>
                <tbody>
                  {classes.map((c) => (
                    <tr key={c.id}>
                      <td className="mono">#{c.id}</td>
                      <td><strong>{c.className}</strong></td>
                      <td className="small">{c.teacher ? `${c.teacher.firstName} ${c.teacher.lastName}` : '—'}</td>
                      <td>
                        <button className="btn btn-yellow btn-sm" onClick={() => void openEditClass(c)}>✏️</button>{' '}
                        <button className="btn btn-danger btn-sm" onClick={() => setConfirmDeleteClass(c)}>🗑️</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      </div>

      {/* modale niveau */}
      <Modal open={!!editLevel} title="✏️ Renommer le niveau" onClose={() => setEditLevel(null)}>
        <Field label="Nouveau nom">
          <input type="text" value={editLevelName} onChange={(e) => setEditLevelName(e.target.value)} />
        </Field>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setEditLevel(null)}>Annuler</button>
          <button className="btn btn-primary" disabled={busy} onClick={onUpdateLevel}>💾 Enregistrer</button>
        </div>
      </Modal>

      <Modal open={!!confirmDeleteLevel} title="🗑️ Supprimer le niveau ?" onClose={() => setConfirmDeleteLevel(null)}>
        <p>Supprimer <strong>{confirmDeleteLevel?.levelName}</strong> ?</p>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setConfirmDeleteLevel(null)}>Annuler</button>
          <button className="btn btn-danger" disabled={busy} onClick={onDeleteLevel}>Oui, supprimer</button>
        </div>
      </Modal>

      {/* modale classe */}
      <Modal open={classModalOpen} title={editingClass ? `✏️ Modifier ${editingClass.className}` : '➕ Nouvelle classe'} onClose={() => setClassModalOpen(false)} wide>
        <div className="form-grid">
          <Field label="Nom de la classe">
            <input type="text" value={classForm.schoolClassName} onChange={(e) => setClassForm({ ...classForm, schoolClassName: e.target.value })} required />
          </Field>
          <Field label="🎚️ Niveau" hint="Un seul niveau par classe (champ classLevelName de l'API). Choisissez un niveau existant ou créez-en un nouveau.">
            <select
              value={levelSelectValue}
              onChange={(e) => setClassForm({ ...classForm, classLevelName: e.target.value === '__new__' ? '' : e.target.value })}
            >
              <option value="">— Choisir un niveau —</option>
              {levels.map((l) => <option key={l.id} value={l.levelName}>{l.levelName}</option>)}
              <option value="__new__">✏️ Nouveau niveau…</option>
            </select>
            {levelSelectValue === '__new__' && (
              <input
                type="text"
                style={{ marginTop: 6 }}
                placeholder="Nom du nouveau niveau (ex: CM2)"
                value={classForm.classLevelName}
                onChange={(e) => setClassForm({ ...classForm, classLevelName: e.target.value })}
              />
            )}
          </Field>
          <Field label="👩‍🏫 Enseignant référent">
            <select value={classForm.idTeacher ?? ''} onChange={(e) => setClassForm({ ...classForm, idTeacher: e.target.value === '' ? null : Number(e.target.value) })}>
              <option value="">— Aucun —</option>
              {teachers.map((t) => <option key={t.id} value={t.id}>#{t.id} {t.firstName} {t.lastName}</option>)}
            </select>
          </Field>
        </div>

        <Field label="🧒 Assigner des élèves existants à la classe">
          {children.length === 0 && <span className="small muted">Aucun élève enregistré.</span>}
          <div style={{ maxHeight: 220, overflowY: 'auto', border: '2px dashed var(--ink-soft)', borderRadius: 10, padding: 8 }}>
            {children.map((c) => (
              <label key={c.id} className="check-row">
                <input type="checkbox" checked={(classForm.listExistantStudents ?? []).includes(c.id)} onChange={() => toggleStudent(c.id)} />
                #{c.id} {c.firstName} {c.lastName} ({c.age} ans)
              </label>
            ))}
          </div>
          <span className="field-hint">{(classForm.listExistantStudents ?? []).length} élève(s) sélectionné(s){editingClass ? ' — la sauvegarde réassignera ces élèves à cette classe' : ''}</span>
        </Field>

        {!editingClass && (
          <Field label="➕ Nouveaux élèves à créer directement dans la classe">
            {(classForm.listNewStudents ?? []).map((s, i) => (
              <div className="creneau-row" key={i}>
                <input type="text" placeholder="Prénom" value={s.firstName} onChange={(e) => { const arr = [...(classForm.listNewStudents ?? [])]; arr[i] = { ...s, firstName: e.target.value }; setClassForm({ ...classForm, listNewStudents: arr }) }} />
                <input type="text" placeholder="Nom" value={s.lastName} onChange={(e) => { const arr = [...(classForm.listNewStudents ?? [])]; arr[i] = { ...s, lastName: e.target.value }; setClassForm({ ...classForm, listNewStudents: arr }) }} />
                <input type="number" min={0} max={25} value={s.age} onChange={(e) => { const arr = [...(classForm.listNewStudents ?? [])]; arr[i] = { ...s, age: Number(e.target.value) }; setClassForm({ ...classForm, listNewStudents: arr }) }} />
                <select value={s.sex} onChange={(e) => { const arr = [...(classForm.listNewStudents ?? [])]; arr[i] = { ...s, sex: e.target.value as UserSex }; setClassForm({ ...classForm, listNewStudents: arr }) }}>
                  <option value="HOMME">Garçon</option>
                  <option value="FEMME">Fille</option>
                </select>
                <button className="btn btn-danger btn-sm" onClick={() => setClassForm({ ...classForm, listNewStudents: (classForm.listNewStudents ?? []).filter((_, j) => j !== i) })}>🗑️</button>
              </div>
            ))}
            <button className="btn btn-blue btn-sm" onClick={() => setClassForm({ ...classForm, listNewStudents: [...(classForm.listNewStudents ?? []), { ...newStudent }] })}>➕ Ajouter un élève</button>
          </Field>
        )}

        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setClassModalOpen(false)}>Annuler</button>
          <button className="btn btn-primary" disabled={busy} onClick={onSubmitClass}>{editingClass ? '💾 Enregistrer' : '✨ Créer la classe'}</button>
        </div>
      </Modal>

      <Modal open={!!confirmDeleteClass} title="🗑️ Supprimer la classe ?" onClose={() => setConfirmDeleteClass(null)}>
        <p>Supprimer <strong>{confirmDeleteClass?.className}</strong> ?</p>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setConfirmDeleteClass(null)}>Annuler</button>
          <button className="btn btn-danger" disabled={busy} onClick={onDeleteClass}>Oui, supprimer</button>
        </div>
      </Modal>
    </div>
  )
}
