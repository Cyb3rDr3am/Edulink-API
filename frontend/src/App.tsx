import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './auth/AuthContext'
import { ToastProvider } from './components/ui'
import Layout from './components/Layout'
import LoginPage from './pages/LoginPage'
import ForgotPasswordPage from './pages/ForgotPasswordPage'
import EventsPage from './pages/EventsPage'
import CalendarPage from './pages/CalendarPage'
import EventDetailPage from './pages/EventDetailPage'
import CartPage from './pages/CartPage'
import OrdersPage from './pages/OrdersPage'
import ProductsPage from './pages/ProductsPage'
import MyChildrenPage from './pages/MyChildrenPage'
import ProfilePage from './pages/ProfilePage'
import AdminEventsPage from './pages/admin/AdminEventsPage'
import AdminOrdersPage from './pages/admin/AdminOrdersPage'
import AdminUsersPage from './pages/admin/AdminUsersPage'
import AdminChildrenPage from './pages/admin/AdminChildrenPage'
import AdminClassesPage from './pages/admin/AdminClassesPage'
import { Spinner } from './components/ui'
import type { ReactNode } from 'react'

function RequireAuth({ children }: { children: ReactNode }) {
  const { user, ready } = useAuth()
  if (!ready) return <Spinner label="Connexion à l'école…" />
  if (!user) return <Navigate to="/login" replace />
  return <>{children}</>
}

function PublicOnly({ children }: { children: ReactNode }) {
  const { user, ready } = useAuth()
  if (!ready) return <Spinner label="Chargement…" />
  if (user) return <Navigate to="/evenements" replace />
  return <>{children}</>
}

export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <BrowserRouter>
          <Routes>
            <Route
              path="/login"
              element={
                <PublicOnly>
                  <LoginPage />
                </PublicOnly>
              }
            />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            <Route
              element={
                <RequireAuth>
                  <Layout />
                </RequireAuth>
              }
            >
              <Route path="/" element={<Navigate to="/evenements" replace />} />
              <Route path="/evenements" element={<EventsPage />} />
              <Route path="/calendrier" element={<CalendarPage />} />
              <Route path="/evenements/:id" element={<EventDetailPage />} />
              <Route path="/panier" element={<CartPage />} />
              <Route path="/commandes" element={<OrdersPage />} />
              <Route path="/produits" element={<ProductsPage />} />
              <Route path="/mes-enfants" element={<MyChildrenPage />} />
              <Route path="/profil" element={<ProfilePage />} />
              <Route path="/admin/evenements" element={<AdminEventsPage />} />
              <Route path="/admin/commandes" element={<AdminOrdersPage />} />
              <Route path="/admin/utilisateurs" element={<AdminUsersPage />} />
              <Route path="/admin/enfants" element={<AdminChildrenPage />} />
              <Route path="/admin/classes" element={<AdminClassesPage />} />
            </Route>
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </ToastProvider>
    </AuthProvider>
  )
}
