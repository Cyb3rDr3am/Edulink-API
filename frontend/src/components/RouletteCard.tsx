import { useCallback, useEffect, useRef, useState } from 'react'
import { api } from '../api/endpoints'
import { ApiError } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { Card, useToast } from './ui'
import { formatDateTime } from './format'

// Carte « roulette » du bon de réduction (POST/GET /api/reduction/{idUser}).
// La roue tourne visuellement pendant le tirage, puis le résultat s'affiche.
// Réutilisée dans le profil, le panier et les commandes.
// Étiquettes explicites et courtes (elles doivent tenir dans leur segment de 45°) :
// un tirage gagnant = un bon de réduction sur la prochaine commande
const SEGMENT_LABELS = ['BON', 'perdu', '-10%', 'perdu', 'BON', 'perdu', '-5€', 'perdu']

export default function RouletteCard() {
  const { user } = useAuth()
  const toast = useToast()
  const [hasReduction, setHasReduction] = useState<boolean | null>(null)
  const [busy, setBusy] = useState(false)
  const [rotation, setRotation] = useState(0)
  const [lastResult, setLastResult] = useState<boolean | null>(null)
  const wheelRef = useRef<HTMLDivElement>(null)

  const load = useCallback(async () => {
    if (!user?.id) return
    try {
      setHasReduction(await api.reduction.hasReduction(user.id))
    } catch {
      setHasReduction(null)
    }
  }, [user?.id])

  useEffect(() => {
    load()
  }, [load])

  const onSpin = async () => {
    if (!user?.id || busy) return
    setBusy(true)
    setLastResult(null)
    try {
      const won = await api.reduction.spin(user.id)
      // la roue ne tourne que si le tirage est accepté par l'API
      setRotation((r) => r + 5 * 360 + Math.floor(Math.random() * 360))
      setHasReduction(won)
      setLastResult(won)
      toast(
        won
          ? '🎉 Bravo ! Bon de réduction gagné : il sera appliqué automatiquement à votre prochaine commande.'
          : '😢 Tant pis… Vous pourrez retenter demain !',
        won ? 'success' : 'info',
      )
    } catch (err) {
      // roue non tournée : on affiche juste le message
      if (err instanceof ApiError && err.status === 429) {
        toast('🎡 La roue a déjà été tournée aujourd’hui — revenez demain pour un nouveau tirage !', 'info')
      } else if (err instanceof ApiError && err.status === 409) {
        toast('🎟️ Vous avez déjà un bon de réduction actif pour votre prochaine commande !', 'info')
      } else {
        toast(err instanceof Error ? err.message : 'Erreur', 'error')
      }
      await load()
    } finally {
      setBusy(false)
    }
  }

  // position droite (non diagonale) de chaque étiquette sur le pourtour de la roue
  const segPos = (i: number) => {
    const a = ((i * 45 + 22.5) * Math.PI) / 180
    return { left: `${50 + 40 * Math.sin(a)}%`, top: `${50 - 40 * Math.cos(a)}%` }
  }

  return (
    <Card title="Le bon de réduction" emoji="🎡">
      <div className="roulette">
        <div className="roulette-pointer" aria-hidden="true">▼</div>
        <div
          ref={wheelRef}
          className={`roulette-wheel${busy ? ' roulette-spinning' : ''}`}
          style={{ transform: `rotate(${rotation}deg)` }}
          role="img"
          aria-label="Roulette du bon de réduction"
        >
          {SEGMENT_LABELS.map((label, i) => (
            <span
              key={i}
              className={`roulette-seg${label.startsWith('BON') || label.startsWith('-') ? ' roulette-seg-win' : ''}`}
              style={{ ...segPos(i), transform: 'translate(-50%, -50%)' }}
            >
              {label}
            </span>
          ))}
          <div className="roulette-hub">{busy ? '…' : '🎡'}</div>
        </div>
      </div>

      <p className="small muted">
        🎟️ La roue décide si vous gagnez un <strong>bon de réduction</strong> (jusqu’à -10%, max 10€) sur votre{' '}
        <strong>prochaine commande</strong>. Un seul tirage par jour.
      </p>
      <p>
        {hasReduction === true
          ? '✅ Vous avez un bon de réduction actif : il sera automatiquement appliqué à votre prochaine commande !'
          : hasReduction === false
            ? '❌ Pas de bon de réduction pour le moment. Tentez votre chance (une fois par jour) !'
            : '—'}
        {lastResult === true && ' 🎉 Gagné au dernier tirage !'}
        {lastResult === false && !busy && ' Dernier tirage : perdu.'}
      </p>
      <button className="btn btn-primary" disabled={busy || hasReduction === true} onClick={onSpin}>
        {busy ? '🎡 Ça tourne…' : '🎡 Tourner la roulette'}
      </button>
      {user?.lastTimeSpinReduction && <p className="small muted">Dernier essai : {formatDateTime(user.lastTimeSpinReduction)}</p>}
    </Card>
  )
}
