import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/endpoints'
import { ApiError } from '../api/client'
import { ErrorBanner, InfoBanner } from '../components/ui'

export default function ForgotPasswordPage() {
  const [mail, setMail] = useState('')
  const [token, setToken] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [info, setInfo] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const onRequest = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setInfo(null)
    setLoading(true)
    try {
      await api.mail.requestPasswordReset(mail.trim())
      setInfo('Un e-mail avec un lien de confirmation vient d’être envoyé 📨 (pensez aux spams).')
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Erreur lors de la demande.')
    } finally {
      setLoading(false)
    }
  }

  const onConfirm = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setInfo(null)
    setLoading(true)
    try {
      await api.mail.confirmPasswordReset(mail.trim(), token.trim())
      setInfo('✅ Mot de passe réinitialisé ! Un nouveau mot de passe vient d’être envoyé par e-mail.')
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Lien invalide ou expiré.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <h1 className="login-title">💌 Mot de passe oublié</h1>
        <p className="login-sub">réinitialisation via e-mail</p>

        {error && <ErrorBanner message={error} />}
        {info && <InfoBanner message={info} />}

        <form onSubmit={onRequest}>
          <label className="field">
            <span className="field-label">📧 Adresse e-mail du compte</span>
            <input type="email" value={mail} onChange={(e) => setMail(e.target.value)} required placeholder="prenom.nom@example.com" />
          </label>
          <button className="btn btn-blue" type="submit" disabled={loading} style={{ width: '100%', justifyContent: 'center' }}>
            {loading ? 'Envoi…' : '📨 Envoyer le lien de confirmation'}
          </button>
        </form>

        <hr className="divider-dashed" />

        <form onSubmit={onConfirm}>
          <label className="field">
            <span className="field-label">🎟️ Code reçu par e-mail (token)</span>
            <input type="text" value={token} onChange={(e) => setToken(e.target.value)} required placeholder="collez le token du mail" />
          </label>
          <button className="btn btn-green" type="submit" disabled={loading || !mail} style={{ width: '100%', justifyContent: 'center' }}>
            ✅ Confirmer et recevoir un nouveau mot de passe
          </button>
        </form>

        <p className="small muted" style={{ textAlign: 'center', marginTop: 12 }}>
          <Link to="/login">← Retour à la connexion</Link>
        </p>
      </div>
    </div>
  )
}
