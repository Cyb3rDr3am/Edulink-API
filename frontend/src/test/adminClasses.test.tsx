import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../auth/AuthContext'
import { ToastProvider } from '../components/ui'
import AdminClassesPage from '../pages/admin/AdminClassesPage'

const LEVELS = [
  { id: 1, levelName: 'GS' },
  { id: 2, levelName: 'CP' },
  { id: 7, levelName: "ClassLevel{id=2, levelName='CP'}" }, // niveau parasite du fixture backend
]
const CLASSES = [
  { id: 1, className: 'gs1', teacher: null },
  { id: 20, className: 'CP-1', teacher: null },
]
const CHILDREN = [
  { id: 5, firstName: 'Léa', lastName: 'Martin', age: 6, sex: 'FEMME' },
  { id: 6, firstName: 'Tom', lastName: 'Durand', age: 7, sex: 'HOMME' },
]

function mockApi() {
  return vi.fn().mockImplementation(async (url: string) => {
    const u = String(url)
    const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } })
    if (u.includes('/users/me')) return json({ id: 2, username: 'admin', roles: ['ADMIN'], mail: 'a@b.c' })
    if (u.includes('/school/levels')) return json(LEVELS)
    if (u.includes('/users/teachers')) return json([])
    if (u.includes('/children/class')) return json([CHILDREN[0]]) // Léa est dans CP-1
    if (u.includes('/children')) return json(CHILDREN)
    if (u.includes('/school/classes/level-name')) {
      const level = new URL('http://x' + u.replace(/^.*(\/school\/classes\/level-name.*)$/, '$1')).searchParams.get('level')
      return json(level === 'CP' ? [CLASSES[1]] : [])
    }
    if (u.includes('/school/classes')) return json(CLASSES)
    return json({})
  })
}

describe('AdminClassesPage', () => {
  beforeEach(() => {
    localStorage.clear()
    localStorage.setItem('edulink:token', 'tok')
    localStorage.setItem('edulink:user', JSON.stringify({ id: 2, username: 'admin', roles: ['ADMIN'] }))
    vi.stubGlobal('fetch', mockApi())
  })

  it('filtre le niveau parasite ClassLevel{...} dans la liste des niveaux', async () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <AdminClassesPage />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    await screen.findByText('gs1')
    expect(screen.queryByText(/ClassLevel\{/)).not.toBeInTheDocument()
    // CP et GS présents dans le tableau des niveaux
    expect(screen.getAllByText('CP').length).toBeGreaterThan(0)
    expect(screen.getAllByText('GS').length).toBeGreaterThan(0)
  })

  it('filtre les classes via la sélection de niveaux', async () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <AdminClassesPage />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    await screen.findByText('gs1')
    expect(screen.getByText('CP-1')).toBeInTheDocument()
    // on coche le niveau CP dans le filtre (pastille, pas le tableau)
    const cpChip = screen.getAllByText('CP').map((el) => el.closest('label')).find(Boolean) as HTMLElement
    fireEvent.click(cpChip.querySelector('input')!)
    await waitFor(() => expect(screen.queryByText('gs1')).not.toBeInTheDocument())
    expect(screen.getByText('CP-1')).toBeInTheDocument()
  })

  it('en édition, pré-sélectionne les élèves existants de la classe', async () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <AdminClassesPage />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    const row = await screen.findByText('CP-1')
    fireEvent.click(row.closest('tr')!.querySelector('button.btn-yellow')!)
    const modal = await screen.findByRole('dialog')
    // Léa (id 5) est dans CP-1 côté API → sa case doit être cochée
    const lea = Array.from(modal.querySelectorAll('input[type=checkbox]')).find((c) => c.closest('label')?.textContent?.includes('Léa')) as HTMLInputElement
    const tom = Array.from(modal.querySelectorAll('input[type=checkbox]')).find((c) => c.closest('label')?.textContent?.includes('Tom')) as HTMLInputElement
    expect(lea.checked).toBe(true)
    expect(tom.checked).toBe(false)
  })
})
