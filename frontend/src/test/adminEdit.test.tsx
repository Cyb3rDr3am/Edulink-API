import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../auth/AuthContext'
import { ToastProvider } from '../components/ui'
import AdminEventsPage from '../pages/admin/AdminEventsPage'

// Reproduit le bug "produits vendus non re-cochés à l'édition d'un événement"

const EVENT = {
  id: 4,
  nom: 'Kermesse',
  description: 'desc',
  beginDate: '2026-05-01T09:00:00',
  endDate: '2026-05-01T18:00:00',
  vente: {
    id: 9,
    venteSeule: false,
    produits: [
      { id: 2, nom: 'Sousoupe', description: '', prix: 200 },
      { id: 1, nom: 'Tartiflette', description: '', prix: 10.5 },
    ],
    debutVente: '2026-04-25T09:00:00',
    finVente: '2026-05-01T12:00:00',
    finPaiement: '2026-05-02T12:00:00',
  },
  creneaux: [],
  classesConcerned: [{ id: 3, className: 'CM2' }],
  isPreset: false,
}

function mockApi() {
  return vi.fn().mockImplementation(async (url: string) => {
    const u = String(url)
    const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } })
    if (u.includes('/users/me')) return json({ id: 2, username: 'admin', roles: ['ADMIN'], mail: 'a@b.c' })
    if (u.includes('/evenements/')) return json(EVENT)
    if (u.includes('/evenements')) return json([EVENT])
    if (u.includes('/presets')) return json([])
    if (u.includes('/school/classes')) return json([{ id: 3, className: 'CM2' }])
    if (u.includes('/produit'))
      return json([
        { id: 1, nom: 'Tartiflette', description: '', prix: 10.5 },
        { id: 2, nom: 'Sousoupe', description: '', prix: 200 },
        { id: 3, nom: 'Pizza', description: '', prix: 8 },
      ])
    return json({})
  })
}

describe('AdminEventsPage — édition : pré-cochage des produits vendus', () => {
  beforeEach(() => {
    localStorage.clear()
    localStorage.setItem('edulink:token', 'tok')
    localStorage.setItem('edulink:user', JSON.stringify({ id: 2, username: 'admin', roles: ['ADMIN'] }))
    vi.stubGlobal('fetch', mockApi())
  })

  it('coche les produits déjà vendus quand on ouvre la modale d’édition', async () => {
    render(
      <MemoryRouter initialEntries={['/admin/evenements']}>
        <AuthProvider>
          <ToastProvider>
            <AdminEventsPage />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )

    // attend le chargement de la ligne de l'événement puis clique sur ✏️
    const row = await screen.findByText('Kermesse')
    const editBtn = row.closest('tr')!.querySelector('button.btn-yellow') as HTMLButtonElement
    fireEvent.click(editBtn)
    await screen.findByRole('dialog')

    const modal = await screen.findByRole('dialog')
    const checkboxes = Array.from(modal.querySelectorAll('input[type=checkbox]')) as HTMLInputElement[]
    const produitChecks = checkboxes.filter((c) => c.closest('label')?.textContent?.includes('€'))
    const checked = produitChecks.filter((c) => c.checked).map((c) => c.closest('label')?.textContent?.trim())
    expect(checked).toEqual(expect.arrayContaining([expect.stringContaining('Tartiflette'), expect.stringContaining('Sousoupe')]))
    expect(checked).not.toEqual(expect.arrayContaining([expect.stringContaining('Pizza')]))
  })
})
