import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { roleBadge, useToast } from './ui'

export default function Layout() {
  const { user, logout, hasRole, isAdmin, isGestionnaire } = useAuth()
  const navigate = useNavigate()
  const toast = useToast()

  const onLogout = async () => {
    await logout()
    toast('À bientôt ! 👋', 'info')
    navigate('/login')
  }

  const linkClass = ({ isActive }: { isActive: boolean }) => (isActive ? 'nav-link nav-active' : 'nav-link')

  return (
    <div className="app-shell">
      <header className="chalkboard">
        <div className="chalkboard-inner">
          <div className="brand">
            <span className="brand-emoji" aria-hidden="true">🏫</span>
            <div>
              <h1 className="brand-title">EduLink</h1>
              <p className="brand-sub">la boutique de l'école</p>
            </div>
          </div>
          {user && (
            <div className="chalkboard-user">
              <div className="user-chip">
                <span className="user-avatar" aria-hidden="true">🧑‍🎓</span>
                <div className="user-meta">
                  <strong>{user.firstName || user.username} {user.lastName || ''}</strong>
                  <span className="user-roles">{user.roles?.map((r) => roleBadge(r))}</span>
                </div>
              </div>
              <button className="btn btn-chalk" onClick={onLogout}>🚪 Déconnexion</button>
            </div>
          )}
        </div>
      </header>

      <div className="app-body">
        <nav className="sidebar" aria-label="Navigation principale">
          <p className="sidebar-title">📓 Sommaire</p>
          <NavLink to="/evenements" className={linkClass}>📅 Événements</NavLink>
          <NavLink to="/calendrier" className={linkClass}>🗓️ Calendrier</NavLink>
          <NavLink to="/panier" className={linkClass}>🛒 Mon panier</NavLink>
          <NavLink to="/commandes" className={linkClass}>📦 Mes commandes</NavLink>
          <NavLink to="/produits" className={linkClass}>🏷️ Produits</NavLink>
          {hasRole('PARENT') && <NavLink to="/mes-enfants" className={linkClass}>🧒 Mes enfants</NavLink>}
          <NavLink to="/profil" className={linkClass}>👤 Mon profil</NavLink>

          {isGestionnaire && (
            <>
              <p className="sidebar-title">🧰 Gestion</p>
              <NavLink to="/admin/evenements" className={linkClass}>📋 Événements & presets</NavLink>
              <NavLink to="/admin/commandes" className={linkClass}>📦 Commandes</NavLink>
            </>
          )}
          {isAdmin && (
            <>
              <p className="sidebar-title">🛡️ Administration</p>
              <NavLink to="/admin/utilisateurs" className={linkClass}>👥 Utilisateurs</NavLink>
              <NavLink to="/admin/enfants" className={linkClass}>🧒 Enfants</NavLink>
              <NavLink to="/admin/classes" className={linkClass}>🏫 Classes & niveaux</NavLink>
            </>
          )}
        </nav>

        <main className="paper">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
