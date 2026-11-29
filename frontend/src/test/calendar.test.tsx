import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, fireEvent } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../auth/AuthContext'
import { ToastProvider } from '../components/ui'
import CalendarPage from '../pages/CalendarPage'

// Événement du 10 au 12 du mois courant (indépendant de la date du jour du test)
const now = new Date()
const y = now.getFullYear()
const m = String(now.getMonth() + 1).padStart(2, '0')
const EVENT = {
  id: 7,
  nom: 'Kermesse de test',
  description: 'Vente de gâteaux',
  beginDate: `${y}-${m}-10T09:00:00`,
  endDate: `${y}-${m}-12T18:00:00`,
  vente: { id: 3, venteSeule: false, produits: [], debutVente: `${y}-${m}-01T09:00:00`, finVente: `${y}-${m}-10T12:00:00`, finPaiement: `${y}-${m}-11T12:00:00` },
  creneaux: [],
  classesConcerned: [],
  isPreset: false,
}
const PRESET = { ...EVENT, id: 99, nom: 'Preset invisible', isPreset: true }

function mockApi() {
  return vi.fn().mockImplementation(async (url: string) => {
    const u = String(url)
    const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } })
    if (u.includes('/users/me')) return json({ id: 2, username: 'admin', roles: ['ADMIN'], mail: 'a@b.c' })
    if (u.includes('/evenements')) return json([EVENT, PRESET])
    return json({})
  })
}

const MOIS = ['janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août', 'septembre', 'octobre', 'novembre', 'décembre']

describe('Page calendrier', () => {
  beforeEach(() => {
    localStorage.clear()
    localStorage.setItem('edulink:token', 'tok')
    localStorage.setItem('edulink:user', JSON.stringify({ id: 2, username: 'admin', roles: ['ADMIN'] }))
    vi.stubGlobal('fetch', mockApi())
  })

  it('affiche le mois courant, place l’événement sur ses 3 jours et masque les presets', async () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <CalendarPage />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )

    // titre du mois courant
    expect(await screen.findByText(new RegExp(`${MOIS[now.getMonth()]} ${y}`, 'i'))).toBeInTheDocument()
    // l'événement du 10 au 12 apparaît 3 fois dans la grille
    const chips = await screen.findAllByText(/Kermesse de test/)
    expect(chips.length).toBe(3)
    // le preset ne doit pas apparaître
    expect(screen.queryByText(/Preset invisible/)).not.toBeInTheDocument()
  })

  it('navigue vers le mois suivant et précédent', async () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <CalendarPage />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    await screen.findByText(new RegExp(`${MOIS[now.getMonth()]} ${y}`, 'i'))
    fireEvent.click(screen.getByText(/Mois suivant/))
    const next = new Date(y, now.getMonth() + 1, 1)
    expect(await screen.findByText(new RegExp(`${MOIS[next.getMonth()]} ${next.getFullYear()}`, 'i'))).toBeInTheDocument()
    // l'événement n'est plus visible le mois prochain (il tient dans le mois courant)
    expect(screen.queryByText(/Kermesse de test/)).not.toBeInTheDocument()
    fireEvent.click(screen.getByText(/Mois précédent/))
    expect(await screen.findByText(new RegExp(`${MOIS[now.getMonth()]} ${y}`, 'i'))).toBeInTheDocument()
    expect((await screen.findAllByText(/Kermesse de test/)).length).toBe(3)
  })
})
