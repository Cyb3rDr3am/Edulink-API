import { describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../auth/AuthContext'
import { ToastProvider } from '../components/ui'
import LoginPage from '../pages/LoginPage'
import { formatDateTime, fromInputDateTime, toInputDateTime, venteStatus } from '../components/format'

describe('Page de connexion (thème école)', () => {
  it('affiche le titre EduLink et le formulaire', () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <ToastProvider>
            <LoginPage />
          </ToastProvider>
        </AuthProvider>
      </MemoryRouter>,
    )
    expect(screen.getByText(/EduLink/i)).toBeInTheDocument()
    expect(screen.getByPlaceholderText('ex: admin')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('••••••••')).toBeInTheDocument()
    expect(screen.getByText(/Comptes de démo/i)).toBeInTheDocument()
  })
})

describe('helpers de dates', () => {
  it('fromInputDateTime ajoute les secondes si manquantes', () => {
    expect(fromInputDateTime('2025-06-01T10:30')).toBe('2025-06-01T10:30:00')
    expect(fromInputDateTime('2025-06-01T10:30:00')).toBe('2025-06-01T10:30:00')
    expect(fromInputDateTime('')).toBeNull()
  })

  it('toInputDateTime / formatDateTime sont cohérents', () => {
    const input = toInputDateTime('2025-06-01T10:30:00')
    expect(input).toBe('2025-06-01T10:30')
    expect(formatDateTime('2025-06-01T10:30:00')).toContain('2025')
  })

  it('venteStatus reflète la fenêtre de vente', () => {
    const now = new Date('2025-06-15T12:00:00')
    expect(venteStatus({ debutVente: '2025-06-20T00:00:00', finVente: '2025-06-25T00:00:00', finPaiement: '2025-06-30T00:00:00' }, now)).toBe('a-venir')
    expect(venteStatus({ debutVente: '2025-06-10T00:00:00', finVente: '2025-06-20T00:00:00', finPaiement: '2025-06-30T00:00:00' }, now)).toBe('ouverte')
    expect(venteStatus({ debutVente: '2025-06-01T00:00:00', finVente: '2025-06-10T00:00:00', finPaiement: '2025-06-20T00:00:00' }, now)).toBe('paiement-ouvert')
    expect(venteStatus({ debutVente: '2025-06-01T00:00:00', finVente: '2025-06-10T00:00:00', finPaiement: '2025-06-12T00:00:00' }, now)).toBe('terminee')
    expect(venteStatus(null, now)).toBeNull()
  })
})
