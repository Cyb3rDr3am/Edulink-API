// Smoke test de bout en bout : passe par le proxy Vite (http://localhost:5173/api → API :8080)
// et exerce les mêmes appels que le frontend React.
// Usage: node scripts/e2e-smoke.mjs [base]   (base = http://localhost:5173  par défaut)
const BASE = process.argv[2] ?? 'http://localhost:5173'

let token = null
let failures = 0

function check(name, cond, extra = '') {
  if (cond) console.log(`  ✅ ${name}`)
  else {
    failures++
    console.log(`  ❌ ${name} ${extra}`)
  }
}

async function call(path, options = {}) {
  const headers = new Headers(options.headers || {})
  if (token) headers.set('Authorization', `Bearer ${token}`)
  if (options.body != null && !(options.body instanceof FormData) && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }
  const res = await fetch(`${BASE}${path}`, { ...options, headers })
  // sliding refresh comme dans src/api/client.ts
  const newAuth = res.headers.get('authorization')
  if (newAuth) token = newAuth.replace(/^Bearer\s+/i, '')
  const ct = res.headers.get('content-type') || ''
  const body = res.status === 204 ? null : ct.includes('json') ? await res.json().catch(() => null) : await res.text().catch(() => null)
  return { status: res.status, body }
}

async function main() {
  console.log(`🧪 Smoke test E2E contre ${BASE}/api`)

  // 1. login
  let r = await call('/api/connection/authenticate', { method: 'POST', body: JSON.stringify({ username: 'admin', password: 'admin' }) })
  check('login admin/admin → 200 + token', r.status === 200 && typeof r.body?.token === 'string', JSON.stringify(r.body).slice(0, 200))
  if (r.body?.token) token = r.body.token
  check('login renvoie id/username/roles', r.body?.id > 0 && r.body?.username === 'admin' && Array.isArray(r.body?.roles))
  const userId = r.body?.id

  // 2. me
  r = await call('/api/users/me')
  check('GET /users/me → 200', r.status === 200 && r.body?.username === 'admin')

  // 3. événements
  r = await call('/api/evenements')
  check('GET /evenements → 200 liste', r.status === 200 && Array.isArray(r.body), `status=${r.status}`)
  const events = (r.body ?? []).filter((e) => !e.isPreset)
  check('au moins un événement (fixtures)', events.length > 0, `count=${events.length}`)
  const ev = events.find((e) => e.vente?.produits?.length > 0) ?? events[0]
  if (!ev) throw new Error('aucun événement disponible pour le test panier')

  // 4. détail événement
  r = await call(`/api/evenements/${ev.id}`)
  check(`GET /evenements/${ev.id} → 200`, r.status === 200 && r.body?.id === ev.id)

  const produit = ev.vente?.produits?.[0]
  if (produit) {
    // 5. ajout au panier (vente peut être fermée selon les dates des fixtures → 400 acceptable)
    r = await call('/api/panier/add/', { method: 'POST', body: JSON.stringify({ idProduit: produit.id, idEvenement: ev.id, quantite: 2 }) })
    check(`POST /panier/add (produit #${produit.id}) → 201 ou 400 si vente fermée`, [201, 400].includes(r.status), `status=${r.status}`)

    // 6. panier + prix
    r = await call(`/api/panier/evenement/${ev.id}`)
    check('GET /panier/evenement/:id → 200', r.status === 200 && Array.isArray(r.body))
    const items = r.body ?? []
    r = await call(`/api/panier/price/evenement/${ev.id}`)
    check('GET /panier/price/evenement/:id → 200', r.status === 200 && typeof r.body?.priceWithReduction === 'number')

    if (items.length > 0) {
      const item = items[0]
      // 7. update quantité
      r = await call('/api/panier/update/', { method: 'PUT', body: JSON.stringify({ idProduit: item.produit.id, idEvenement: ev.id, quantite: 3 }) })
      check('PUT /panier/update → 204', r.status === 204, `status=${r.status}`)
      // 7b. suppression d'un article du panier
      r = await call(`/api/panier/delete/?idProduit=${item.produit.id}&idEvenement=${ev.id}`, { method: 'DELETE' })
      check('DELETE /panier/delete → 204', r.status === 204, `status=${r.status}`)
      // on remet l'article pour la validation
      r = await call('/api/panier/add/', { method: 'POST', body: JSON.stringify({ idProduit: item.produit.id, idEvenement: ev.id, quantite: 1 }) })
      check('POST /panier/add (re-ajout) → 201/400', [201, 400].includes(r.status), `status=${r.status}`)
      // 8. validation → commande
      r = await call(`/api/panier/validate/evenement/${ev.id}`)
      check('GET /panier/validate/evenement/:id → 200', r.status === 200, `status=${r.status}`)
      // 9. mes commandes
      r = await call('/api/commande')
      check('GET /commande → 200 avec la commande créée', r.status === 200 && Array.isArray(r.body) && r.body.some((c) => c.evenement?.id === ev.id), `status=${r.status}`)
      const cmd = (r.body ?? []).find((c) => c.evenement?.id === ev.id)
      if (cmd) {
        // 10. payer + livrer + annuler (rôles admin)
        r = await call(`/api/commande/payer/${cmd.id}`, { method: 'PUT', body: 'true', headers: { 'Content-Type': 'text/plain' } })
        check(`PUT /commande/payer/${cmd.id} → 204`, r.status === 204, `status=${r.status}`)
        r = await call(`/api/commande/livrer/${cmd.id}`, { method: 'PUT', body: 'true', headers: { 'Content-Type': 'text/plain' } })
        check(`PUT /commande/livrer/${cmd.id} → 204`, r.status === 204, `status=${r.status}`)
        r = await call(`/api/commande/${cmd.id}`)
        check('commande payée+livrée', r.status === 200 && r.body?.paid === true && r.body?.delivered === true)
        r = await call(`/api/commande/annuler/${cmd.id}`, { method: 'DELETE' })
        check(`DELETE /commande/annuler/${cmd.id} → 204`, r.status === 204, `status=${r.status}`)
      }
    }
  }

  // 12. réduction
  r = await call(`/api/reduction/${userId}`)
  check('GET /reduction/:id → 200 booléen', r.status === 200 && typeof r.body === 'boolean', `status=${r.status} body=${r.body}`)
  r = await call(`/api/reduction/${userId}`, { method: 'POST' })
  check('POST /reduction/:id (roulette) → 200/409/429', [200, 409, 429].includes(r.status), `status=${r.status}`)

  // 13. rappels
  r = await call(`/api/remind-info/${userId}`)
  check('GET /remind-info/:id → 200', r.status === 200 && r.body && 'newEvents' in r.body, `status=${r.status}`)

  // 14. presets + produits + classes + users (admin)
  r = await call('/api/presets')
  check('GET /presets → 200', r.status === 200 && Array.isArray(r.body), `status=${r.status}`)
  r = await call('/api/produit')
  check('GET /produit → 200', r.status === 200 && Array.isArray(r.body) && r.body.length > 0, `status=${r.status}`)
  r = await call('/api/school/classes')
  check('GET /school/classes → 200', r.status === 200 && Array.isArray(r.body), `status=${r.status}`)
  r = await call('/api/users')
  check('GET /users (admin) → 200', r.status === 200 && Array.isArray(r.body), `status=${r.status}`)
  r = await call('/api/children')
  check('GET /children → 200', r.status === 200 && Array.isArray(r.body), `status=${r.status}`)

  // 15. logout
  r = await call('/api/connection/logout', { method: 'POST' })
  check('POST /connection/logout → 200', r.status === 200, `status=${r.status}`)

  console.log(failures === 0 ? '\n🎉 SMOKE TEST OK — tous les appels passent' : `\n💥 ${failures} échec(s)`)
  process.exit(failures === 0 ? 0 : 1)
}

main().catch((e) => {
  console.error('💥 Erreur fatale:', e.message)
  process.exit(1)
})
