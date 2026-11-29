import { beforeEach, describe, expect, it, vi } from 'vitest'
import { apiFetch, qs, getToken, storeToken, ApiError } from '../api/client'

describe('qs() — construction de query string', () => {
  it('encode les valeurs simples', () => {
    expect(qs({ search: 'kilo mètre' })).toBe('?search=kilo+m%C3%A8tre')
  })

  it('répète les paramètres tableau (schoolClassesIds, id_child…)', () => {
    expect(qs({ schoolClassesIds: [1, 2, 3] })).toBe('?schoolClassesIds=1&schoolClassesIds=2&schoolClassesIds=3')
  })

  it('ignore les valeurs vides/undefined', () => {
    expect(qs({ a: undefined, b: '', c: null, d: 5 })).toBe('?d=5')
  })

  it('retourne une chaîne vide sans paramètre', () => {
    expect(qs({})).toBe('')
  })
})

describe('apiFetch — sliding token + erreurs', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.restoreAllMocks()
  })

  it('stocke le nouveau token renvoyé dans le header Authorization (sliding refresh)', async () => {
    storeToken('ancien-token')
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue(
        new Response(JSON.stringify({ ok: true }), {
          status: 200,
          headers: { 'content-type': 'application/json', authorization: 'Bearer nouveau-token' },
        }),
      ),
    )
    const res = await apiFetch<{ ok: boolean }>('/users/me')
    expect(res.ok).toBe(true)
    expect(getToken()).toBe('nouveau-token')
  })

  it('envoie le header Authorization Bearer', async () => {
    storeToken('tok-123')
    const fetchMock = vi.fn().mockResolvedValue(new Response('null', { status: 200, headers: { 'content-type': 'application/json' } }))
    vi.stubGlobal('fetch', fetchMock)
    await apiFetch('/users/me')
    const [, init] = fetchMock.mock.calls[0] as [string, RequestInit]
    expect(new Headers(init.headers).get('Authorization')).toBe('Bearer tok-123')
  })

  it('ne met pas de Content-Type json sur un FormData (multipart produit)', async () => {
    storeToken('tok')
    const fetchMock = vi.fn().mockResolvedValue(new Response('null', { status: 200, headers: { 'content-type': 'application/json' } }))
    vi.stubGlobal('fetch', fetchMock)
    const fd = new FormData()
    fd.append('produit', new Blob(['{}'], { type: 'application/json' }))
    await apiFetch('/produit', { method: 'POST', body: fd })
    const [, init] = fetchMock.mock.calls[0] as [string, RequestInit]
    expect(new Headers(init.headers).has('Content-Type')).toBe(false)
  })

  it('lève une ApiError avec le message du serveur sur !ok', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response('Nom invalide', { status: 400 })))
    await expect(apiFetch('/x')).rejects.toMatchObject({ status: 400, message: 'Nom invalide' })
  })

  it('déclenche edulink:unauthorized sur 401', async () => {
    const handler = vi.fn()
    window.addEventListener('edulink:unauthorized', handler)
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response('Unauthorized', { status: 401 })))
    await expect(apiFetch('/x')).rejects.toBeInstanceOf(ApiError)
    expect(handler).toHaveBeenCalledTimes(1)
    window.removeEventListener('edulink:unauthorized', handler)
  })

  it('signale un serveur injoignable (status 0)', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('network down')))
    await expect(apiFetch('/x')).rejects.toMatchObject({ status: 0 })
  })
})
