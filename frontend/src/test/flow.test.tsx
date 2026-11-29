import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import App from '../App'

// Test d'intégration du flux complet : la page de login appelle l'API (mockée selon le
// contrat réel de l'API Quarkus), stocke le token, et affiche la liste des événements.

const EVENT = {
  id: 7,
  nom: 'Kermesse de printemps',
  description: 'Vente de gâteaux',
  beginDate: '2026-05-01T09:00:00',
  endDate: '2026-05-01T18:00:00',
  vente: { id: 3, venteSeule: false, produits: [{ id: 1, nom: 'Gâteau', description: '', prix: 2.5 }], debutVente: '2026-04-25T09:00:00', finVente: '2026-05-01T12:00:00', finPaiement: '2026-05-02T12:00:00' },
  creneaux: [{ id: 1, beginDate: '2026-05-01T17:00:00', endDate: '2026-05-01T18:00:00', lieu: 'Cour de l’école' }],
  classesConcerned: [{ id: 2, className: 'CM2' }],
  isPreset: false,
}

function mockApi() {
  return vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
    const u = String(url)
    const method = init?.method ?? 'GET'
    const json = (body: unknown, status = 200, headers: Record<string, string> = {}) =>
      new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json', ...headers } })

    if (u.includes('/connection/authenticate')) {
      return json({ token: 'tok-1', id: 2, username: 'admin', roles: ['ADMIN', 'PARENT'] }, 200, { authorization: 'Bearer tok-1' })
    }
    if (u.includes('/users/me')) return json({ id: 2, username: 'admin', firstName: 'Admin', lastName: 'Root', roles: ['ADMIN'], mail: 'admin@example.com' })
    if (u.includes('/evenements') && method === 'GET' && !u.includes('/evenements/')) return json([EVENT])
    if (u.includes('/panier')) return json([])
    if (u.includes('/reduction')) return json(false)
    if (u.includes('/remind-info')) return json({ newEvents: {}, eventsSellsAlmostFinished: {}, commandsEventsToPay: {}, commandsCreneaux: {} })
    return json({})
  })
}

describe('Flux complet login → événements', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.stubGlobal('fetch', mockApi())
  })

  it('se connecte et affiche la liste des événements', async () => {
    render(<App />)

    // page de login
    const username = await screen.findByPlaceholderText('ex: admin')
    fireEvent.change(username, { target: { value: 'admin' } })
    fireEvent.change(screen.getByPlaceholderText('••••••••'), { target: { value: 'admin' } })
    fireEvent.click(screen.getByText(/Entrer dans l’école/i))

    // après login, la liste des événements s'affiche
    expect(await screen.findByText('Kermesse de printemps')).toBeInTheDocument()
    expect(screen.getByText(/Vente en cours|Vente bientôt ouverte|Paiements ouverts|Vente terminée/i)).toBeInTheDocument()
    expect(localStorage.getItem('edulink:token')).toBe('tok-1')
  })
})
