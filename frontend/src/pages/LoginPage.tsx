import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { ApiError } from '../api/client'
import { ErrorBanner } from '../components/ui'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      await login(username.trim(), password)
      navigate('/evenements')
    } catch (err) {
      if (err instanceof ApiError && err.status === 0) setError(err.message)
      else setError('Identifiants incorrects ou compte introuvable.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <h1 className="login-title">🏫 EduLink</h1>
        <p className="login-sub">la boutique de l'école — connexion à votre espace</p>

        {error && <ErrorBanner message={error} />}

        <form onSubmit={onSubmit}>
          <label className="field">
            <span className="field-label">✏️ Nom d'utilisateur</span>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              required
              autoFocus
              placeholder="ex: admin"
            />
          </label>
          <label className="field">
            <span className="field-label">🔒 Mot de passe</span>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
              required
              placeholder="••••••••"
            />
          </label>
          <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%', justifyContent: 'center' }}>
            {loading ? 'Connexion…' : '🚪 Entrer dans l’école'}
          </button>
        </form>

        <p className="small muted" style={{ textAlign: 'center', marginTop: 12 }}>
          <Link to="/forgot-password">Mot de passe oublié ? 💌</Link>
        </p>

        <div className="login-demo">
          <strong>🎒 Comptes de démo (fixtures) :</strong>
          <br />
          <code>admin / admin</code> · <code>orga1 / orga1</code> · <code>miles / morales</code> · <code>ethan / hunt</code>
        </div>
      </div>
    </div>
  )
}
