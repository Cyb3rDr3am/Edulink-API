import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, fireEvent } from '@testing-library/react'
import App from '../App'

// Vérifie que cliquer sur une pastille du calendrier navigue bien vers /evenements/:id

const now = new Date()
const y = now.getFullYear()
const m = String(now.getMonth() + 1).padStart(2, '0')
const EVENT = {
  id: 7,
  nom: 'Kermesse nav test',
  description: '',
  beginDate: `${y}-${m}-10T09:00:00`,
  endDate: `${y}-${m}-10T18:00:00`,
  vente: { id: 3, venteSeule: false, produits: [], debutVente: `${y}-${m}-01T09:00:00`, finVente: `${y}-${m}-10T12:00:00`, finPaiement: `${y}-${m}-11T12:00:00` },
  creneaux: [],
  classesConcerned: [],
  isPreset: false,
}

function mockApi() {
  return vi.fn().mockImplementation(async (url: string) => {
    const u = String(url)
    const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } })
    if (u.includes('/users/me')) return json({ id: 2, username: 'admin', roles: ['ADMIN'], mail: 'a@b.c' })
    if (u.includes('/evenements/')) return json(EVENT)
    if (u.includes('/evenements')) return json([EVENT])
    if (u.includes('/panier')) return json([])
    if (u.includes('/reduction')) return json(false)
    if (u.includes('/remind-info')) return json({ newEvents: {}, eventsSellsAlmostFinished: {}, commandsEventsToPay: {}, commandsCreneaux: {} })
    return json({})
  })
}

describe('Navigation calendrier → fiche événement', () => {
  beforeEach(() => {
    localStorage.clear()
    localStorage.setItem('edulink:token', 'tok')
    localStorage.setItem('edulink:user', JSON.stringify({ id: 2, username: 'admin', roles: ['ADMIN'] }))
    vi.stubGlobal('fetch', mockApi())
    window.history.pushState({}, '', '/calendrier')
  })

  it('un clic sur la pastille ouvre /evenements/7 (pas la liste)', async () => {
    render(<App />)
    const chip = await screen.findByText(/Kermesse nav test/)
    expect(window.location.pathname).toBe('/calendrier')
    fireEvent.click(chip)
    expect(window.location.pathname).toBe('/evenements/7')
    // la fiche détail s'affiche bien
    expect(await screen.findByText(/Kermesse nav test/)).toBeInTheDocument()
  })
})
