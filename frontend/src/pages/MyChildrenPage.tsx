import { useCallback, useEffect, useState } from 'react'
import { api } from '../api/endpoints'
import type { Child, ChildSchoolClassResponse } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { Card, EmptyState, ErrorBanner, Spinner } from '../components/ui'

export default function MyChildrenPage() {
  const { user } = useAuth()
  const [children, setChildren] = useState<Child[] | null>(null)
  const [classes, setClasses] = useState<ChildSchoolClassResponse[]>([])
  const [error, setError] = useState<string | null>(null)

  const load = useCallback(async () => {
    if (!user?.id) return
    setError(null)
    try {
      const kids = await api.children.byResponsible(user.id)
      setChildren(kids)
      if (kids.length) {
        setClasses(await api.school.classesByChildren(kids.map((k) => k.id)))
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [user?.id])

  useEffect(() => {
    load()
  }, [load])

  const classOf = (childId: number) => classes.find((c) => c.idChild === childId)?.schoolClass?.className ?? '—'

  return (
    <div>
      <h2 className="page-title">🧒 Mes enfants</h2>
      <p className="page-sub">les écoliers dont vous êtes responsable</p>

      {error && <ErrorBanner message={error} />}
      {!children && !error && <Spinner />}

      {children && children.length === 0 && (
        <Card><EmptyState>Aucun enfant rattaché à votre compte pour l'instant.</EmptyState></Card>
      )}

      <div className="grid">
        {children?.map((c) => (
          <Card key={c.id} title={`${c.firstName} ${c.lastName}`} emoji={c.sex === 'FEMME' ? '👧' : '👦'}>
            <dl className="kv">
              <dt>🎂 Âge</dt>
              <dd>{c.age} ans</dd>
              <dt>🏫 Classe</dt>
              <dd>{classOf(c.id)}</dd>
              <dt>🚻 Sexe</dt>
              <dd>{c.sex === 'FEMME' ? 'Fille' : 'Garçon'}</dd>
            </dl>
          </Card>
        ))}
      </div>
    </div>
  )
}
