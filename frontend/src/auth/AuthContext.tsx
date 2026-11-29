import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { api } from '../api/endpoints'
import { getStoredUser, getToken, storeToken, storeUser } from '../api/client'
import type { UserEdulink, UserRole } from '../api/types'

interface AuthContextValue {
  user: UserEdulink | null
  ready: boolean
  login: (username: string, password: string) => Promise<void>
  logout: () => Promise<void>
  refreshMe: () => Promise<void>
  hasRole: (...roles: UserRole[]) => boolean
  isAdmin: boolean
  isGestionnaire: boolean // ADMIN | PRESIDENT | ORGANISATEUR
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserEdulink | null>(() => getStoredUser<UserEdulink>())
  const [ready, setReady] = useState(false)

  const refreshMe = useCallback(async () => {
    const me = await api.users.me()
    storeUser(me)
    setUser(me)
  }, [])

  useEffect(() => {
    const onUnauthorized = () => {
      storeToken(null)
      storeUser(null)
      setUser(null)
    }
    window.addEventListener('edulink:unauthorized', onUnauthorized)
    if (getToken()) {
      refreshMe().catch(() => onUnauthorized()).finally(() => setReady(true))
    } else {
      setReady(true)
    }
    return () => window.removeEventListener('edulink:unauthorized', onUnauthorized)
  }, [refreshMe])

  const login = useCallback(
    async (username: string, password: string) => {
      const res = await api.auth.login(username, password)
      storeToken(res.token)
      storeUser({ id: res.id, username: res.username, roles: res.roles } as UserEdulink)
      setUser({ id: res.id, username: res.username, roles: res.roles } as UserEdulink)
      await refreshMe().catch(() => undefined)
    },
    [refreshMe],
  )

  const logout = useCallback(async () => {
    try {
      await api.auth.logout()
    } catch {
      // token déjà invalide côté serveur : on nettoie quand même localement
    }
    storeToken(null)
    storeUser(null)
    setUser(null)
  }, [])

  const hasRole = useCallback(
    (...roles: UserRole[]) => !!user && roles.some((r) => user.roles?.includes(r)),
    [user],
  )

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      ready,
      login,
      logout,
      refreshMe,
      hasRole,
      isAdmin: hasRole('ADMIN', 'PRESIDENT'),
      isGestionnaire: hasRole('ADMIN', 'PRESIDENT', 'ORGANISATEUR'),
    }),
    [user, ready, login, logout, refreshMe, hasRole],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth doit être utilisé dans un <AuthProvider>')
  return ctx
}
