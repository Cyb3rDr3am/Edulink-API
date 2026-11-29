// Client HTTP de l'API Edulink.
//
// Particularité du backend (SecurityResponseFilter) : à chaque réponse, l'API
// renvoie un NOUVEAU token JWT dans le header `Authorization` (sliding refresh).
// On le récupère ici systématiquement et on le remplace dans le localStorage.

export const API_BASE: string = (import.meta.env.VITE_API_BASE as string) || '/api'

const TOKEN_KEY = 'edulink:token'
const USER_KEY = 'edulink:user'

export const getToken = (): string | null => localStorage.getItem(TOKEN_KEY)

export const storeToken = (token: string | null): void => {
  if (token) localStorage.setItem(TOKEN_KEY, token)
  else localStorage.removeItem(TOKEN_KEY)
}

export const getStoredUser = <T = unknown>(): T | null => {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null') as T | null
  } catch {
    return null
  }
}

export const storeUser = (user: unknown | null): void => {
  if (user) localStorage.setItem(USER_KEY, JSON.stringify(user))
  else localStorage.removeItem(USER_KEY)
}

export class ApiError extends Error {
  status: number
  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

/** Construit une query string en supportant les paramètres répétés (ex: ?id_class=1&id_class=2). */
export function qs(params: Record<string, string | number | boolean | Array<string | number> | undefined | null>): string {
  const sp = new URLSearchParams()
  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === null || value === '') continue
    if (Array.isArray(value)) {
      for (const v of value) sp.append(key, String(v))
    } else {
      sp.append(key, String(value))
    }
  }
  const s = sp.toString()
  return s ? `?${s}` : ''
}

export async function apiFetch<T = unknown>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers || {})
  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)

  const isFormData = options.body instanceof FormData
  if (options.body != null && !isFormData && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  let res: Response
  try {
    res = await fetch(`${API_BASE}${path}`, { ...options, headers })
  } catch {
    throw new ApiError(0, "Serveur injoignable — l'API doit tourner sur localhost:8080 (voir proxy Vite).")
  }

  // Sliding refresh : le backend renvoie un nouveau token dans le header Authorization
  const newAuth = res.headers.get('authorization')
  if (newAuth) {
    const value = newAuth.replace(/^Bearer\s+/i, '').trim()
    if (value) storeToken(value)
  }

  const contentType = res.headers.get('content-type') || ''
  let body: unknown = null
  if (res.status !== 204) {
    if (contentType.includes('application/json')) {
      body = await res.json().catch(() => null)
    } else {
      body = await res.text().catch(() => null)
    }
  }

  if (!res.ok) {
    if (res.status === 401) {
      window.dispatchEvent(new CustomEvent('edulink:unauthorized'))
    }
    const FALLBACK: Record<number, string> = {
      400: 'Requête invalide (vérifiez les champs saisis).',
      401: 'Non autorisé — reconnectez-vous.',
      403: 'Accès interdit avec ce compte.',
      404: 'Ressource introuvable.',
      409: 'Conflit : la ressource existe déjà ou l’action est déjà faite.',
      429: 'Trop de tentatives — réessayez plus tard.',
      500: 'Erreur interne du serveur.',
    }
    const message =
      typeof body === 'string' && body
        ? body
        : ((body as { message?: string; error?: string } | null)?.message ||
           (body as { message?: string; error?: string } | null)?.error ||
           FALLBACK[res.status] ||
           `Erreur HTTP ${res.status}`)
    throw new ApiError(res.status, message)
  }

  return body as T
}
