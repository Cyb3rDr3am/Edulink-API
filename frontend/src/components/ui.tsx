import { createContext, useCallback, useContext, useState, type ReactNode } from 'react'

/* ---------- Toasts ---------- */

type ToastType = 'success' | 'error' | 'info'
interface Toast {
  id: number
  type: ToastType
  message: string
}

const ToastContext = createContext<(message: string, type?: ToastType) => void>(() => undefined)

export const useToast = () => useContext(ToastContext)

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([])
  const push = useCallback((message: string, type: ToastType = 'info') => {
    const id = Date.now() + Math.random()
    setToasts((t) => [...t, { id, type, message }])
    setTimeout(() => setToasts((t) => t.filter((x) => x.id !== id)), 4500)
  }, [])
  return (
    <ToastContext.Provider value={push}>
      {children}
      <div className="toast-stack" role="status">
        {toasts.map((t) => (
          <div key={t.id} className={`toast toast-${t.type}`}>
            {t.type === 'success' && '✅ '}
            {t.type === 'error' && '🚨 '}
            {t.type === 'info' && '💡 '}
            {t.message}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  )
}

/* ---------- Petits composants ---------- */

export function Spinner({ label = 'Chargement…' }: { label?: string }) {
  return (
    <div className="spinner-wrap">
      <span className="spinner" aria-hidden="true" /> {label}
    </div>
  )
}

export function ErrorBanner({ message }: { message: string }) {
  return <div className="banner banner-error">🚨 {message}</div>
}

export function InfoBanner({ message }: { message: string }) {
  return <div className="banner banner-info">💡 {message}</div>
}

export function EmptyState({ children }: { children: ReactNode }) {
  return <div className="empty-state">📭 {children}</div>
}

export function Badge({ color, children }: { color: string; children: ReactNode }) {
  return (
    <span className="badge" style={{ backgroundColor: color }}>
      {children}
    </span>
  )
}

export function Card({ title, emoji, children, actions }: { title?: string; emoji?: string; children: ReactNode; actions?: ReactNode }) {
  return (
    <section className="card">
      {(title || actions) && (
        <header className="card-header">
          <h3>
            {emoji && <span aria-hidden="true">{emoji} </span>}
            {title}
          </h3>
          {actions && <div className="card-actions">{actions}</div>}
        </header>
      )}
      <div className="card-body">{children}</div>
    </section>
  )
}

export function Modal({
  open,
  title,
  onClose,
  children,
  footer,
  wide,
}: {
  open: boolean
  title: string
  onClose: () => void
  children: ReactNode
  footer?: ReactNode
  wide?: boolean
}) {
  if (!open) return null
  return (
    <div className="modal-overlay" onClick={onClose} role="dialog" aria-modal="true">
      <div className={`modal ${wide ? 'modal-wide' : ''}`} onClick={(e) => e.stopPropagation()}>
        <header className="modal-header">
          <h3>{title}</h3>
          <button className="btn btn-ghost" onClick={onClose} aria-label="Fermer">
            ✖
          </button>
        </header>
        <div className="modal-body">{children}</div>
        {footer && <footer className="modal-footer">{footer}</footer>}
      </div>
    </div>
  )
}

/* ---------- Formulaires ---------- */

export function Field({ label, children, hint }: { label: string; children: ReactNode; hint?: string }) {
  return (
    <label className="field">
      <span className="field-label">{label}</span>
      {children}
      {hint && <span className="field-hint">{hint}</span>}
    </label>
  )
}

export const ROLE_LABELS: Record<string, string> = {
  ADMIN: '🛡️ Admin',
  PRESIDENT: '🎖️ Président',
  ORGANISATEUR: '📋 Organisateur',
  PARENT: '🧒 Parent',
  ENSEIGNANT: '👩‍🏫 Enseignant',
  VISITEUR: '👀 Visiteur',
}

export function roleBadge(role: string) {
  const colors: Record<string, string> = {
    ADMIN: '#d64541',
    PRESIDENT: '#8e44ad',
    ORGANISATEUR: '#2f7fd6',
    PARENT: '#2e9e6b',
    ENSEIGNANT: '#e08a1e',
    VISITEUR: '#8a8f98',
  }
  return <Badge color={colors[role] ?? '#8a8f98'}>{ROLE_LABELS[role] ?? role}</Badge>
}
