import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../auth/AuthContext'
import { ToastProvider } from '../components/ui'
import RouletteCard from '../components/RouletteCard'

function mockApi(spinResult: boolean | '429' = false) {
  return vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
    const u = String(url)
    const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } })
    if (u.includes('/users/me')) return json({ id: 2, username: 'miles', roles: ['PARENT'], mail: 'miles@example.com' })
    if (u.includes('/reduction') && init?.method === 'POST') {
      if (spinResult === '429') return json({ details: 'HttpException: Too Many Requests' }, 429)
      return json(spinResult)
    }
    if (u.includes('/reduction')) return json(false)
    return json({})
  })
}

describe('Roulette du bon de réduction', () => {
  beforeEach(() => {
    localStorage.clear()
    localStorage.setItem('edulink:token', 'tok')
    localStorage.setItem('edulink:user', JSON.stringify({ id: 2, username: 'miles', roles: ['PARENT'] }))
  })

  it('tourne la roulette (POST /reduction/:id) et annonce le gain', async () => {
    vi.stubGlobal('fetch', mockApi(true))
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <RouletteCard />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    const btn = await screen.findByText(/Tourner la roulette/i)
    // la roue est bien affichée
    expect(document.querySelector('.roulette-wheel')).toBeInTheDocument()
    fireEvent.click(btn)
    await waitFor(() => expect(screen.getByText(/bon de réduction actif/i)).toBeInTheDocument())
    // après un gain, le bouton est désactivé
    expect((screen.getByText(/Tourner la roulette/i).closest('button') as HTMLButtonElement).disabled).toBe(true)
  })

  it('gère un spin perdu (false)', async () => {
    vi.stubGlobal('fetch', mockApi(false))
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <RouletteCard />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    const btn = await screen.findByText(/Tourner la roulette/i)
    fireEvent.click(btn)
    await waitFor(() => expect(screen.getByText(/Pas de bon de réduction/i)).toBeInTheDocument())
  })

  it('affiche un message clair quand la roue a déjà été tournée (429)', async () => {
    vi.stubGlobal('fetch', mockApi('429'))
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <RouletteCard />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    const btn = await screen.findByText(/Tourner la roulette/i)
    const wheel = document.querySelector('.roulette-wheel') as HTMLElement
    const rotationBefore = wheel.style.transform
    fireEvent.click(btn)
    // le toast explique clairement au lieu d'un "Erreur HTTP 429"
    await waitFor(() => expect(screen.getByText(/déjà été tournée aujourd’hui/i)).toBeInTheDocument())
    expect(screen.queryByText(/Erreur HTTP 429/i)).not.toBeInTheDocument()
    // et la roue n'a PAS tourné (tirage refusé)
    expect(wheel.style.transform).toBe(rotationBefore)
  })

  it('explique ce que la roue fait gagner (légende + étiquettes BON/perdu)', async () => {
    vi.stubGlobal('fetch', mockApi(false))
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <RouletteCard />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    expect(await screen.findByText(/bon de réduction/i, { selector: 'p' })).toBeInTheDocument()
    expect(document.querySelectorAll('.roulette-seg').length).toBe(8)
    expect(document.querySelectorAll('.roulette-seg-win').length).toBeGreaterThan(0)
  })
})
